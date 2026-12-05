package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class BreedingStatus(val label: String) {
  PAIRING("Pairing"),
  INCUBATING("Incubating"),
  HATCHED("Hatched"),
  ARCHIVED("Archived"),
}

@Entity(
  tableName = "breeding_records",
  indices = [
    Index(value = ["uuid"], unique = true),
    Index(value = ["farmId"]),
    Index(value = ["sireId"]),
    Index(value = ["damId"]),
    Index(value = ["coopId"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = BirdEntity::class,
      parentColumns = ["id"],
      childColumns = ["sireId"],
      onDelete = ForeignKey.SET_NULL,
    ),
    ForeignKey(
      entity = BirdEntity::class,
      parentColumns = ["id"],
      childColumns = ["damId"],
      onDelete = ForeignKey.SET_NULL,
    ),
    ForeignKey(
      entity = CoopEntity::class,
      parentColumns = ["id"],
      childColumns = ["coopId"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
)
data class BreedingRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val pairCode: String,
  val sireId: Long? = null,
  val damId: Long? = null,
  val coopId: Long? = null,
  val pairedDateMillis: Long = System.currentTimeMillis(),
  val expectedHatchMillis: Long? = null,
  val eggsSet: Int = 0,
  val fertileEggs: Int = 0,
  val chicksHatched: Int = 0,
  val status: String = BreedingStatus.PAIRING.name,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
