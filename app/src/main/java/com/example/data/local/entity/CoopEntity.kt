package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class CoopType(val label: String) {
  BREEDING_PEN("Breeding Pen"),
  FLY_PEN("Fly Pen"),
  CONDITIONING_STALL("Conditioning Stall"),
  BROODER("Brooder"),
  RANGE_YARD("Range Yard"),
}

@Entity(
  tableName = "coops",
  indices = [
    Index(value = ["uuid"], unique = true),
    Index(value = ["farmId"]),
  ],
)
data class CoopEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val name: String,
  val coopType: String = CoopType.BREEDING_PEN.name,
  val capacity: Int = 4,
  val needsCleaning: Boolean = false,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
