package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_logs")
data class EmergencyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val batteryLevel: Int,
    val status: String = "ACTIVE_ALERT", // e.g., ACTIVE_ALERT, RESOLVED, TEST_RUN
    val googleMapsUrl: String,
    val messageSent: String,
    val recipientsCount: Int,
    val isSynced: Boolean = false
)
