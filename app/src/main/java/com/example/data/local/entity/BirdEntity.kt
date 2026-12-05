package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class BirdSex(val label: String) {
  MALE("Male"),
  FEMALE("Female"),
}

enum class BirdStage(val label: String) {
  CHICK("Chick"),
  STAG("Stag"),
  COCK("Cock"),
  PULLET("Pullet"),
  HEN("Hen"),
}

enum class BirdStatus(val label: String) {
  ACTIVE("Active"),
  BROODING("Brooding"),
  CONDITIONING("Conditioning"),
  RESTING("Resting"),
  QUARANTINE("Quarantine"),
  SOLD("Sold"),
  RETIRED("Retired"),
}

@Entity(
  tableName = "birds",
  indices = [
    Index(value = ["uuid"], unique = true),
    Index(value = ["farmId"]),
    Index(value = ["bandNumber"]),
    Index(value = ["wingBand"]),
    Index(value = ["coopId"]),
    Index(value = ["sireId"]),
    Index(value = ["damId"]),
    Index(value = ["breedingRecordId"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = CoopEntity::class,
      parentColumns = ["id"],
      childColumns = ["coopId"],
      onDelete = ForeignKey.SET_NULL,
    ),
    ForeignKey(
      entity = BreedingRecordEntity::class,
      parentColumns = ["id"],
      childColumns = ["breedingRecordId"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
)
data class BirdEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val bandNumber: String,
  val wingBand: String = "",
  val name: String,
  val bloodline: String,
  val sex: String = BirdSex.MALE.name,
  val stage: String = BirdStage.STAG.name,
  val status: String = BirdStatus.ACTIVE.name,
  val plumageColor: String = "",
  val combType: String = "Pea Comb",
  val weightGrams: Int = 0,
  val hatchDateMillis: Long = System.currentTimeMillis(),
  val coopId: Long? = null,
  val sireId: Long? = null,
  val damId: Long? = null,
  val breedingRecordId: Long? = null,
  val breedingRecordUuid: String? = null,
  val photoUri: String? = null,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)
