package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BreedingRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedingDao {
  @Query("SELECT * FROM breeding_records WHERE farmId = :farmId ORDER BY pairedDateMillis DESC, id DESC")
  fun observeBreedingRecordsByFarm(farmId: String): Flow<List<BreedingRecordEntity>>

  @Query("SELECT * FROM breeding_records ORDER BY pairedDateMillis DESC, id DESC")
  fun observeAllBreedingRecords(): Flow<List<BreedingRecordEntity>>

  @Query("SELECT * FROM breeding_records WHERE id = :id")
  suspend fun getRecordById(id: Long): BreedingRecordEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecord(record: BreedingRecordEntity): Long

  @Update
  suspend fun updateRecord(record: BreedingRecordEntity)

  @Delete
  suspend fun deleteRecord(record: BreedingRecordEntity)
}
