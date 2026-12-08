package kh.edu.rupp.taskmanagement.data.local

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

// one database for the whole app: every screen reads the same file
object DatabaseProvider {
    @Volatile
    private var database: AppDatabase? = null

    // synchronized, so two threads that ask at once never open the same file twice
    fun get(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: create(context).also { database = it }
        }
    }

    private fun create(context: Context): AppDatabase =
        // the Android driver is the one the Database Inspector can open
        Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "tasks.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
}
