package com.example.sewu_data.data.di

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.example.sewu_data.data.local.SewuDatabase
import com.example.sewu_data.data.local.entity.MerchantAttendanceEntity
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.data.local.entity.TransactionEntity
import com.example.sewu_data.data.repository.TraderRepository
import com.example.sewu_data.data.repository.TransactionRepository
import org.json.JSONObject
import java.util.Locale

/**
 * Hasil import historis. Fungsi import tidak dijalankan otomatis saat AppContainer dibuat.
 */
data class HistoricalImportResult(
    val tradersAdded: Int,
    val transactionsAdded: Int,
    val transactionsSkipped: Int,
    val attendanceAdded: Int,
    val attendanceSkipped: Int,
    val datasetAlreadyMarkedImported: Boolean = false
)

class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database = SewuDatabase.getDatabase(appContext)

    val traderRepository by lazy { TraderRepository(database.traderDao()) }
    val transactionRepository by lazy { TransactionRepository(database.transactionDao()) }
    val merchantAttendanceDao by lazy { database.merchantAttendanceDao() }

    /**
     * Jalankan hanya dari aksi eksplisit pengguna/admin.
     * Aman dipanggil ulang: record identik dilewati, record berbeda pada key sama membatalkan
     * seluruh transaksi. Tidak ada penghapusan atau penimpaan data lama.
     */
    suspend fun importHistoricalRekapSafely(): HistoricalImportResult {
        val preferences = appContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val alreadyMarked =
            preferences.getBoolean(PREF_IMPORTED, false) &&
                    preferences.getString("dataset_id", null) == EXPECTED_DATASET_ID

        // Jika sudah berhasil diimpor, jangan jalankan ulang.
        if (alreadyMarked) {
            Log.i(TAG, "Dataset historis sudah terpasang. Import dilewati.")

            return HistoricalImportResult(
                tradersAdded = 0,
                transactionsAdded = 0,
                transactionsSkipped = 0,
                attendanceAdded = 0,
                attendanceSkipped = 0,
                datasetAlreadyMarkedImported = true
            )
        }

        // Validasi JSON sebelum menyentuh database.
        val parsed = parseAndValidateDataset()

        val result = database.withTransaction {
            val traderDao = database.traderDao()
            val transactionDao = database.transactionDao()
            val attendanceDao = database.merchantAttendanceDao()

            val existingTraders = traderDao.getAllTradersForImport()
            val tradersByNormalizedName =
                existingTraders.groupBy { normalizeName(it.name) }

            // Nama pedagang ganda dalam database harus diselesaikan manual.
            tradersByNormalizedName.forEach { (key, matches) ->
                check(matches.size == 1) {
                    "Ditemukan ${matches.size} pedagang dengan nama '$key'. " +
                            "Import dibatalkan tanpa mengubah data lama."
                }
            }

            val traderIds = mutableMapOf<String, Int>()
            val knownTraders = tradersByNormalizedName.toMutableMap()

            var tradersAdded = 0

            for (sourceTrader in parsed.traders) {
                val key = normalizeName(sourceTrader.name)
                val existing = knownTraders[key]?.singleOrNull()

                if (existing != null) {
                    traderIds[key] = existing.id
                } else {
                    val newId = traderDao.insertTrader(sourceTrader).toInt()

                    traderIds[key] = newId
                    knownTraders[key] = listOf(sourceTrader.copy(id = newId))
                    tradersAdded++
                }
            }

            var transactionsAdded = 0
            var transactionsSkipped = 0

            for (source in parsed.transactions) {
                val traderId = traderIds[normalizeName(source.traderName)]
                    ?: error("Pedagang transaksi tidak ditemukan: ${source.traderName}")

                val candidate = TransactionEntity(
                    traderId = traderId,
                    month = source.month,
                    year = source.year,
                    week = source.week,
                    keping = source.keping,
                    pricePerKeping = source.pricePerKeping,
                    omzet = source.omzet,
                    deductionRate = source.deductionRate,
                    deductionAmount = source.deductionAmount,
                    netIncome = source.netIncome,
                    createdAt = source.createdAt
                )

                val existing = transactionDao.findTransactionForImport(
                    traderId,
                    source.month,
                    source.year,
                    source.week
                )

                if (existing == null) {
                    transactionDao.insertTransaction(candidate)
                    transactionsAdded++
                } else {
                    check(existing.sameImportValues(candidate)) {
                        "Konflik transaksi: ${source.traderName} | " +
                                "${source.month} ${source.year} | ${source.week}. " +
                                "Data lama tidak diubah."
                    }

                    transactionsSkipped++
                }
            }

            var attendanceAdded = 0
            var attendanceSkipped = 0

            for (source in parsed.attendance) {
                val traderId = traderIds[normalizeName(source.traderName)]
                    ?: error("Pedagang kehadiran tidak ditemukan: ${source.traderName}")

                val candidate = MerchantAttendanceEntity(
                    traderId = traderId,
                    month = source.month,
                    year = source.year,
                    week = source.week,
                    sessionDate = source.sessionDate,
                    status = source.status,
                    sourceSheet = source.sourceSheet,
                    sourceRow = source.sourceRow,
                    sourceKeping = source.sourceKeping,
                    sourceOmzet = source.sourceOmzet,
                    note = source.note
                )

                val existing = attendanceDao.findAttendanceForImport(
                    traderId,
                    source.month,
                    source.year,
                    source.week
                )

                if (existing == null) {
                    attendanceDao.insertAttendance(candidate)
                    attendanceAdded++
                } else {
                    check(existing.sameImportValues(candidate)) {
                        "Konflik kehadiran: ${source.traderName} | " +
                                "${source.month} ${source.year} | ${source.week}. " +
                                "Data lama tidak diubah."
                    }

                    attendanceSkipped++
                }
            }

            HistoricalImportResult(
                tradersAdded = tradersAdded,
                transactionsAdded = transactionsAdded,
                transactionsSkipped = transactionsSkipped,
                attendanceAdded = attendanceAdded,
                attendanceSkipped = attendanceSkipped
            )
        }

        // Tandai selesai hanya setelah transaksi Room berhasil commit.
        val saved = preferences.edit()
            .putBoolean(PREF_IMPORTED, true)
            .putString("dataset_id", EXPECTED_DATASET_ID)
            .commit()

        check(saved) {
            "Import database berhasil, tetapi status import gagal disimpan. " +
                    "Import aman dijalankan ulang."
        }

        Log.i(
            TAG,
            "Import selesai: pedagang +${result.tradersAdded}, " +
                    "transaksi +${result.transactionsAdded}/skip ${result.transactionsSkipped}, " +
                    "kehadiran +${result.attendanceAdded}/skip ${result.attendanceSkipped}."
        )

        return result
    }


    private fun parseAndValidateDataset(): ParsedDataset {
        val jsonText = appContext.assets.open(IMPORT_ASSET)
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(jsonText)

        check(root.getInt("formatVersion") == 1) { "Versi format JSON tidak didukung." }
        check(root.getString("datasetId") == EXPECTED_DATASET_ID) { "Dataset ID tidak sesuai." }

        val traderArray = root.getJSONArray("traders")
        val transactionArray = root.getJSONArray("transactions")
        val attendanceArray = root.getJSONArray("attendance")

        check(traderArray.length() == EXPECTED_TRADERS) { "Jumlah pedagang sumber tidak sesuai." }
        check(transactionArray.length() == EXPECTED_TRANSACTIONS) { "Jumlah transaksi sumber tidak sesuai." }
        check(attendanceArray.length() == EXPECTED_ATTENDANCE) { "Jumlah kehadiran sumber tidak sesuai." }

        val traders = mutableListOf<TraderEntity>()
        val traderKeys = mutableSetOf<String>()

        for (i in 0 until traderArray.length()) {
            val item = traderArray.getJSONObject(i)
            val name = item.getString("name").trim()
            val key = normalizeName(name)
            check(name.isNotBlank()) { "Nama pedagang kosong pada indeks $i." }
            check(traderKeys.add(key)) { "Nama pedagang duplikat dalam JSON: $name." }

            traders += TraderEntity(
                name = name,
                phone = item.optString("phone", ""),
                address = item.optString("address", ""),
                isActive = item.optBoolean("isActive", true)
            )
        }

        val transactions = mutableListOf<SourceTransaction>()
        val transactionKeys = mutableSetOf<String>()

        for (i in 0 until transactionArray.length()) {
            val item = transactionArray.getJSONObject(i)
            val traderName = item.getString("traderName")
            val traderKey = normalizeName(traderName)
            check(traderKey in traderKeys) { "Pedagang transaksi tidak ditemukan: $traderName." }

            val month = item.getString("month")
            val year = item.getInt("year")
            val week = item.getString("week")
            val key = periodKey(traderKey, month, year, week)
            check(transactionKeys.add(key)) { "Transaksi duplikat dalam JSON: $key." }

            val record = SourceTransaction(
                traderName = traderName,
                month = month,
                year = year,
                week = week,
                keping = item.getLong("keping"),
                pricePerKeping = item.getLong("pricePerKeping"),
                omzet = item.getLong("omzet"),
                deductionRate = item.getInt("deductionRate"),
                deductionAmount = item.getLong("deductionAmount"),
                netIncome = item.getLong("netIncome"),
                createdAt = item.getLong("createdAt")
            )

            check(record.keping >= 0L && record.pricePerKeping >= 0L) {
                "Nilai keping/harga tidak valid pada transaksi $key."
            }
            check(record.omzet == record.keping * record.pricePerKeping) {
                "Perhitungan omzet tidak cocok pada transaksi $key."
            }
            check(record.deductionRate in 0..100) { "Persentase potongan tidak valid pada transaksi $key." }
            check(record.deductionAmount == record.omzet * record.deductionRate / 100L) {
                "Perhitungan potongan tidak cocok pada transaksi $key."
            }
            check(record.netIncome == record.omzet - record.deductionAmount) {
                "Perhitungan pendapatan bersih tidak cocok pada transaksi $key."
            }

            transactions += record
        }

        val attendance = mutableListOf<SourceAttendance>()
        val attendanceKeys = mutableSetOf<String>()
        val statusCounts = mutableMapOf<String, Int>()

        for (i in 0 until attendanceArray.length()) {
            val item = attendanceArray.getJSONObject(i)
            val traderName = item.getString("traderName")
            val traderKey = normalizeName(traderName)
            check(traderKey in traderKeys) { "Pedagang kehadiran tidak ditemukan: $traderName." }

            val month = item.getString("month")
            val year = item.getInt("year")
            val week = item.getString("week")
            val key = periodKey(traderKey, month, year, week)
            check(attendanceKeys.add(key)) { "Kehadiran duplikat dalam JSON: $key." }

            val status = item.getString("status")
            check(status in ALLOWED_STATUSES) { "Status kehadiran tidak dikenal: $status." }
            statusCounts[status] = (statusCounts[status] ?: 0) + 1

            attendance += SourceAttendance(
                traderName = traderName,
                month = month,
                year = year,
                week = week,
                sessionDate = item.getLong("sessionDate"),
                status = status,
                sourceSheet = item.getString("sourceSheet"),
                sourceRow = item.getInt("sourceRow"),
                sourceKeping = item.optString("sourceKeping", ""),
                sourceOmzet = if (item.isNull("sourceOmzet")) null else item.getLong("sourceOmzet"),
                note = item.optString("note", "")
            )
        }

        check(statusCounts["ON"] == 920) { "Jumlah status ON tidak sesuai." }
        check(statusCounts["UNKNOWN"] == 265) { "Jumlah status UNKNOWN tidak sesuai." }
        check(statusCounts["INCOMPLETE"] == 5) { "Jumlah status INCOMPLETE tidak sesuai." }

        check(transactions.sumOf { it.keping } == EXPECTED_KEPING) { "Total keping JSON tidak sesuai." }
        check(transactions.sumOf { it.omzet } == EXPECTED_OMZET) { "Total omzet JSON tidak sesuai." }
        check(transactions.sumOf { it.deductionAmount } == EXPECTED_DEDUCTION) { "Total potongan JSON tidak sesuai." }
        check(transactions.sumOf { it.netIncome } == EXPECTED_NET_INCOME) { "Total pendapatan bersih JSON tidak sesuai." }

        return ParsedDataset(traders, transactions, attendance)
    }

    private fun normalizeName(name: String): String =
        name.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

    private fun periodKey(traderName: String, month: String, year: Int, week: String) =
        "$traderName|$month|$year|$week"

    private fun TransactionEntity.sameImportValues(other: TransactionEntity): Boolean =
        traderId == other.traderId &&
            month == other.month && year == other.year && week == other.week &&
            keping == other.keping && pricePerKeping == other.pricePerKeping &&
            omzet == other.omzet && deductionRate == other.deductionRate &&
            deductionAmount == other.deductionAmount && netIncome == other.netIncome &&
            createdAt == other.createdAt

    private fun MerchantAttendanceEntity.sameImportValues(other: MerchantAttendanceEntity): Boolean =
        traderId == other.traderId &&
            month == other.month && year == other.year && week == other.week &&
            sessionDate == other.sessionDate && status == other.status &&
            sourceSheet == other.sourceSheet && sourceRow == other.sourceRow &&
            sourceKeping == other.sourceKeping && sourceOmzet == other.sourceOmzet &&
            note == other.note

    private data class ParsedDataset(
        val traders: List<TraderEntity>,
        val transactions: List<SourceTransaction>,
        val attendance: List<SourceAttendance>
    )

    private data class SourceTransaction(
        val traderName: String, val month: String, val year: Int, val week: String,
        val keping: Long, val pricePerKeping: Long, val omzet: Long,
        val deductionRate: Int, val deductionAmount: Long, val netIncome: Long,
        val createdAt: Long
    )

    private data class SourceAttendance(
        val traderName: String, val month: String, val year: Int, val week: String,
        val sessionDate: Long, val status: String, val sourceSheet: String,
        val sourceRow: Int, val sourceKeping: String, val sourceOmzet: Long?,
        val note: String
    )

    companion object {
        private const val TAG = "SewuDataImport"
        private const val IMPORT_ASSET = "sewu_rekap_import_2025_10_2026_10.json"
        private const val PREFS_NAME = "sewu_data_import_status"
        private const val PREF_IMPORTED = "rekap_2025_10_2026_10_imported"
        private const val EXPECTED_DATASET_ID = "sewu_rekap_2025_10_to_2026_10"

        private const val EXPECTED_TRADERS = 46
        private const val EXPECTED_TRANSACTIONS = 920
        private const val EXPECTED_ATTENDANCE = 1190

        private const val EXPECTED_KEPING = 174556L
        private const val EXPECTED_OMZET = 349112000L
        private const val EXPECTED_DEDUCTION = 69822400L
        private const val EXPECTED_NET_INCOME = 279289600L

        private val ALLOWED_STATUSES =
            setOf("ON", "OFF", "UNKNOWN", "INCOMPLETE", "ZERO_RECORDED")
    }

    fun logHistoricalImportStatus() {
        val preferences = appContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val imported = preferences.getBoolean(
            PREF_IMPORTED,
            false
        )

        val datasetId = preferences.getString(
            "dataset_id",
            null
        )

        Log.d(
            TAG,
            """
        Historical Import Status
        imported = $imported
        datasetId = $datasetId
        expectedDatasetId = $EXPECTED_DATASET_ID
        """.trimIndent()
        )
    }
}
