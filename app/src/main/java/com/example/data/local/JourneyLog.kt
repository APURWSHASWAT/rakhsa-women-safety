package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journey_logs")
data class JourneyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleNumber: String,
    val driverName: String,
    val destination: String,
    val purpose: String,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val isActive: Boolean = true,
    val lastLatitude: Double = 0.0,
    val lastLongitude: Double = 0.0,
    val lastAddress: String = ""
)
