package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. DATA ENTITIES
// ==========================================

@Entity(tableName = "business_profile")
data class BusinessProfile(
    @PrimaryKey val id: Int = 1,
    val businessType: String = "",       // "Minisuper", "BarRestaurante", "Mixto"
    val name: String = "",
    val location: String = "",           // "Provincia - Cantón"
    val employees: Int = 0,
    val isMixedPremiumUnlocked: Boolean = false
)

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey val username: String,
    val password: String,
    val role: String,                    // "IT", "ADMIN", "MESERO", "COCINERO", "SUPER"
    val permissionsJson: String = ""     // comma-separated allowed views or "ALL"
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val brand: String = "",
    val category: String = "",           // e.g. "Gaseosas", "Cervezas", "Granos"
    val type: String,                    // "SUPER", "BAR_DRINK_ALCOHOL", "BAR_DRINK_NO_ALCOHOL", "BAR_FOOD_RECOMENDADOS", "BAR_FOOD_COMPRADOS", "BAR_FOOD_REST"
    val price: Double = 0.0,
    val stock: Int = 0,
    val unitType: String = "unidad",     // "unidad", "caja", "paquete"
    val mermas: Int = 0,
    val mermaReason: String = "",
    val minStock: Int = 5
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tableNumber: String,             // e.g. "Mesa 1", "Barra"
    val itemsSummary: String,            // e.g. "Imperial x2, Chiky x1"
    val status: String = "PENDING",      // "PENDING", "COMPLETED", "CANCELLED"
    val cancelReason: String = "",
    val totalAmount: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_logs")
data class AttendanceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeCode: String,
    val employeeName: String,
    val entryTime: Long,
    val exitTime: Long = 0L,
    val workedMinutes: Int = 0,
    val breakMinutes: Int = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isEmergency: Boolean = false
)

@Entity(tableName = "digital_notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val reminderTimestamp: Long = 0L,   // 0 if none
    val isAlertTriggered: Boolean = false
)

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val dateString: String,              // YYYY-MM-DD
    val timeString: String,              // HH:MM
    val timestamp: Long,
    val isTriggered: Boolean = false
)

@Entity(tableName = "sinpe_receipts")
data class SinpeReceipt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val referenceNumber: String,
    val dateString: String,
    val textDetails: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 2. DATA ACCESS OBJECT (DAO)
// ==========================================

@Dao
interface BusinessDao {
    // Business Profile
    @Query("SELECT * FROM business_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<BusinessProfile?>

    @Query("SELECT * FROM business_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): BusinessProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProfile(profile: BusinessProfile)

    // User Accounts
    @Query("SELECT * FROM user_accounts")
    fun getAllUsersFlow(): Flow<List<UserAccount>>

    @Query("SELECT * FROM user_accounts WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccount)

    @Query("DELETE FROM user_accounts WHERE username = :username")
    suspend fun deleteUser(username: String)

    // Products / Inventory
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProductsFlow(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE type = :type ORDER BY name ASC")
    fun getProductsByTypeFlow(type: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: Int)

    // Orders
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrdersFlow(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY timestamp DESC")
    fun getOrdersByStatusFlow(status: String): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Update
    suspend fun updateOrder(order: Order)

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: Int): Order?

    // Attendance
    @Query("SELECT * FROM attendance_logs ORDER BY entryTime DESC")
    fun getAllAttendanceFlow(): Flow<List<AttendanceLog>>

    @Query("SELECT * FROM attendance_logs WHERE employeeCode = :code AND exitTime = 0 ORDER BY entryTime DESC LIMIT 1")
    suspend fun getActiveAttendance(code: String): AttendanceLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(log: AttendanceLog)

    @Update
    suspend fun updateAttendance(log: AttendanceLog)

    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT 100")
    fun getRecentChatFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessage)

    // Notes
    @Query("SELECT * FROM digital_notes ORDER BY timestamp DESC")
    fun getAllNotesFlow(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Query("DELETE FROM digital_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)

    @Query("UPDATE digital_notes SET isAlertTriggered = 1 WHERE id = :id")
    suspend fun markNoteTriggered(id: Int)

    // Calendar Events
    @Query("SELECT * FROM calendar_events ORDER BY timestamp ASC")
    fun getAllEventsFlow(): Flow<List<CalendarEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CalendarEvent)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEvent(id: Int)

    @Query("UPDATE calendar_events SET isTriggered = 1 WHERE id = :id")
    suspend fun markEventTriggered(id: Int)

    // SINPE Receipts
    @Query("SELECT * FROM sinpe_receipts ORDER BY timestamp DESC")
    fun getAllReceiptsFlow(): Flow<List<SinpeReceipt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceipt(receipt: SinpeReceipt)
}

// ==========================================
// 3. DATABASE HOLDER
// ==========================================

@Database(
    entities = [
        BusinessProfile::class,
        UserAccount::class,
        Product::class,
        Order::class,
        AttendanceLog::class,
        ChatMessage::class,
        Note::class,
        CalendarEvent::class,
        SinpeReceipt::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao
}
