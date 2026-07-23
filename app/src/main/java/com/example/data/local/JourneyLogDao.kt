package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JourneyLogDao {
    @Query("SELECT * FROM journey_logs ORDER BY startTime DESC")
    fun getAllJourneys(): Flow<List<JourneyLog>>

    @Query("SELECT * FROM journey_logs WHERE isActive = 1 ORDER BY startTime DESC LIMIT 1")
    fun getActiveJourney(): Flow<JourneyLog?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJourney(journey: JourneyLog): Long

    @Update
    suspend fun updateJourney(journey: JourneyLog)

    @Query("UPDATE journey_logs SET isActive = 0, endTime = :endTime WHERE id = :id")
    suspend fun stopJourney(id: Long, endTime: Long = System.currentTimeMillis())

    @Query("UPDATE journey_logs SET lastLatitude = :lat, lastLongitude = :lng, lastAddress = :address WHERE id = :id")
    suspend fun updateJourneyLocation(id: Long, lat: Double, lng: Double, address: String)
}
