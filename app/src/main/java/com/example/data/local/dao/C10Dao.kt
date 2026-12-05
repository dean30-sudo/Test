package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.C10AuditEventEntity
import com.example.data.local.entity.C10RecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface C10Dao {
  @Query("SELECT * FROM c10_records WHERE farmId = :farmId ORDER BY createdAt DESC")
  fun observeRecordsByFarm(farmId: String): Flow<List<C10RecordEntity>>

  @Query("SELECT * FROM c10_audit_events WHERE farmId = :farmId ORDER BY createdAt DESC")
  fun observeAuditEventsByFarm(farmId: String): Flow<List<C10AuditEventEntity>>

  @Query("SELECT * FROM c10_records WHERE uuid = :uuid")
  suspend fun getRecordByUuid(uuid: String): C10RecordEntity?

  @Query("SELECT * FROM c10_records WHERE birdId = :birdId AND actionType = :actionType AND status = 'APPROVED' ORDER BY approvedAt DESC LIMIT 1")
  suspend fun getLatestApprovedForBird(birdId: Long, actionType: String): C10RecordEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertRecord(record: C10RecordEntity)

  @Update
  suspend fun updateRecord(record: C10RecordEntity)

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertAuditEvent(event: C10AuditEventEntity)
}
