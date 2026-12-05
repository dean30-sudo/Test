package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CoopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoopDao {
  @Query("SELECT * FROM coops WHERE farmId = :farmId ORDER BY name ASC")
  fun observeCoopsByFarm(farmId: String): Flow<List<CoopEntity>>

  @Query("SELECT * FROM coops ORDER BY name ASC")
  fun observeAllCoops(): Flow<List<CoopEntity>>

  @Query("SELECT * FROM coops WHERE id = :id")
  suspend fun getCoopById(id: Long): CoopEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCoop(coop: CoopEntity): Long

  @Update
  suspend fun updateCoop(coop: CoopEntity)

  @Delete
  suspend fun deleteCoop(coop: CoopEntity)
}
