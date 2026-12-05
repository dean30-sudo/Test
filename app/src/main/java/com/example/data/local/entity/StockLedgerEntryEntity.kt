package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class StockMovementType(val label: String, val isCredit: Boolean) {
  RECEIPT("Stock Receipt (+)", true),
  ISSUE("Manual Issue (-)", false),
  ADJUSTMENT("Audit Adjustment", true),
  SPOILAGE("Spoilage / Loss (-)", false),
  REVERSAL("Ledger Reversal", true),
}

/**
 * Append-only integer stock movement ledger.
 * Quantities are strictly Int (never Float or Double).
 * Feeding observations never write to this table.
 */
@Entity(
  tableName = "stock_ledger_entries",
  indices = [
    Index(value = ["farmId"]),
    Index(value = ["stockItemUuid"]),
    Index(value = ["createdAt"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = StockItemEntity::class,
      parentColumns = ["uuid"],
      childColumns = ["stockItemUuid"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
)
data class StockLedgerEntryEntity(
  @PrimaryKey val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val stockItemUuid: String,
  val movementType: String = StockMovementType.RECEIPT.name,
  val quantityDelta: Int,
  val referenceNote: String = "",
  val evidenceUri: String? = null,
  val recordedBy: String = "Farm Manager",
  val reversedEntryUuid: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
)
