package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.HealthLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Append-only DAO for health, vaccination, weight, and conditioning records.
 */
@Dao
interface HealthLogDao {
  @Query("SELECT * FROM health_logs WHERE farmId = :farmId ORDER BY dateMillis DESC, id DESC")
  fun observeHealthLogsByFarm(farmId: String): Flow<List<HealthLogEntity>>

  @Query("SELECT * FROM health_logs ORDER BY dateMillis DESC, id DESC")
  fun observeAllHealthLogs(): Flow<List<HealthLogEntity>>

  @Query("SELECT * FROM health_logs WHERE birdId = :birdId ORDER BY dateMillis DESC, id DESC")
  fun observeLogsForBird(birdId: Long): Flow<List<HealthLogEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertLog(log: HealthLogEntity): Long
}
