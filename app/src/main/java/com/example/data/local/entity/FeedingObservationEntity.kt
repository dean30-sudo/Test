package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Append-only feeding observation log.
 * Business rule: Observing feeding does NOT automatically deduct stock quantities.
 */
@Entity(
  tableName = "feeding_observations",
  indices = [
    Index(value = ["farmId"]),
    Index(value = ["coopId"]),
    Index(value = ["birdId"]),
    Index(value = ["observedAt"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = CoopEntity::class,
      parentColumns = ["id"],
      childColumns = ["coopId"],
      onDelete = ForeignKey.SET_NULL,
    ),
    ForeignKey(
      entity = BirdEntity::class,
      parentColumns = ["id"],
      childColumns = ["birdId"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
)
data class FeedingObservationEntity(
  @PrimaryKey val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val coopId: Long? = null,
  val birdId: Long? = null,
  val rationName: String,
  val observedIntakeGrams: Int,
  val appetiteScore: Int = 5,
  val waterObserved: Boolean = true,
  val notes: String = "",
  val observedAt: Long = System.currentTimeMillis(),
)
