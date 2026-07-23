package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TrustedContact::class, EmergencyLog::class, JourneyLog::class],
    version = 1,
    exportSchema = false
)
abstract class RakshaDatabase : RoomDatabase() {
    abstract fun trustedContactDao(): TrustedContactDao
    abstract fun emergencyLogDao(): EmergencyLogDao
    abstract fun journeyLogDao(): JourneyLogDao

    companion object {
        @Volatile
        private var INSTANCE: RakshaDatabase? = null

        fun getDatabase(context: Context): RakshaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RakshaDatabase::class.java,
                    "raksha_safety_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
