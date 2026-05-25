package com.example.ui

import android.app.Application
import android.media.RingtoneManager
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BusinessViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BusinessRepository(application)
    val dao = repository.dao

    // Navigation and UX Flow State
    private val _currentScreen = MutableStateFlow(Screen.PRESENTATION)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // The destination screen to go to after the splash finishes animating
    private val _splashTargetScreen = MutableStateFlow(Screen.LOGIN)
    val splashTargetScreen: StateFlow<Screen> = _splashTargetScreen.asStateFlow()

    // Current Costa Rica Time State (HH:mm:ss - dd/MM/yyyy)
    private val _costaRicaTime = MutableStateFlow("")
    val costaRicaTime: StateFlow<String> = _costaRicaTime.asStateFlow()

    // Logged In Status & Active Account
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    // Active Business Profile (null if not configured)
    val businessProfile = dao.getProfileFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    // Reactive Data Sources from Room
    val products = dao.getAllProductsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val orders = dao.getAllOrdersFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val attendanceLogs = dao.getAllAttendanceFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val chatMessages = dao.getRecentChatFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val digitalNotes = dao.getAllNotesFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val calendarEvents = dao.getAllEventsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val sinpeReceipts = dao.getAllReceiptsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Run ticker for live Costa Rican time
        viewModelScope.launch {
            repository.trySeedDatabase()
            while (true) {
                _costaRicaTime.value = repository.getCostaRicaDateTimeString()
                checkForActiveAlerts()
                delay(1000)
            }
        }
    }

    // Helper functions for alerts & notifications sounds
    private fun checkForActiveAlerts() {
        val now = System.currentTimeMillis()
        // Check Notes reminders against in-memory StateFlow values to prevent continuous DB queries
        val notes = digitalNotes.value
        notes.forEach { note ->
            if (note.reminderTimestamp in 1..now && !note.isAlertTriggered) {
                viewModelScope.launch {
                    playAlertSound()
                    dao.markNoteTriggered(note.id)
                }
            }
        }
    }

    fun playAlertSound() {
        try {
            val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(getApplication(), notificationUri)
            ringtone?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Navigation state methods
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun triggerSplashNavigation(target: Screen) {
        _splashTargetScreen.value = target
        _currentScreen.value = Screen.INTRO_SPLASH
    }

    // Profile configurations
    fun configureProfile(type: String, name: String, location: String, employees: Int, isUnlocked: Boolean) {
        viewModelScope.launch {
            val profile = BusinessProfile(
                id = 1,
                businessType = type,
                name = name,
                location = location,
                employees = employees,
                isMixedPremiumUnlocked = isUnlocked
            )
            dao.updateProfile(profile)
            
            // Redirect to appropriate panel based on active account role
            determinePanelAndNavigate()
        }
    }

    private fun determinePanelAndNavigate() {
        val user = _currentUser.value ?: return
        when (user.role) {
            "IT" -> navigateTo(Screen.PANEL_IT)
            "ADMIN" -> navigateTo(Screen.PANEL_MIXED)
            "MESERO" -> navigateTo(Screen.PANEL_BAR)
            "COCINERO" -> navigateTo(Screen.PANEL_COOK)
            "SUPER" -> navigateTo(Screen.PANEL_SUPER)
            else -> navigateTo(Screen.PRESENTATION)
        }
    }

    // Authentication Actions
    fun login(username: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = dao.getUserByUsername(username)
            if (user != null && user.password == password) {
                _currentUser.value = user
                onSuccess()
            } else {
                onError("Usuario o contraseña incorrectos.")
            }
        }
    }

    fun loginWithGoogle(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            // Simulated OAuth authentication node
            val user = dao.getUserByUsername("Admin1") // Fallback mock user account
            _currentUser.value = user
            // Always grant admin login mock
            onSuccess("Admin1")
        }
    }

    fun logout() {
        _currentUser.value = null
        triggerSplashNavigation(Screen.PRESENTATION)
    }

    // Subscribing / Order Operations
    fun submitOrder(table: String, itemsMap: Map<Product, Int>, onComplete: () -> Unit) {
        viewModelScope.launch {
            var total = 0.0
            val summary = itemsMap.entries.joinToString(", ") { (product, qty) ->
                total += product.price * qty
                "${product.name} x$qty"
            }
            val order = Order(
                tableNumber = table,
                itemsSummary = summary,
                totalAmount = total,
                status = "PENDING"
            )
            dao.insertOrder(order)
            onComplete()
        }
    }

    fun completeOrder(order: Order) {
        viewModelScope.launch {
            val updated = order.copy(status = "COMPLETED")
            dao.updateOrder(updated)
            playAlertSound()
        }
    }

    fun cancelOrder(order: Order, reason: String) {
        viewModelScope.launch {
            val updated = order.copy(status = "CANCELLED", cancelReason = reason)
            dao.updateOrder(updated)
            playAlertSound()
        }
    }

    // Voice Processing Mechanism (INNOVACIÓN)
    // Interprets orders from natural speech transcription like "...1 Chifrijo ... 2 Imperial en mesa 3"
    fun processVoiceTranscription(transcription: String): VoiceProcessResult {
        val lowerText = transcription.lowercase()
        // Extract Mesa number
        val mesaRegex = Regex("""mesa\s+(\d+)""")
        val mesaMatch = mesaRegex.find(lowerText)
        val tableNum = if (mesaMatch != null) {
            "Mesa ${mesaMatch.groupValues[1]}"
        } else if (lowerText.contains("barra")) {
            "Barra"
        } else {
            "Mesa 1" // Default fallback
        }

        // Gather all products in DB to compare names or numbers
        val currentProducts = products.value.filter { it.type.startsWith("BAR_") || it.type == "SUPER" }
        val parsedItems = mutableMapOf<Product, Int>()

        // 1. Check for specific item number indexes
        // Phrases usually formatted like: "1 número 11, 2 número 12"
        val indexRegex = Regex("""(\d+)\s+(?:de\s+)?número\s+(\d+)""")
        val matches = indexRegex.findAll(lowerText)
        var matchedIndex = false
        matches.forEach { match ->
            val qty = match.groupValues[1].toIntOrNull() ?: 1
            val indexNum = match.groupValues[2].toIntOrNull() ?: -1
            if (indexNum != -1) {
                // Find product by id index of filtered list
                val idx = indexNum - 1 // 1-indexed
                if (idx in currentProducts.indices) {
                    val prod = currentProducts[idx]
                    parsedItems[prod] = (parsedItems[prod] ?: 0) + qty
                    matchedIndex = true
                }
            }
        }

        // 2. Keyword fuzzy name matcher if index matching didn't trigger, or along with it
        currentProducts.forEach { prod ->
            val prodNameLower = prod.name.lowercase()
            val prodLastName = prodNameLower.split(" ").firstOrNull() ?: ""
            if (lowerText.contains(prodNameLower) || (prodLastName.length > 4 && lowerText.contains(prodLastName))) {
                // Try to scan for quantity before word
                val keywordIdx = lowerText.indexOf(prodLastName)
                val searchSub = lowerText.substring(0, keywordIdx).trim()
                val lastWord = searchSub.split(" ").lastOrNull() ?: "1"
                val qty = when (lastWord) {
                    "un", "una", "uno", "1" -> 1
                    "dos", "2" -> 2
                    "tres", "3" -> 3
                    "cuatro", "4" -> 4
                    "cinco", "5" -> 5
                    else -> lastWord.toIntOrNull() ?: 1
                }
                parsedItems[prod] = (parsedItems[prod] ?: 0) + qty
            }
        }

        if (parsedItems.isEmpty()) {
            return VoiceProcessResult.Failure("No se entendieron platillos o números del menú.")
        }

        viewModelScope.launch {
            var total = 0.0
            val summary = parsedItems.entries.joinToString(", ") { (product, qty) ->
                total += product.price * qty
                "${product.name} x$qty"
            }
            dao.insertOrder(
                Order(
                    tableNumber = tableNum,
                    itemsSummary = summary,
                    totalAmount = total,
                    status = "PENDING"
                )
            )
            playAlertSound()
        }

        return VoiceProcessResult.Success(
            tableNumber = tableNum,
            summary = parsedItems.entries.joinToString(", ") { "${it.key.name} (${it.value})" }
        )
    }

    // Notes
    fun addNoteWithReminder(title: String, content: String, delayMinutes: Int) {
        viewModelScope.launch {
            val reminderTs = if (delayMinutes > 0) {
                System.currentTimeMillis() + (delayMinutes * 60 * 1000)
            } else {
                0L
            }
            val note = Note(
                title = title,
                content = content,
                reminderTimestamp = reminderTs
            )
            dao.insertNote(note)
        }
    }

    // Calendar
    fun addCalendarEvent(title: String, date: String, time: String) {
        viewModelScope.launch {
            val event = CalendarEvent(
                title = title,
                dateString = date,
                timeString = time,
                timestamp = System.currentTimeMillis()
            )
            dao.insertEvent(event)
        }
    }

    // SINPE / Payment voucher
    fun addSinpeReceipt(amount: Double, ref: String, textDetails: String) {
        viewModelScope.launch {
            val dateStr = repository.getCostaRicaDateOnlyString()
            val receipt = SinpeReceipt(
                amount = amount,
                referenceNumber = ref,
                dateString = dateStr,
                textDetails = textDetails
            )
            dao.insertReceipt(receipt)
        }
    }

    // Attendance Clock Punching
    fun punchAttendance(code: String, name: String, onPunchIn: () -> Unit, onPunchOut: (workedMins: Int, breakMins: Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val active = dao.getActiveAttendance(code)
            if (active == null) {
                // Punching IN
                val newLog = AttendanceLog(
                    employeeCode = code,
                    employeeName = name,
                    entryTime = System.currentTimeMillis()
                )
                dao.insertAttendance(newLog)
                onPunchIn()
            } else {
                // Punching OUT calculation
                val now = System.currentTimeMillis()
                val diffMs = now - active.entryTime
                val workedM = (diffMs / (60 * 1000)).toInt().coerceAtLeast(1)
                
                // Allow a default simulated break minutes (e.g. 15min)
                val breakM = 15
                val updatedLog = active.copy(
                    exitTime = now,
                    workedMinutes = workedM,
                    breakMinutes = breakM
                )
                dao.updateAttendance(updatedLog)
                onPunchOut(workedM, breakM)
            }
        }
    }

    // Chat Message
    fun sendChatMessage(message: String, isEmergency: Boolean = false) {
        viewModelScope.launch {
            val user = _currentUser.value?.username ?: "Empleado"
            dao.insertChatMessage(
                ChatMessage(
                    sender = user,
                    message = message,
                    isEmergency = isEmergency
                )
            )
        }
    }
}

// Support definitions
enum class Screen {
    PRESENTATION,
    INTRO_SPLASH,
    LOGIN,
    PROFILE_SETUP,
    PANEL_IT,
    PANEL_BAR,
    PANEL_COOK,
    PANEL_MIXED,
    PANEL_SUPER
}

sealed class VoiceProcessResult {
    data class Success(val tableNumber: String, val summary: String) : VoiceProcessResult()
    data class Failure(val reason: String) : VoiceProcessResult()
}
