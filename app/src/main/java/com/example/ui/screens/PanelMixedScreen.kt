package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.BusinessViewModel
import com.example.ui.Screen
import com.example.ui.components.NeuralBackground
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelMixedScreen(
    viewModel: BusinessViewModel,
    onLogout: () -> Unit
) {
    val productsList by viewModel.products.collectAsState()
    val ordersList by viewModel.orders.collectAsState()
    val attendanceLogs by viewModel.attendanceLogs.collectAsState()
    val notesList by viewModel.digitalNotes.collectAsState()
    val eventsList by viewModel.calendarEvents.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0: Contabilidad, 1: Productos, 2: Agenda & Notas, 3: Asistencia

    // Notepad states
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var noteMinutesInput by remember { mutableStateOf("") }

    // Calendar states
    var eventTitleInput by remember { mutableStateOf("") }
    var eventDateInput by remember { mutableStateOf("") } // YYYY-MM-DD
    var eventTimeInput by remember { mutableStateOf("") } // HH:MM

    // Audit attendance puncher states
    var punchEmpCode by remember { mutableStateOf("") }
    var punchEmpName by remember { mutableStateOf("") }
    var punchStatusMsg by remember { mutableStateOf("") }

    // Financial calculations states
    // Calculator variables
    var calcExpr by remember { mutableStateOf("") }
    var calcAnswer by remember { mutableStateOf("") }

    var taxInputBase by remember { mutableStateOf("") }
    var taxOutputIva by remember { mutableStateOf("") }
    var taxOutputTotal by remember { mutableStateOf("") }

    var costInput by remember { mutableStateOf("") }
    var marginInputPercent by remember { mutableStateOf("") }
    var priceOutputResult by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(GhostWhite)) {
        NeuralBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 44.dp) // Leave space for footer
        ) {
            // Header Top Bar
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "CONSOLA GERENCIAL MIXTA CR",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = BaseAzure)
                        )
                        // Live CR clock
                        val crTime by viewModel.costaRicaTime.collectAsState()
                        Text(
                            text = "CR: $crTime",
                            color = CosmicIris,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("mixed_logout_btn")) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Salir", tint = CrimsonRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )

            // Business info subtitle summary
            val profile by viewModel.businessProfile.collectAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                profile?.let { prof ->
                    Column {
                        Text(text = "Empresa: ${prof.name}", fontWeight = FontWeight.Black, fontSize = 13.sp, color = DeepSlate)
                        Text(text = "Ubicación: ${prof.location} | Personal: ${prof.employees}", fontSize = 11.sp, color = Color.Gray)
                    }
                    Badge(containerColor = CosmicIris, contentColor = Color.White) {
                        Text(
                            text = "Doble Operación Activa ₡",
                            fontSize = 9.sp,
                            modifier = Modifier.padding(3.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Tab bar
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = BaseAzure,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Finanzas ₡", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("Inventarios", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Text("Agenda/Memo", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }) {
                    Text("Asistencia", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> {
                        // ==========================================
                        // SUBTAB 0: PROFESSIONAL ACCOUNTING CR 2026
                        // ==========================================
                        val completedCount = ordersList.filter { it.status == "COMPLETED" }
                        val mermadProducts = productsList.filter { it.mermas > 0 }

                        val totalEarnings = completedCount.sumOf { it.totalAmount }
                        val totalMermasLoss = mermadProducts.sumOf { it.price * it.mermas }
                        val simulatedCostOfSales = totalEarnings * 0.45 // standard margins 45%
                        val netUtility = totalEarnings - totalMermasLoss - simulatedCostOfSales

                        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            // Left summary & calculators (55% width)
                            Column(
                                modifier = Modifier
                                    .weight(0.55f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text("Métricas Contables Colectivas", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GridMetricCard("Ventas Colones", "₡${totalEarnings.toInt()}", MintGreen, Modifier.weight(1f))
                                    GridMetricCard("Fugas/Mermas", "₡${totalMermasLoss.toInt()}", CrimsonRed, Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GridMetricCard("Costo Mercancía", "₡${simulatedCostOfSales.toInt()}", WarningAmber, Modifier.weight(1f))
                                    GridMetricCard("Utilidad Neta", "₡${netUtility.toInt()}", BaseAzure, Modifier.weight(1f))
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // LOCAL COSTA RICA TAX IVA 13% COMPUTATION
                                Text("Calculadora de IVA Costa Rica (13%)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CosmicIris)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = taxInputBase,
                                    onValueChange = {
                                        taxInputBase = it
                                        val base = it.toDoubleOrNull() ?: 0.0
                                        val ivaVal = base * 0.13
                                        val totalVal = base + ivaVal
                                        taxOutputIva = "₡${ivaVal.toInt()}"
                                        taxOutputTotal = "₡${totalVal.toInt()}"
                                    },
                                    label = { Text("Monto Base (₡ colones)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("iva_base_input")
                                )
                                if (taxOutputIva.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Impuesto IVA (13%): $taxOutputIva", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonRed)
                                        Text("Precio Venta Total: $taxOutputTotal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintGreen)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // MARKUP ESTIMATOR
                                Text("Estimador de Margen de Ganancia", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CosmicIris)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = costInput,
                                    onValueChange = {
                                        costInput = it
                                        val cost = it.toDoubleOrNull() ?: 0.0
                                        val pctOfMargin = marginInputPercent.toDoubleOrNull() ?: 30.0
                                        val salePriceResult = cost / (1.0 - (pctOfMargin / 100.0))
                                        priceOutputResult = "₡${salePriceResult.toInt()}"
                                    },
                                    label = { Text("Costo del Producto (₡)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("cost_item_input")
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = marginInputPercent,
                                    onValueChange = {
                                        marginInputPercent = it
                                        val cost = costInput.toDoubleOrNull() ?: 0.0
                                        val pctOfMargin = it.toDoubleOrNull() ?: 0.0
                                        val salePriceResult = if (pctOfMargin < 100.0) cost / (1.0 - (pctOfMargin / 100.0)) else 0.0
                                        priceOutputResult = "₡${salePriceResult.toInt()}"
                                    },
                                    label = { Text("Margen Deseado % (ej: 30, 40)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("margin_pct_input")
                                )
                                if (priceOutputResult.isNotEmpty() && priceOutputResult != "₡0") {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Sugerencia de Venta Mínima: $priceOutputResult", fontSize = 11.sp, fontWeight = FontWeight.Black, color = BaseAzure)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Right Column List: ARITHMETIC SCIENTIFIC CALC (45% width)
                            Column(modifier = Modifier.weight(0.45f).fillMaxHeight()) {
                                Text("Calculadora de Escritorio", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(10.dp))

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        // Display screen
                                        Text(
                                            text = calcExpr.ifEmpty { "0" },
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                            color = DeepSlate
                                        )

                                        Text(
                                            text = calcAnswer.ifEmpty { "Answer" },
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                            color = Color.LightGray
                                        )

                                        // Row grid buttons
                                        listOf(
                                            listOf("7", "8", "9", "/"),
                                            listOf("4", "5", "6", "*"),
                                            listOf("1", "2", "3", "-"),
                                            listOf("C", "0", "=", "+")
                                        ).forEach { row ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                row.forEach { label ->
                                                    Button(
                                                        onClick = {
                                                            when (label) {
                                                                "C" -> {
                                                                    calcExpr = ""
                                                                    calcAnswer = ""
                                                                }
                                                                "=" -> {
                                                                    // Simple parser
                                                                    calcAnswer = try {
                                                                        val tokens = calcExpr.split(Regex("(?<=[-+*/])|(?=[-+*/])"))
                                                                        if (tokens.size >= 3) {
                                                                            val op1 = tokens[0].trim().toDoubleOrNull() ?: 0.0
                                                                            val oper = tokens[1].trim()
                                                                            val op2 = tokens[2].trim().toDoubleOrNull() ?: 0.0
                                                                            val res = when (oper) {
                                                                                "+" -> op1 + op2
                                                                                "-" -> op1 - op2
                                                                                "*" -> op1 * op2
                                                                                "/" -> if (op2 != 0.0) op1 / op2 else 0.0
                                                                                else -> 0.0
                                                                            }
                                                                            res.toInt().toString()
                                                                        } else {
                                                                            "Error simple"
                                                                        }
                                                                    } catch (e: Exception) { "Err" }
                                                                }
                                                                else -> {
                                                                    calcExpr += label
                                                                }
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = if (label == "=" || label == "C") CosmicIris else LightAzure),
                                                        modifier = Modifier.weight(1f).height(32.dp),
                                                        contentPadding = PaddingValues(0.dp),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(label, fontSize = 11.sp, color = if (label == "=" || label == "C") Color.White else DeepSlate)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // ==========================================
                        // SUBTAB 1: PRODUCT LIST MANAGERS (BAR & RESTAURANT MENU + SUPERMARKET INVENTORY DUAL CONTROLS)
                        // ==========================================
                        var filterProductType by remember { mutableStateOf("SUPER") } // "SUPER", "BAR_FOOD", "BAR_DRINK"
                        val displayProducts = productsList.filter {
                            when (filterProductType) {
                                "SUPER" -> it.type == "SUPER"
                                "BAR_FOOD" -> it.type.startsWith("BAR_FOOD")
                                "BAR_DRINK" -> it.type.startsWith("BAR_DRINK")
                                else -> true
                            }
                        }

                        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { filterProductType = "SUPER" },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (filterProductType == "SUPER") BaseAzure else Color.LightGray),
                                    modifier = Modifier.weight(1f).height(36.dp)
                                ) { Text("Cargar Súper", fontSize = 10.sp, color = Color.White) }

                                Button(
                                    onClick = { filterProductType = "BAR_FOOD" },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (filterProductType == "BAR_FOOD") BaseAzure else Color.LightGray),
                                    modifier = Modifier.weight(1f).height(36.dp)
                                ) { Text("Menú Platos Bar", fontSize = 10.sp, color = Color.White) }

                                Button(
                                    onClick = { filterProductType = "BAR_DRINK" },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (filterProductType == "BAR_DRINK") BaseAzure else Color.LightGray),
                                    modifier = Modifier.weight(1f).height(36.dp)
                                ) { Text("Menú Bebidas Bar", fontSize = 10.sp, color = Color.White) }
                            }

                            Text(
                                "Edición Rápida de Inventarios Colectivos (${displayProducts.size} items)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(displayProducts) { item ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("Precio: ₡${item.price.toInt()} | Stock: ${item.stock}", fontSize = 11.sp, color = Color.Gray)
                                            }

                                            // Trigger delete
                                            IconButton(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        viewModel.dao.deleteProduct(item.id)
                                                    }
                                                },
                                                modifier = Modifier.testTag("delete_product_${item.id}")
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // ==========================================
                        // SUBTAB 2: CALENDAR SCHEDULER & DIGITAL MEMO REMINDERS
                        // ==========================================
                        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            // Left Column: Notepad memos (50% width)
                            Column(modifier = Modifier.weight(0.5f).verticalScroll(rememberScrollState())) {
                                Text("Agregar Nota con Alarma de Sonido", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BaseAzure)
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = noteTitle,
                                    onValueChange = { noteTitle = it },
                                    label = { Text("Asunto / Título") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = noteContent,
                                    onValueChange = { noteContent = it },
                                    label = { Text("Contenido / Descripción") },
                                    modifier = Modifier.fillMaxWidth().testTag("note_content_input")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = noteMinutesInput,
                                    onValueChange = { noteMinutesInput = it },
                                    label = { Text("Alarma en Minutos (0 si ninguna)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("note_minutes_input")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        val mins = noteMinutesInput.toIntOrNull() ?: 0
                                        if (noteTitle.isNotEmpty()) {
                                            viewModel.addNoteWithReminder(noteTitle, noteContent, mins)
                                            noteTitle = ""
                                            noteContent = ""
                                            noteMinutesInput = ""
                                            viewModel.playAlertSound()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                                    modifier = Modifier.fillMaxWidth().height(36.dp).testTag("save_note_btn")
                                ) {
                                    Text("Guardar Recordatorio", color = Color.White, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Text("Notas Activas:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                notesList.forEach { note ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(note.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                IconButton(
                                                    onClick = { coroutineScope.launch { viewModel.dao.deleteNote(note.id) } },
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Del", tint = CrimsonRed, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                            Text(note.content, fontSize = 11.sp, color = Color.DarkGray)
                                            if (note.reminderTimestamp > 0) {
                                                Text(
                                                    text = if (note.isAlertTriggered) "ALERTA DISPARADA 🔔" else "Alerta programada (Sonará al vencer)",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (note.isAlertTriggered) CrimsonRed else CosmicIris
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Right Column: Interactive Schedule Calendar (50% width)
                            Column(modifier = Modifier.weight(0.5f).verticalScroll(rememberScrollState())) {
                                Text("Agenda de Compromisos", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BaseAzure)
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = eventTitleInput,
                                    onValueChange = { eventTitleInput = it },
                                    label = { Text("Evento / Compromiso") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("event_title_input")
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = eventDateInput,
                                    onValueChange = { eventDateInput = it },
                                    label = { Text("Fecha (AAAA-MM-DD)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = eventTimeInput,
                                    onValueChange = { eventTimeInput = it },
                                    label = { Text("Hora (HH:MM)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        if (eventTitleInput.isNotEmpty()) {
                                            viewModel.addCalendarEvent(eventTitleInput, eventDateInput, eventTimeInput)
                                            eventTitleInput = ""
                                            eventDateInput = ""
                                            eventTimeInput = ""
                                            viewModel.playAlertSound()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                    modifier = Modifier.fillMaxWidth().height(36.dp).testTag("save_event_btn")
                                ) {
                                    Text("Agregar a Agenda", color = Color.White, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Text("Próximos Compromisos:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                eventsList.forEach { evt ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(evt.title, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text("Fecha: ${evt.dateString} a las ${evt.timeString}", fontSize = 9.sp, color = Color.Gray)
                                        }
                                        IconButton(
                                            onClick = { coroutineScope.launch { viewModel.dao.deleteEvent(evt.id) } },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Del", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // ==========================================
                        // SUBTAB 3: CONTROL DE ASISTENCIA Y HORAS TRABAJADAS (STAFF ATTENDANCE RECORDS)
                        // ==========================================
                        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            // Left Column: Puncher Clock Action (50%)
                            Column(modifier = Modifier.weight(0.5f)) {
                                Text("Reloj Marcador de Personal", fontWeight = FontWeight.Bold, color = BaseAzure, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = punchEmpCode,
                                    onValueChange = { punchEmpCode = it },
                                    label = { Text("Código de Empleado (Único)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("attendance_code_input")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = punchEmpName,
                                    onValueChange = { punchEmpName = it },
                                    label = { Text("Nombre Completo (Solo Entrada)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("attendance_name_input")
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                var showPunchConfirmDialog by remember { mutableStateOf(false) }

                                Button(
                                    onClick = {
                                        if (punchEmpCode.isEmpty()) {
                                            punchStatusMsg = "Introduce código de empleado."
                                        } else {
                                            // Check if already clocked in
                                            coroutineScope.launch {
                                                val active = viewModel.dao.getActiveAttendance(punchEmpCode)
                                                if (active == null) {
                                                    // Directly clock in if entering
                                                    viewModel.punchAttendance(
                                                        code = punchEmpCode,
                                                        name = punchEmpName.ifEmpty { "Empleado Tico" },
                                                        onPunchIn = {
                                                            punchStatusMsg = "¡Entrada registrada correctamente para $punchEmpCode!"
                                                            punchEmpCode = ""
                                                            punchEmpName = ""
                                                        },
                                                        onPunchOut = { _, _ -> },
                                                        onError = { punchStatusMsg = it }
                                                    )
                                                } else {
                                                    // Trigger confirmation dialog for clocking OUT with specific colors!
                                                    showPunchConfirmDialog = true
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("punch_attendance_btn")
                                ) {
                                    Text("Marcar Registro", color = Color.White, fontWeight = FontWeight.Bold)
                                }

                                if (punchStatusMsg.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = punchStatusMsg,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = CosmicIris,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // Clock out confirmations
                                if (showPunchConfirmDialog) {
                                    AlertDialog(
                                        onDismissRequest = { showPunchConfirmDialog = false },
                                        title = { Text("Marcar Salida") },
                                        text = { Text("¿Está seguro que desea dar salida a su turno de hoy? Se calcularán las horas exactas laboradas.") },
                                        confirmButton = {
                                            // GREEN Confirm Out
                                            Button(
                                                onClick = {
                                                    showPunchConfirmDialog = false
                                                    viewModel.punchAttendance(
                                                        code = punchEmpCode,
                                                        name = "",
                                                        onPunchIn = {},
                                                        onPunchOut = { minsWorked, breakM ->
                                                            punchStatusMsg = "¡Salida registrada! Trabajó ${minsWorked / 60} h y ${minsWorked % 60} m (Descanso: $breakM min)."
                                                            punchEmpCode = ""
                                                            punchEmpName = ""
                                                        },
                                                        onError = { punchStatusMsg = it }
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                                modifier = Modifier.testTag("confirm_punch_out_btn")
                                            ) {
                                                Text("Aceptar")
                                            }
                                        },
                                        dismissButton = {
                                            // RED Cancel Out
                                            Button(
                                                onClick = { showPunchConfirmDialog = false },
                                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                                            ) {
                                                Text("Cancelar")
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Right Column: Audit Logs (50%)
                            Column(modifier = Modifier.weight(0.5f)) {
                                Text("Bitácora General de Asistencia", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(10.dp))

                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(attendanceLogs) { log ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color.White)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(log.employeeName, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                Text("Código: ${log.employeeCode}", fontSize = 9.sp, color = Color.Gray)
                                                if (log.exitTime > 0) {
                                                    Text("Salida registrada. Trabajado: ${log.workedMinutes / 60}h ${log.workedMinutes % 60}m", fontSize = 9.sp, color = MintGreen, fontWeight = FontWeight.Bold)
                                                    Text("Break de comida: ${log.breakMinutes} min", fontSize = 8.sp, color = Color.LightGray)
                                                } else {
                                                    Text("Sesión activa... Registrado desde: Entrada", fontSize = 9.sp, color = WarningAmber, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stat Legal footer centered inside parent Column
            Text(
                text = "©All rights reserved to Future Group CR",
                color = Color.DarkGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
        }
    }
}

@Composable
fun GridMetricCard(label: String, valStr: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(64.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
            Text(valStr, fontSize = 14.sp, fontWeight = FontWeight.Black, color = accent)
        }
    }
}
