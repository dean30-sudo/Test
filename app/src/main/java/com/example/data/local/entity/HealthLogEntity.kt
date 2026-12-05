package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class HealthLogType(val label: String) {
  VACCINATION("Vaccination"),
  DEWORMING("Deworming"),
  SUPPLEMENT("Supplement"),
  CONDITIONING("Conditioning"),
  TREATMENT("Treatment"),
  WEIGHT_CHECK("Weight Check"),
}

@Entity(
  tableName = "health_logs",
  indices = [
    Index(value = ["uuid"], unique = true),
    Index(value = ["farmId"]),
    Index(value = ["birdId"]),
    Index(value = ["coopId"]),
    Index(value = ["nextDueMillis"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = BirdEntity::class,
      parentColumns = ["id"],
      childColumns = ["birdId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = CoopEntity::class,
      parentColumns = ["id"],
      childColumns = ["coopId"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
)
data class HealthLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val birdId: Long? = null,
  val coopId: Long? = null,
  val logType: String = HealthLogType.VACCINATION.name,
  val title: String,
  val dosageOrDuration: String = "",
  val weightGrams: Int? = null,
  val dateMillis: Long = System.currentTimeMillis(),
  val nextDueMillis: Long? = null,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
