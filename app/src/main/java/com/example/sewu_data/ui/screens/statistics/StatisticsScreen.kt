package com.example.sewu_data.ui.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.ui.theme.*
import com.example.sewu_data.ui.components.SewuPageHeader
import com.example.sewu_data.ui.components.SewuDropdownField
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val statsLocale = Locale.forLanguageTag("id-ID")

private val statsMonths = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private data class ChartPoint(
    val label: String,
    val value: Long
)

private data class TraderPerformance(
    val trader: TraderEntity,
    val transactionCount: Int,
    val keping: Long,
    val omzet: Long,
    val deduction: Long,
    val netIncome: Long
)

private fun statsMoney(value: Long): String =
    "Rp${NumberFormat.getNumberInstance(statsLocale).format(value)}"

private fun statsNumber(value: Long): String =
    NumberFormat.getNumberInstance(statsLocale).format(value)

@Composable
fun StatisticsScreen(
    showPageHeader: Boolean = true,
    hubHeaderContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container

    val transactions by container.transactionRepository
        .allTransactions.collectAsState(initial = emptyList())

    val traders by container.traderRepository
        .allTraders.collectAsState(initial = emptyList())

    var selectedYear by rememberSaveable {
        mutableStateOf("Semua Tahun")
    }

    var selectedTraderId by rememberSaveable {
        mutableIntStateOf(0)
    }

    val years = remember(transactions) {
        transactions.map { it.year }.distinct().sortedDescending()
    }

    val yearOptions = remember(years) {
        listOf("Semua Tahun") + years.map(Int::toString)
    }

    val traderNameOptions = remember(traders) {
        listOf("Semua Pedagang") + traders.map { it.name }
    }

    // Hindari filter tersimpan menunjuk ke tahun/pedagang yang sudah tidak tersedia.
    LaunchedEffect(yearOptions, selectedYear) {
        if (selectedYear !in yearOptions) {
            selectedYear = "Semua Tahun"
        }
    }

    LaunchedEffect(traders, selectedTraderId) {
        if (selectedTraderId != 0 && traders.none { it.id == selectedTraderId }) {
            selectedTraderId = 0
        }
    }

    val selectedTraderName = traders
        .firstOrNull { it.id == selectedTraderId }
        ?.name ?: "Semua Pedagang"

    val filteredTransactions = remember(
        transactions,
        selectedYear,
        selectedTraderId
    ) {
        transactions.filter { tx ->
            (selectedYear == "Semua Tahun" ||
                    tx.year.toString() == selectedYear) &&
                    (selectedTraderId == 0 ||
                            tx.traderId == selectedTraderId)
        }
    }

    val totalTransactions = filteredTransactions.size
    val totalKeping = filteredTransactions.sumOf { it.keping }
    val totalOmzet = filteredTransactions.sumOf { it.omzet }
    val totalDeduction = filteredTransactions.sumOf { it.deductionAmount }
    val totalNetIncome = filteredTransactions.sumOf { it.netIncome }

    val chartPoints = remember(filteredTransactions, selectedYear) {
        if (selectedYear == "Semua Tahun") {
            filteredTransactions
                .groupBy { it.year }
                .toSortedMap()
                .map { (year, rows) ->
                    ChartPoint(
                        label = year.toString(),
                        value = rows.sumOf { it.omzet }
                    )
                }
        } else {
            statsMonths.map { month ->
                ChartPoint(
                    label = month.take(3),
                    value = filteredTransactions
                        .filter {
                            it.month == month &&
                                    it.year.toString() == selectedYear
                        }
                        .sumOf { it.omzet }
                )
            }
        }
    }

    val traderRankings = remember(filteredTransactions, traders) {
        val transactionsByTrader = filteredTransactions.groupBy {
            it.traderId
        }

        traders.map { trader ->
            val rows = transactionsByTrader[trader.id].orEmpty()

            TraderPerformance(
                trader = trader,
                transactionCount = rows.size,
                keping = rows.sumOf { it.keping },
                omzet = rows.sumOf { it.omzet },
                deduction = rows.sumOf { it.deductionAmount },
                netIncome = rows.sumOf { it.netIncome }
            )
        }.sortedWith(
            compareByDescending<TraderPerformance> { it.omzet }
                .thenBy { it.trader.name.lowercase(statsLocale) }
        )
    }

    val peakPoint = chartPoints.maxByOrNull { it.value }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
    ) {
        val isCompact = maxWidth < 600.dp
        val horizontalPadding = when {
            maxWidth >= 1000.dp -> 32.dp
            maxWidth >= 760.dp -> 24.dp
            else -> 18.dp
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = horizontalPadding,
                    vertical = 14.dp
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            if (hubHeaderContent != null) {
                hubHeaderContent()
                Spacer(Modifier.height(4.dp))
            }

            if (showPageHeader) {
                SewuPageHeader(
                    eyebrow = "Analisis",
                    title = "Statistik Pasar",
                    subtitle = "Analisis transaksi dan performa pedagang SEWU DATA"
                )
            }

            // FILTER STATISTIK
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            "Filter Statistik",
                            color = Espresso,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    if (isCompact) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatsDropdown(
                                label = "Tahun",
                                selected = selectedYear,
                                options = yearOptions,
                                onSelected = { selectedYear = it }
                            )

                            StatsDropdown(
                                label = "Pedagang",
                                selected = selectedTraderName,
                                options = traderNameOptions,
                                onSelected = { name ->
                                    selectedTraderId =
                                        if (name == "Semua Pedagang") 0
                                        else traders.firstOrNull {
                                            it.name == name
                                        }?.id ?: 0
                                }
                            )
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(Modifier.weight(1f)) {
                                StatsDropdown(
                                    label = "Tahun",
                                    selected = selectedYear,
                                    options = yearOptions,
                                    onSelected = { selectedYear = it }
                                )
                            }

                            Box(Modifier.weight(1f)) {
                                StatsDropdown(
                                    label = "Pedagang",
                                    selected = selectedTraderName,
                                    options = traderNameOptions,
                                    onSelected = { name ->
                                        selectedTraderId =
                                            if (name == "Semua Pedagang") 0
                                            else traders.firstOrNull {
                                                it.name == name
                                            }?.id ?: 0
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        if (selectedYear == "Semua Tahun" &&
                            selectedTraderId == 0
                        ) {
                            "Menampilkan seluruh data transaksi dari semua tahun dan pedagang."
                        } else {
                            "Data statistik mengikuti filter yang dipilih."
                        },
                        color = MutedBrown,
                        fontSize = 11.sp
                    )
                }
            }

            // RINGKASAN KEUANGAN
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Ringkasan Keuangan",
                    color = Espresso,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                if (isCompact) {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        MetricCard(
                            "Total omzet",
                            statsMoney(totalOmzet),
                            Modifier.fillMaxWidth(),
                            emphasize = true
                        )

                        MetricCard(
                            "Pendapatan bersih",
                            statsMoney(totalNetIncome),
                            Modifier.fillMaxWidth(),
                            emphasize = true
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        MetricCard(
                            "Total omzet",
                            statsMoney(totalOmzet),
                            Modifier.weight(1f),
                            emphasize = true
                        )

                        MetricCard(
                            "Pendapatan bersih",
                            statsMoney(totalNetIncome),
                            Modifier.weight(1f),
                            emphasize = true
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    if (isCompact) {
                        Column(
                            Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompactStatistic(
                                "Transaksi",
                                totalTransactions.toString(),
                                Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(color = CardBorder)

                            CompactStatistic(
                                "Total keping",
                                statsNumber(totalKeping),
                                Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(color = CardBorder)

                            CompactStatistic(
                                "Potongan 20%",
                                statsMoney(totalDeduction),
                                Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactStatistic(
                                "Transaksi",
                                totalTransactions.toString(),
                                Modifier.weight(0.8f)
                            )

                            Box(
                                Modifier
                                    .width(1.dp)
                                    .height(32.dp)
                                    .background(CardBorder)
                            )

                            CompactStatistic(
                                "Total keping",
                                statsNumber(totalKeping),
                                Modifier.weight(1.1f)
                            )

                            Box(
                                Modifier
                                    .width(1.dp)
                                    .height(32.dp)
                                    .background(CardBorder)
                            )

                            CompactStatistic(
                                "Potongan 20%",
                                statsMoney(totalDeduction),
                                Modifier.weight(1.2f)
                            )
                        }
                    }
                }
            }

            // GRAFIK OMZET
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Perkembangan Omzet",
                    color = Espresso,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (selectedYear == "Semua Tahun")
                        "Perbandingan omzet per tahun"
                    else
                        "Omzet bulanan tahun $selectedYear",
                    color = MutedBrown,
                    fontSize = 11.sp
                )

                if (filteredTransactions.isEmpty()) {
                    EmptyStatsCard(
                        "Belum ada data untuk filter yang dipilih."
                    )
                } else {
                    BarChartCard(
                        points = chartPoints,
                        compact = isCompact
                    )

                    if (peakPoint != null && peakPoint.value > 0L) {
                        Text(
                            "Periode tertinggi: ${peakPoint.label} · ${statsMoney(peakPoint.value)}",
                            color = MutedBrown,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // PERINGKAT PEDAGANG
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Peringkat Pedagang",
                        color = Espresso,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${traderRankings.size} pedagang · Berdasarkan omzet",
                        color = MutedBrown,
                        fontSize = 10.sp
                    )
                }

                if (filteredTransactions.isEmpty()) {
                    EmptyStatsCard(
                        "Belum ada transaksi pada filter yang dipilih."
                    )
                } else if (traderRankings.isEmpty()) {
                    EmptyStatsCard(
                        "Belum ada data pedagang untuk ditampilkan."
                    )
                } else {
                    val maxOmzet = traderRankings
                        .maxOfOrNull { it.omzet }
                        ?.coerceAtLeast(1L) ?: 1L

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White)
                    ) {
                        Column(
                            Modifier.padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            traderRankings.forEachIndexed { index, performance ->

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${index + 1}.",
                                            color = Terracotta,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.width(25.dp)
                                        )

                                        Column(
                                            Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                performance.trader.name,
                                                color = Espresso,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                "${statsNumber(performance.keping)} keping · ${performance.transactionCount} transaksi",
                                                color = MutedBrown,
                                                fontSize = 10.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        Text(
                                            statsMoney(performance.omzet),
                                            color = Terracotta,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (isCompact) 10.sp else 12.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFFF0E7DA))
                                    ) {
                                        val progress = (
                                                performance.omzet.toDouble() /
                                                        maxOmzet.toDouble()
                                                ).toFloat().coerceIn(0f, 1f)

                                        Box(
                                            Modifier
                                                .fillMaxWidth(progress)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(Terracotta)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // KOMPOSISI KEUANGAN
            if (filteredTransactions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Komposisi Keuangan",
                        color = Espresso,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (totalOmzet <= 0L) {
                        EmptyStatsCard(
                            "Komposisi keuangan belum dapat dihitung karena total omzet bernilai nol."
                        )
                    } else {
                        val netShare = (
                                totalNetIncome.toDouble() /
                                        totalOmzet.toDouble()
                                ).toFloat()

                        val deductionShare = (
                                totalDeduction.toDouble() /
                                        totalOmzet.toDouble()
                                ).toFloat()

                        // Persentase label dihitung langsung dari nilai sumber.
                        // Pembulatan dilakukan ke bilangan bulat terdekat.
                        val netPercent = (netShare * 100).roundToInt()
                        val deductionPercent = (deductionShare * 100).roundToInt()

                        // Batang dinormalisasi agar kedua segmen mengisi lebar visual,
                        // tanpa mengubah persentase aktual yang ditampilkan.
                        val safeNetShare = netShare.coerceAtLeast(0f)
                        val safeDeductionShare = deductionShare.coerceAtLeast(0f)
                        val compositionTotal = safeNetShare + safeDeductionShare

                        val netBarWeight = if (compositionTotal > 0f) {
                            safeNetShare / compositionTotal
                        } else {
                            0f
                        }

                        val deductionBarWeight = if (compositionTotal > 0f) {
                            safeDeductionShare / compositionTotal
                        } else {
                            0f
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                ) {
                                    if (netShare > 0f) {
                                        Box(
                                            Modifier
                                                .weight(netBarWeight)
                                                .fillMaxHeight()
                                                .background(BambooGreen)
                                        )
                                    }

                                    if (deductionShare > 0f) {
                                        Box(
                                            Modifier
                                                .weight(deductionBarWeight)
                                                .fillMaxHeight()
                                                .background(Gold)
                                        )
                                    }
                                }

                                Text(
                                    "Persentase dihitung dari nilai omzet, pendapatan bersih, " +
                                            "dan potongan yang tersimpan.",
                                    color = MutedBrown,
                                    fontSize = 10.sp
                                )

                                if (isCompact) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        CompositionLegend(
                                            label = "Bersih",
                                            percent = netPercent,
                                            color = BambooGreen
                                        )

                                        CompositionLegend(
                                            label = "Potongan",
                                            percent = deductionPercent,
                                            color = Gold
                                        )
                                    }
                                } else {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        CompositionLegend(
                                            label = "Bersih",
                                            percent = netPercent,
                                            color = BambooGreen
                                        )

                                        CompositionLegend(
                                            label = "Potongan",
                                            percent = deductionPercent,
                                            color = Gold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatsDropdown(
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

@Composable
private fun CompactStatistic(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            label,
            color = MutedBrown,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            value,
            color = Espresso,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                label,
                color = MutedBrown,
                fontSize = 11.sp,
                minLines = 1,
                maxLines = 2
            )

            Text(
                value,
                color = if (emphasize) Terracotta else Espresso,
                fontWeight = FontWeight.Bold,
                fontSize = if (emphasize) 15.sp else 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
private fun BarChartCard(
    points: List<ChartPoint>,
    compact: Boolean
) {
    val maxValue = points
        .maxOfOrNull { it.value }
        ?.coerceAtLeast(1L) ?: 1L

    var selectedIndex by remember(points) {
        mutableIntStateOf(
            points.indexOfLast { it.value > 0L }
                .takeIf { it >= 0 } ?: 0
        )
    }

    val selectedPoint = points.getOrNull(selectedIndex)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        val chartScrollState = rememberScrollState()

        Column(
            Modifier.padding(
                horizontal = 10.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Nilai periode yang sedang dipilih
            if (selectedPoint != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E8)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 12.dp,
                                vertical = 10.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                "Omzet ${selectedPoint.label}",
                                color = MutedBrown,
                                fontSize = 11.sp
                            )

                            Text(
                                statsMoney(selectedPoint.value),
                                color = Terracotta,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            "${selectedIndex + 1}/${points.size}",
                            color = MutedBrown,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Grafik batang
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(chartScrollState)
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    if (compact) 8.dp else 12.dp
                ),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEachIndexed { index, point ->
                    val isSelected = index == selectedIndex

                    val fraction = (
                            point.value.toDouble() /
                                    maxValue.toDouble()
                            ).toFloat().coerceIn(0f, 1f)

                    val barHeight = (fraction * 94f)
                        .coerceAtLeast(
                            if (point.value > 0L) 4f else 0f
                        )

                    Column(
                        modifier = Modifier
                            .width(if (compact) 32.dp else 46.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) {
                                    Color(0xFFFFF3E8)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .clickable {
                                selectedIndex = index
                            }
                            .padding(
                                horizontal = 2.dp,
                                vertical = 2.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (point.value > 0L) {
                                Canvas(
                                    Modifier
                                        .width(
                                            if (compact) 16.dp else 23.dp
                                        )
                                        .height(barHeight.dp)
                                ) {
                                    drawRoundRect(
                                        color = if (isSelected) {
                                            Color(0xFF8F3E20)
                                        } else {
                                            Terracotta
                                        },
                                        size = size,
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                            7.dp.toPx(),
                                            7.dp.toPx()
                                        )
                                    )
                                }
                            } else {
                                Canvas(
                                    Modifier
                                        .width(
                                            if (compact) 16.dp else 23.dp
                                        )
                                        .height(2.dp)
                                ) {
                                    drawLine(
                                        color = if (isSelected) {
                                            Terracotta
                                        } else {
                                            CardBorder
                                        },
                                        start = androidx.compose.ui.geometry.Offset(
                                            0f,
                                            1.dp.toPx()
                                        ),
                                        end = androidx.compose.ui.geometry.Offset(
                                            size.width,
                                            1.dp.toPx()
                                        ),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            point.label,
                            color = if (isSelected) {
                                Terracotta
                            } else {
                                MutedBrown
                            },
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            },
                            maxLines = 1
                        )
                    }
                }
            }

            if (compact && points.size > 8) {
                Text(
                    "Geser grafik ke samping untuk melihat seluruh periode. " +
                            "Ketuk batang untuk melihat nilai omzet.",
                    color = MutedBrown,
                    fontSize = 10.sp
                )
            } else {
                Text(
                    "Ketuk salah satu batang untuk melihat nilai omzet periode tersebut.",
                    color = MutedBrown,
                    fontSize = 10.sp
                )
            }
        }
    }
}


@Composable
private fun CompositionLegend(
    label: String,
    percent: Int,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )

        Text(
            "$label $percent%",
            color = MutedBrown,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun EmptyStatsCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                Icons.Default.BarChart,
                contentDescription = null,
                tint = MutedBrown,
                modifier = Modifier.size(30.dp)
            )

            Text(
                message,
                color = MutedBrown,
                fontSize = 12.sp
            )
        }
    }
}