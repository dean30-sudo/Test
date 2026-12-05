package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

const val DEFAULT_FARM_UUID = "00000000-0000-4000-8000-000000000001"

@Entity(tableName = "farms")
data class FarmEntity(
  @PrimaryKey val uuid: String = UUID.randomUUID().toString(),
  val name: String,
  val location: String = "",
  val ownerName: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
