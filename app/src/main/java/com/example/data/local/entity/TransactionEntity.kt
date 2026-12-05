package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class TransactionType(val label: String) {
  INCOME("Income"),
  EXPENSE("Expense"),
}

enum class TransactionCategory(val label: String, val isIncomeDefault: Boolean) {
  FEED("Feed & Grain", false),
  MEDICINE("Vet & Supplements", false),
  EQUIPMENT("Equipment & Pens", false),
  LABOR("Farm Labor", false),
  BIRD_SALE("Bird Sale", true),
  EGG_SALE("Hatching Eggs", true),
  STUD_FEE("Stud Service", true),
  REVERSAL("Ledger Reversal", false),
  OTHER("Other", false),
}

@Entity(
  tableName = "transactions",
  indices = [
    Index(value = ["uuid"], unique = true),
    Index(value = ["farmId"]),
    Index(value = ["birdId"]),
    Index(value = ["dateMillis"]),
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
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val uuid: String = UUID.randomUUID().toString(),
  val farmId: String = DEFAULT_FARM_UUID,
  val type: String = TransactionType.EXPENSE.name,
  val category: String = TransactionCategory.FEED.name,
  val amountCents: Long,
  val title: String,
  val birdId: Long? = null,
  val dateMillis: Long = System.currentTimeMillis(),
  val notes: String = "",
  val reversedTransactionUuid: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
)
