package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BirdEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BirdDao {
  @Query("SELECT * FROM birds WHERE farmId = :farmId ORDER BY updatedAt DESC, id DESC")
  fun observeBirdsByFarm(farmId: String): Flow<List<BirdEntity>>

  @Query("SELECT * FROM birds ORDER BY updatedAt DESC, id DESC")
  fun observeAllBirds(): Flow<List<BirdEntity>>

  @Query("SELECT * FROM birds WHERE id = :id")
  fun observeBirdById(id: Long): Flow<BirdEntity?>

  @Query("SELECT * FROM birds WHERE id = :id")
  suspend fun getBirdById(id: Long): BirdEntity?

  @Query("SELECT * FROM birds WHERE sireId = :parentId OR damId = :parentId ORDER BY hatchDateMillis DESC")
  fun observeOffspring(parentId: Long): Flow<List<BirdEntity>>

  @Query("SELECT * FROM birds WHERE breedingRecordId = :breedingRecordId ORDER BY id ASC")
  fun observeBirdsFromHatch(breedingRecordId: Long): Flow<List<BirdEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBird(bird: BirdEntity): Long

  @Update
  suspend fun updateBird(bird: BirdEntity)

  @Delete
  suspend fun deleteBird(bird: BirdEntity)
}
