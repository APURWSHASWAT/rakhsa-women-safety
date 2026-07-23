package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyLogDao {
    @Query("SELECT * FROM emergency_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<EmergencyLog>>

    @Query("SELECT * FROM emergency_logs WHERE isSynced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedLogs(): List<EmergencyLog>

    @Query("SELECT * FROM emergency_logs ORDER BY timestamp DESC LIMIT 1")
    fun getLastEmergencyLog(): Flow<EmergencyLog?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: EmergencyLog): Long

    @Query("UPDATE emergency_logs SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Long)

    @Query("DELETE FROM emergency_logs")
    suspend fun clearAllLogs()
}
