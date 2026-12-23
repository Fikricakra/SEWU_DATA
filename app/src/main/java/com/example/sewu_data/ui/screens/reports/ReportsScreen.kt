
package com.example.sewu_data.ui.screens.reports

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.export.ReportExportData
import com.example.sewu_data.data.export.ReportExportRow
import com.example.sewu_data.data.export.ReportExporter
import com.example.sewu_data.data.local.entity.TransactionEntity
import com.example.sewu_data.ui.theme.*
import com.example.sewu_data.ui.components.SewuPageHeader
import com.example.sewu_data.ui.components.SewuDropdownField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale

private val reportLocale = Locale.forLanguageTag("id-ID")

private val reportMonths = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private val reportWeeks = (1..5).map { "Minggu $it" }

private val reportTypes = listOf(
    "Mingguan",
    "Bulanan",
    "Tahunan",
    "Per Pedagang"
)

private data class ReportRow(
    val label: String,
    val transactionCount: Int,
    val keping: Long,
    val omzet: Long,
    val deduction: Long,
    val netIncome: Long
)

private fun reportNumber(value: Long): String =
    NumberFormat.getNumberInstance(reportLocale).format(value)

private fun reportMoney(value: Long): String =
    "Rp${reportNumber(value)}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    showPageHeader: Boolean = true,
    hubHeaderContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container

    val transactions by container.transactionRepository
        .allTransactions.collectAsState(initial = emptyList())

    val traders by container.traderRepository
        .allTraders.collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()

    var selectedType by remember { mutableStateOf("Bulanan") }
    var selectedYear by remember { mutableStateOf("Semua Tahun") }
    var selectedMonth by remember { mutableStateOf("Semua Bulan") }
    var selectedWeek by remember { mutableStateOf("Semua Minggu") }
    var selectedTraderId by remember { mutableIntStateOf(0) }

    var pendingExport by remember {
        mutableStateOf<ReportExportData?>(null)
    }

    // =========================================================
    // DATA FILTER
    // =========================================================

    val years = remember(transactions) {
        (
                transactions.map { it.year } +
                        Calendar.getInstance().get(Calendar.YEAR)
                ).distinct().sortedDescending()
    }

    val yearOptions = remember(years) {
        listOf("Semua Tahun") + years.map(Int::toString)
    }

    val traderOptions = remember(traders) {
        listOf("Semua Pedagang") + traders.map { it.name }
    }

    val selectedTraderName =
        traders.firstOrNull { it.id == selectedTraderId }?.name
            ?: "Semua Pedagang"

    val effectiveMonth =
        if (selectedType == "Bulanan" || selectedType == "Mingguan") {
            selectedMonth
        } else {
            "Semua Bulan"
        }

    val effectiveWeek =
        if (selectedType == "Mingguan") {
            selectedWeek
        } else {
            "Semua Minggu"
        }

    val filteredTransactions = remember(
        transactions,
        selectedYear,
        effectiveMonth,
        effectiveWeek,
        selectedTraderId
    ) {
        transactions.filter { tx ->
            (selectedYear == "Semua Tahun" ||
                    tx.year.toString() == selectedYear) &&
                    (effectiveMonth == "Semua Bulan" ||
                            tx.month == effectiveMonth) &&
                    (effectiveWeek == "Semua Minggu" ||
                            tx.week == effectiveWeek) &&
                    (selectedTraderId == 0 ||
                            tx.traderId == selectedTraderId)
        }
    }

    // =========================================================
    // PEMBENTUKAN DATA LAPORAN
    // =========================================================

    val traderNames = remember(traders) {
        traders.associate { it.id to it.name }
    }

    val reportRows = remember(
        filteredTransactions,
        selectedType,
        traderNames
    ) {
        fun summarize(
            label: String,
            rows: List<TransactionEntity>
        ) = ReportRow(
            label = label,
            transactionCount = rows.size,
            keping = rows.sumOf { it.keping },
            omzet = rows.sumOf { it.omzet },
            deduction = rows.sumOf { it.deductionAmount },
            netIncome = rows.sumOf { it.netIncome }
        )

        when (selectedType) {

            "Mingguan" -> filteredTransactions
                .groupBy {
                    Triple(it.year, it.month, it.week)
                }
                .entries
                .sortedWith(
                    compareByDescending<
                            Map.Entry<
                                    Triple<Int, String, String>,
                                    List<TransactionEntity>
                                    >
                            > { it.key.first }
                        .thenByDescending {
                            reportMonths.indexOf(it.key.second)
                        }
                        .thenByDescending {
                            it.key.third.filter(Char::isDigit)
                                .toIntOrNull() ?: 0
                        }
                )
                .map { (key, rows) ->
                    summarize(
                        "${key.third} · ${key.second} ${key.first}",
                        rows
                    )
                }

            "Bulanan" -> filteredTransactions
                .groupBy { it.year to it.month }
                .entries
                .sortedWith(
                    compareByDescending<
                            Map.Entry<
                                    Pair<Int, String>,
                                    List<TransactionEntity>
                                    >
                            > { it.key.first }
                        .thenByDescending {
                            reportMonths.indexOf(it.key.second)
                        }
                )
                .map { (key, rows) ->
                    summarize(
                        "${key.second} ${key.first}",
                        rows
                    )
                }

            "Tahunan" -> filteredTransactions
                .groupBy { it.year }
                .toSortedMap(compareByDescending { it })
                .map { (year, rows) ->
                    summarize(year.toString(), rows)
                }

            else -> filteredTransactions
                .groupBy { it.traderId }
                .mapNotNull { (traderId, rows) ->
                    val name = traderNames[traderId]
                        ?: return@mapNotNull null

                    summarize(name, rows)
                }
                .sortedByDescending { it.omzet }
        }
    }

    // =========================================================
    // TOTAL KEUANGAN
    // =========================================================

    val totalTransactions = filteredTransactions.size
    val totalKeping = filteredTransactions.sumOf { it.keping }
    val totalOmzet = filteredTransactions.sumOf { it.omzet }
    val totalDeduction = filteredTransactions.sumOf {
        it.deductionAmount
    }
    val totalNetIncome = filteredTransactions.sumOf {
        it.netIncome
    }

    // =========================================================
    // INFORMASI EKSPOR
    // =========================================================

    val filterDescription = buildString {
        append("Jenis: ").append(selectedType)
        append(" | Tahun: ").append(selectedYear)
        append(" | Bulan: ").append(effectiveMonth)

        if (selectedType == "Mingguan") {
            append(" | Minggu: ").append(effectiveWeek)
        }

        append(" | Pedagang: ").append(selectedTraderName)
    }

    val generatedAt = remember(
        totalTransactions,
        totalOmzet,
        filterDescription
    ) {
        SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            reportLocale
        ).format(Date())
    }

    val reportTitle =
        "Laporan ${
            if (selectedType == "Per Pedagang") {
                "Per Pedagang"
            } else {
                selectedType
            }
        }"

    val exportData = ReportExportData(
        title = reportTitle,
        filterDescription = filterDescription,
        generatedAt = generatedAt,
        rows = reportRows.map {
            ReportExportRow(
                it.label,
                it.transactionCount,
                it.keping,
                it.omzet,
                it.deduction,
                it.netIncome
            )
        },
        totalTransactions = totalTransactions,
        totalKeping = totalKeping,
        totalOmzet = totalOmzet,
        totalDeduction = totalDeduction,
        totalNetIncome = totalNetIncome
    )

    // =========================================================
    // EKSPOR PDF
    // =========================================================

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/pdf"
        )
    ) { uri ->

        val payload = pendingExport

        if (uri != null && payload != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        ReportExporter.writePdf(
                            context,
                            uri,
                            payload
                        )
                    }
                }

                Toast.makeText(
                    context,
                    if (result.isSuccess) {
                        "Laporan PDF berhasil disimpan."
                    } else {
                        "Gagal menyimpan PDF: ${
                            result.exceptionOrNull()?.message
                        }"
                    },
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =========================================================
    // EKSPOR EXCEL
    // =========================================================

    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )
    ) { uri ->

        val payload = pendingExport

        if (uri != null && payload != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        ReportExporter.writeExcel(
                            context,
                            uri,
                            payload
                        )
                    }
                }

                Toast.makeText(
                    context,
                    if (result.isSuccess) {
                        "Laporan Excel berhasil disimpan."
                    } else {
                        "Gagal menyimpan Excel: ${
                            result.exceptionOrNull()?.message
                        }"
                    },
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =========================================================
    // RESPONSIVE LAYOUT
    // =========================================================

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
    ) {

        val isWideLayout = maxWidth >= 600.dp

        val horizontalPadding = if (isWideLayout) {
            24.dp
        } else {
            18.dp
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = horizontalPadding,
                    vertical = 14.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // HEADER HUB

            if (hubHeaderContent != null) {
                hubHeaderContent()
                Spacer(Modifier.height(12.dp))
            }

            if (showPageHeader) {
                SewuPageHeader(
                    eyebrow = "Analisis",
                    title = "Laporan Keuangan",
                    subtitle = "Rekapitulasi transaksi dan hasil penjualan SEWU DATA"
                )
            }

            // =================================================
            // FILTER LAPORAN
            // =================================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = White
                )
            ) {
                Column(
                    Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.FilterAlt,
                            contentDescription = null,
                            tint = Terracotta,
                            modifier = Modifier.size(18.dp)
                        )

                        Text(
                            "Pengaturan Laporan",
                            color = Espresso,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    ReportDropdown(
                        "Jenis Laporan",
                        selectedType,
                        reportTypes
                    ) {
                        selectedType = it
                        selectedMonth = "Semua Bulan"
                        selectedWeek = "Semua Minggu"
                    }

                    // Filter Tahun dan Pedagang

                    if (isWideLayout) {

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(Modifier.weight(1f)) {
                                ReportDropdown(
                                    "Tahun",
                                    selectedYear,
                                    yearOptions
                                ) {
                                    selectedYear = it
                                }
                            }

                            Box(Modifier.weight(1f)) {
                                ReportDropdown(
                                    "Pedagang",
                                    selectedTraderName,
                                    traderOptions
                                ) { name ->
                                    selectedTraderId =
                                        if (name == "Semua Pedagang") {
                                            0
                                        } else {
                                            traders.firstOrNull {
                                                it.name == name
                                            }?.id ?: 0
                                        }
                                }
                            }
                        }

                    } else {

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReportDropdown(
                                "Tahun",
                                selectedYear,
                                yearOptions
                            ) {
                                selectedYear = it
                            }

                            ReportDropdown(
                                "Pedagang",
                                selectedTraderName,
                                traderOptions
                            ) { name ->
                                selectedTraderId =
                                    if (name == "Semua Pedagang") {
                                        0
                                    } else {
                                        traders.firstOrNull {
                                            it.name == name
                                        }?.id ?: 0
                                    }
                            }
                        }
                    }

                    if (
                        selectedType == "Bulanan" ||
                        selectedType == "Mingguan"
                    ) {
                        ReportDropdown(
                            "Bulan",
                            selectedMonth,
                            listOf("Semua Bulan") + reportMonths
                        ) {
                            selectedMonth = it
                        }
                    }

                    if (selectedType == "Mingguan") {
                        ReportDropdown(
                            "Minggu",
                            selectedWeek,
                            listOf("Semua Minggu") + reportWeeks
                        ) {
                            selectedWeek = it
                        }
                    }

                    Text(
                        "Data laporan mengikuti filter yang dipilih dan tersimpan di perangkat.",
                        color = MutedBrown,
                        fontSize = 10.sp
                    )
                }
            }

            // Ringkasan agregat sengaja tidak ditampilkan ulang.
            // Total tetap dimasukkan ke file ekspor PDF dan Excel.

            // =================================================
            // TOMBOL EKSPOR
            // =================================================

            if (isWideLayout) {

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = {
                            pendingExport = exportData

                            pdfLauncher.launch(
                                "SEWU_DATA_${
                                    selectedType.replace(" ", "_")
                                }_${System.currentTimeMillis()}.pdf"
                            )
                        },
                        enabled = filteredTransactions.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            "Ekspor PDF",
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = {
                            pendingExport = exportData

                            excelLauncher.launch(
                                "SEWU_DATA_${
                                    selectedType.replace(" ", "_")
                                }_${System.currentTimeMillis()}.xlsx"
                            )
                        },
                        enabled = filteredTransactions.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Terracotta
                        )
                    ) {
                        Icon(
                            Icons.Default.TableView,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            "Ekspor Excel",
                            fontSize = 12.sp
                        )
                    }
                }

            } else {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = {
                            pendingExport = exportData

                            pdfLauncher.launch(
                                "SEWU_DATA_${
                                    selectedType.replace(" ", "_")
                                }_${System.currentTimeMillis()}.pdf"
                            )
                        },
                        enabled = filteredTransactions.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            "Ekspor PDF",
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = {
                            pendingExport = exportData

                            excelLauncher.launch(
                                "SEWU_DATA_${
                                    selectedType.replace(" ", "_")
                                }_${System.currentTimeMillis()}.xlsx"
                            )
                        },
                        enabled = filteredTransactions.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Terracotta
                        )
                    ) {
                        Icon(
                            Icons.Default.TableView,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            "Ekspor Excel",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // =================================================
            // RINCIAN REKAPITULASI
            // =================================================

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Rincian Rekapitulasi",
                    color = Espresso,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${reportRows.size} baris",
                    color = MutedBrown,
                    fontSize = 11.sp
                )
            }

            if (reportRows.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    )
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Assessment,
                            contentDescription = null,
                            tint = MutedBrown,
                            modifier = Modifier.size(34.dp)
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Belum ada data laporan",
                            color = Espresso,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "Ubah filter atau tambahkan transaksi terlebih dahulu.",
                            color = MutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }

            } else {

                reportRows.forEachIndexed { index, row ->
                    ReportDetailCard(
                        index + 1,
                        row
                    )
                }

                Text(
                    "Total keseluruhan tetap disertakan dalam file PDF dan Excel.",
                    color = MutedBrown,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// =============================================================
// DROPDOWN LAPORAN
// =============================================================

@Composable
private fun ReportDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    SewuDropdownField(
        label,
        selected,
        options,
        onSelected
    )
}

// =============================================================
// BARIS RINGKASAN
// =============================================================

@Composable
private fun ReportSummaryLine(
    label: String,
    value: String,
    emphasize: Boolean = false
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (emphasize) Espresso else MutedBrown,
            fontWeight = if (emphasize) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            value,
            color = if (emphasize) Terracotta else Espresso,
            fontWeight = if (emphasize) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            },
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =============================================================
// KARTU DETAIL LAPORAN
// =============================================================

@Composable
private fun ReportDetailCard(
    index: Int,
    row: ReportRow
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        )
    ) {
        Column(
            Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "$index. ${row.label}",
                    color = Espresso,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "${row.transactionCount} transaksi",
                    color = MutedBrown,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }

            Text(
                "${reportNumber(row.keping)} keping",
                color = MutedBrown,
                fontSize = 10.sp
            )

            HorizontalDivider(color = CardBorder)

            ReportSummaryLine(
                "Omzet",
                reportMoney(row.omzet)
            )

            ReportSummaryLine(
                "Potongan pengelola",
                reportMoney(row.deduction)
            )

            ReportSummaryLine(
                "Pendapatan bersih",
                reportMoney(row.netIncome),
                emphasize = true
            )
        }
    }
}
