package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.FeedingObservationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Append-only feeding observation DAO.
 */
@Dao
interface FeedingDao {
  @Query("SELECT * FROM feeding_observations WHERE farmId = :farmId ORDER BY observedAt DESC")
  fun observeByFarm(farmId: String): Flow<List<FeedingObservationEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertObservation(observation: FeedingObservationEntity)
}
