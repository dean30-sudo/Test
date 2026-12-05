package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Append-only financial ledger DAO.
 * Entries cannot be updated or deleted; corrections use compensating reversal entries.
 */
@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions WHERE farmId = :farmId ORDER BY dateMillis DESC, id DESC")
  fun observeTransactionsByFarm(farmId: String): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
  fun observeAllTransactions(): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE uuid = :uuid")
  suspend fun getTransactionByUuid(uuid: String): TransactionEntity?

  @Query("SELECT COUNT(*) FROM transactions WHERE reversedTransactionUuid = :targetUuid")
  suspend fun countReversalsFor(targetUuid: String): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertTransaction(transaction: TransactionEntity): Long
}
