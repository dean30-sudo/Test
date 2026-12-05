package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockLedgerEntryEntity
import kotlinx.coroutines.flow.Flow

data class StockBalanceProjection(
  val stockItemUuid: String,
  val totalQty: Int,
)

@Dao
interface StockDao {
  @Query("SELECT * FROM stock_items WHERE farmId = :farmId ORDER BY name ASC")
  fun observeStockItemsByFarm(farmId: String): Flow<List<StockItemEntity>>

  @Query("SELECT * FROM stock_ledger_entries WHERE farmId = :farmId ORDER BY createdAt DESC")
  fun observeLedgerEntriesByFarm(farmId: String): Flow<List<StockLedgerEntryEntity>>

  @Query(
    """
    SELECT stockItemUuid, COALESCE(SUM(quantityDelta), 0) AS totalQty
    FROM stock_ledger_entries
    WHERE farmId = :farmId
    GROUP BY stockItemUuid
    """
  )
  fun observeStockBalances(farmId: String): Flow<List<StockBalanceProjection>>

  @Query("SELECT COALESCE(SUM(quantityDelta), 0) FROM stock_ledger_entries WHERE stockItemUuid = :stockItemUuid")
  suspend fun getCurrentQuantitySync(stockItemUuid: String): Int

  @Query("SELECT * FROM stock_ledger_entries WHERE uuid = :uuid")
  suspend fun getLedgerEntryByUuid(uuid: String): StockLedgerEntryEntity?

  @Query("SELECT COUNT(*) FROM stock_ledger_entries WHERE reversedEntryUuid = :targetUuid")
  suspend fun countReversalsFor(targetUuid: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStockItem(item: StockItemEntity)

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertLedgerEntry(entry: StockLedgerEntryEntity)
}
