package com.example.sewu_data.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.sewu_data.data.local.dao.TransactionDao
import com.example.sewu_data.data.local.entity.TransactionEntity

class TransactionRepository(
    private val transactionDao: TransactionDao
) {

    val allTransactions = transactionDao.getAllTransactions()
    val totalKeping = transactionDao.getTotalKeping()
    val totalOmzet = transactionDao.getTotalOmzet()
    val totalNetIncome = transactionDao.getTotalNetIncome()
    val transactionCount = transactionDao.getTransactionCount()

    fun getTransactionsByTrader(traderId: Int) =
        transactionDao.getTransactionsByTrader(traderId)

    fun getTransactionsByPeriod(month: String, year: Int) =
        transactionDao.getTransactionsByPeriod(month, year)

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        validateTransaction(transaction)
        ensurePeriodIsAvailable(transaction, excludeId = 0)

        return try {
            transactionDao.insertTransaction(transaction)
        } catch (error: SQLiteConstraintException) {
            throw IllegalArgumentException(duplicateMessage, error)
        }
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        require(transaction.id > 0) { "ID transaksi tidak valid." }
        validateTransaction(transaction)
        ensurePeriodIsAvailable(transaction, excludeId = transaction.id)

        try {
            transactionDao.updateTransaction(transaction)
        } catch (error: SQLiteConstraintException) {
            throw IllegalArgumentException(duplicateMessage, error)
        }
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        require(transaction.id > 0) { "ID transaksi tidak valid." }
        transactionDao.deleteTransaction(transaction)
    }

    private fun validateTransaction(transaction: TransactionEntity) {
        require(transaction.traderId > 0) { "Pilih pedagang terlebih dahulu." }
        require(transaction.month in months) { "Bulan transaksi tidak valid." }
        require(transaction.year in 2000..2100) { "Tahun transaksi harus antara 2000 sampai 2100." }
        require(transaction.week in weeks) { "Periode minggu tidak valid." }
        require(transaction.keping in 1L..MAX_KEPING) {
            "Jumlah keping harus antara 1 sampai ${MAX_KEPING} keping."
        }
        require(transaction.pricePerKeping == PRICE_PER_KEPING) {
            "Harga per keping harus Rp2.000."
        }
        require(transaction.deductionRate == DEDUCTION_RATE) {
            "Potongan pengelola harus 20%."
        }

        // Batas keping di atas menjaga perkalian tetap berada dalam rentang Long.
        val expectedOmzet = transaction.keping * PRICE_PER_KEPING
        val expectedDeduction = expectedOmzet * DEDUCTION_RATE / 100L
        val expectedNetIncome = expectedOmzet - expectedDeduction

        require(transaction.omzet == expectedOmzet) { "Perhitungan omzet tidak sesuai." }
        require(transaction.deductionAmount == expectedDeduction) { "Perhitungan potongan tidak sesuai." }
        require(transaction.netIncome == expectedNetIncome) { "Perhitungan pendapatan bersih tidak sesuai." }
    }

    private suspend fun ensurePeriodIsAvailable(
        transaction: TransactionEntity,
        excludeId: Int
    ) {
        val duplicateCount = transactionDao.countDuplicatePeriod(
            traderId = transaction.traderId,
            month = transaction.month,
            year = transaction.year,
            week = transaction.week,
            excludeId = excludeId
        )
        require(duplicateCount == 0) { duplicateMessage }
    }

    private companion object {
        const val PRICE_PER_KEPING = 2_000L
        const val DEDUCTION_RATE = 20
        const val MAX_KEPING = 999_999_999L
        const val duplicateMessage =
            "Transaksi pedagang ini untuk periode tersebut sudah tercatat. Buka Riwayat untuk mengeditnya."

        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val weeks = (1..5).map { "Minggu $it" }
    }
}
