package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Append-only audit trail for every C-10 submission, physical verification, approval, or rejection.
 */
@Entity(
  tableName = "c10_audit_events",
  indices = [
    Index(value = ["farmId"]),
    Index(value = ["c10RecordUuid"]),
    Index(value = ["createdAt"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = C10RecordEntity::class,
      parentColumns = ["uuid"],
      childColumns = ["c10RecordUuid"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
)
data class C10AuditEventEntity(
  @PrimaryKey val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val c10RecordUuid: String,
  val fromStatus: String,
  val toStatus: String,
  val actorName: String,
  val physicalSealCode: String = "",
  val evidenceUri: String? = null,
  val note: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
