package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class StockCategory(val label: String) {
  FEED("Feed & Grain"),
  SUPPLEMENT("Supplements"),
  MEDICINE("Vaccines & Vet"),
  BEDDING("Bedding & Litter"),
  EQUIPMENT("Supplies & Bands"),
}

@Entity(
  tableName = "stock_items",
  indices = [
    Index(value = ["farmId"]),
    Index(value = ["sku"]),
  ],
)
data class StockItemEntity(
  @PrimaryKey val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val sku: String,
  val name: String,
  val category: String = StockCategory.FEED.name,
  val unitLabel: String = "units",
  val reorderThresholdQty: Int = 5,
  val createdAt: Long = System.currentTimeMillis(),
)
