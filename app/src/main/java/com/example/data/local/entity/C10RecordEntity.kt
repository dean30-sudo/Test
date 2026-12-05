package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class C10ActionType(val label: String) {
  QUARANTINE_RELEASE("Quarantine Release"),
  CONDITIONING_CLEARANCE("Conditioning Clearance"),
  DISPATCH_SALE("Transfer / Sale Dispatch"),
  FLOCK_AUDIT("C-10 Flock Verification"),
}

enum class C10Status(val label: String) {
  PENDING_VERIFICATION("Pending Verification"),
  VERIFIED("Verified"),
  APPROVED("Approved"),
  REJECTED("Rejected"),
}

@Entity(
  tableName = "c10_records",
  indices = [
    Index(value = ["farmId"]),
    Index(value = ["birdId"]),
    Index(value = ["status"]),
    Index(value = ["c10Code"], unique = true),
  ],
  foreignKeys = [
    ForeignKey(
      entity = BirdEntity::class,
      parentColumns = ["id"],
      childColumns = ["birdId"],
      onDelete = ForeignKey.SET_NULL,
    )
  ],
)
data class C10RecordEntity(
  @PrimaryKey val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val birdId: Long? = null,
  val birdUuid: String? = null,
  val c10Code: String,
  val actionType: String = C10ActionType.QUARANTINE_RELEASE.name,
  val status: String = C10Status.PENDING_VERIFICATION.name,
  val requestedBy: String,
  val requestedAt: Long = System.currentTimeMillis(),
  val legBandMatched: Boolean = false,
  val plumageVerified: Boolean = false,
  val healthCleared: Boolean = false,
  val physicalSealCode: String = "",
  val evidenceUri: String? = null,
  val verifierName: String? = null,
  val verifiedAt: Long? = null,
  val approverName: String? = null,
  val approvedAt: Long? = null,
  val decisionNote: String = "",
  val createdAt: Long = System.currentTimeMillis(),
) {
  fun hasPhysicalEvidence(): Boolean =
    physicalSealCode.isNotBlank() || !evidenceUri.isNullOrBlank()

  fun hasCompletedPhysicalChecks(): Boolean =
    legBandMatched && plumageVerified && healthCleared
}
