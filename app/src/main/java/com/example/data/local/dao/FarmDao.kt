package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.FarmEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
  @Query("SELECT * FROM farms ORDER BY createdAt ASC")
  fun observeAllFarms(): Flow<List<FarmEntity>>

  @Query("SELECT * FROM farms WHERE uuid = :uuid")
  suspend fun getFarmByUuid(uuid: String): FarmEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFarm(farm: FarmEntity)
}
