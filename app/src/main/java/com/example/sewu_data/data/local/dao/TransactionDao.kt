package com.example.sewu_data.data.local.dao

import androidx.room.*
import com.example.sewu_data.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE traderId = :traderId
        ORDER BY createdAt DESC
    """)
    fun getTransactionsByTrader(traderId: Int): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE month = :month AND year = :year
        ORDER BY createdAt DESC
    """)
    fun getTransactionsByPeriod(month: String, year: Int): Flow<List<TransactionEntity>>

    @Query("""
        SELECT COUNT(*) FROM transactions
        WHERE traderId = :traderId
          AND month = :month
          AND year = :year
          AND week = :week
          AND id != :excludeId
    """)
    suspend fun countDuplicatePeriod(
        traderId: Int, month: String, year: Int, week: String, excludeId: Int
    ): Int

    @Query("""
        SELECT * FROM transactions
        WHERE traderId = :traderId
          AND month = :month
          AND year = :year
          AND week = :week
        LIMIT 1
    """)
    suspend fun findTransactionForImport(
        traderId: Int, month: String, year: Int, week: String
    ): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT COALESCE(SUM(keping), 0) FROM transactions")
    fun getTotalKeping(): Flow<Long>

    @Query("SELECT COALESCE(SUM(omzet), 0) FROM transactions")
    fun getTotalOmzet(): Flow<Long>

    @Query("SELECT COALESCE(SUM(netIncome), 0) FROM transactions")
    fun getTotalNetIncome(): Flow<Long>

    @Query("SELECT COUNT(*) FROM transactions")
    fun getTransactionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCountForImport(): Int

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    @Query("SELECT COALESCE(SUM(keping), 0) FROM transactions")
    suspend fun getTotalKepingForImport(): Long

    @Query("SELECT COALESCE(SUM(omzet), 0) FROM transactions")
    suspend fun getTotalOmzetForImport(): Long

    @Query("SELECT COALESCE(SUM(netIncome), 0) FROM transactions")
    suspend fun getTotalNetIncomeForImport(): Long
}
