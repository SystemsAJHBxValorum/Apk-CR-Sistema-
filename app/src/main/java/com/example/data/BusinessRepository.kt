package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.TimeZone

class BusinessRepository(private val context: Context) {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "business_database"
        ).fallbackToDestructiveMigration().build()
    }

    val dao: BusinessDao by lazy { database.businessDao() }

    // Initialize Database Defaults
    suspend fun trySeedDatabase() {
        // 1. Seed Fixed Accounts
        val itUser = dao.getUserByUsername("Milagro56")
        if (itUser == null) {
            dao.insertUser(UserAccount(
                username = "Milagro56",
                password = "20108629",
                role = "IT",
                permissionsJson = "ALL"
            ))
        }

        val adminUser = dao.getUserByUsername("Admin1")
        if (adminUser == null) {
            dao.insertUser(UserAccount(
                username = "Admin1",
                password = "Admin21a",
                role = "ADMIN",
                permissionsJson = "ALL"
            ))
        }

        // Other helpful accounts
        if (dao.getUserByUsername("Mesero1") == null) {
            dao.insertUser(UserAccount(
                username = "Mesero1",
                password = "Pass1",
                role = "MESERO",
                permissionsJson = "VENTAS"
            ))
        }
        if (dao.getUserByUsername("Cocinero1") == null) {
            dao.insertUser(UserAccount(
                username = "Cocinero1",
                password = "Pass1",
                role = "COCINERO",
                permissionsJson = "KITCHEN"
            ))
        }
        if (dao.getUserByUsername("Super1") == null) {
            dao.insertUser(UserAccount(
                username = "Super1",
                password = "Pass1",
                role = "SUPER",
                permissionsJson = "SUPERMARKET"
            ))
        }

        // 2. Seed preloaded products
        val currentProducts = dao.getAllProductsFlow().firstOrNull() ?: emptyList()
        if (currentProducts.isEmpty()) {
            // Seed minisúper items
            SeedingData.PRELOADED_PRODUCTS.forEach {
                dao.insertProduct(it)
            }
            // Seed bar items
            SeedingData.PRELOADED_BAR_ITEMS.forEach {
                dao.insertProduct(it)
            }
        }
    }

    // Timer Utility for Costa Rica Time
    fun getCostaRicaDateTimeString(): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Costa_Rica"))
        val sdf = SimpleDateFormat("HH:mm:ss - dd/MM/yyyy")
        sdf.timeZone = TimeZone.getTimeZone("America/Costa_Rica")
        return sdf.format(cal.time)
    }

    fun getCostaRicaDateOnlyString(): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Costa_Rica"))
        val sdf = SimpleDateFormat("yyyy-MM-dd")
        sdf.timeZone = TimeZone.getTimeZone("America/Costa_Rica")
        return sdf.format(cal.time)
    }
}
