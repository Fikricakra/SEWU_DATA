
package com.example.sewu_data.ui.screens.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.local.entity.MerchantAttendanceEntity
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.ui.components.SewuPageHeader
import com.example.sewu_data.ui.components.SewuDropdownField
import com.example.sewu_data.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

private val attendanceLocale = Locale.forLanguageTag("id-ID")

private fun attendanceNumber(value: Number): String =
    NumberFormat.getNumberInstance(attendanceLocale).format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(showPageHeader: Boolean = true) {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container

    val attendance by container.merchantAttendanceDao
        .getAllAttendance()
        .collectAsState(initial = emptyList())

    val traders by container.traderRepository.allTraders
        .collectAsState(initial = emptyList())

    var selectedYear by remember { mutableStateOf("Semua Tahun") }
    var selectedMonth by remember { mutableStateOf("Semua Bulan") }
    var selectedTraderId by remember { mutableIntStateOf(0) }

    val months = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val years = remember(attendance) {
        attendance.map { it.year }.distinct().sortedDescending()
    }

    val yearOptions = remember(years) {
        listOf("Semua Tahun") + years.map { it.toString() }
    }

    val monthOptions = listOf("Semua Bulan") + months

    val traderOptions = remember(traders) {
        listOf("Semua Pedagang") + traders.map { it.name }
    }

    val selectedTraderName = traders
        .firstOrNull { it.id == selectedTraderId }?.name ?: "Semua Pedagang"

    val filteredAttendance = remember(
        attendance, selectedYear, selectedMonth, selectedTraderId
    ) {
        attendance.filter { item ->
            (selectedYear == "Semua Tahun" ||
                    item.year.toString() == selectedYear) &&
                    (selectedMonth == "Semua Bulan" ||
                            item.month == selectedMonth) &&
                    (selectedTraderId == 0 ||
                            item.traderId == selectedTraderId)
        }
    }

    val totalOn = filteredAttendance.count { it.status == "ON" }
    val totalUnknown = filteredAttendance.count { it.status == "UNKNOWN" }
    val totalIncomplete = filteredAttendance.count { it.status == "INCOMPLETE" }
    val totalOff = filteredAttendance.count { it.status == "OFF" }
    val totalZero = filteredAttendance.count { it.status == "ZERO_RECORDED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showPageHeader) {
            SewuPageHeader(
                eyebrow = "Operasional",
                title = "Kehadiran Pedagang",
                subtitle = "Rekap keikutsertaan pedagang setiap sesi pasar"
            )
        }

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
                        tint = Terracotta
                    )
                    Text(
                        "Filter Kehadiran",
                        color = Espresso,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                SewuDropdownField(
                    label = "Tahun",
                    selected = selectedYear,
                    options = yearOptions,
                    onSelected = { selectedYear = it },
                    modifier = Modifier.fillMaxWidth()
                )

                SewuDropdownField(
                    label = "Bulan",
                    selected = selectedMonth,
                    options = monthOptions,
                    onSelected = { selectedMonth = it },
                    modifier = Modifier.fillMaxWidth()
                )

                SewuDropdownField(
                    label = "Pedagang",
                    selected = selectedTraderName,
                    options = traderOptions,
                    onSelected = { name ->
                        selectedTraderId = if (name == "Semua Pedagang") {
                            0
                        } else {
                            traders.firstOrNull { it.name == name }?.id ?: 0
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text(
            "Ringkasan Kehadiran",
            color = Espresso,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        AttendanceMetric(
            "Total catatan",
            attendanceNumber(filteredAttendance.size)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            AttendanceMetric(
                "ON",
                attendanceNumber(totalOn),
                Modifier.weight(1f),
                BambooGreen
            )
            AttendanceMetric(
                "UNKNOWN",
                attendanceNumber(totalUnknown),
                Modifier.weight(1f),
                Gold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            AttendanceMetric(
                "INCOMPLETE",
                attendanceNumber(totalIncomplete),
                Modifier.weight(1f),
                Terracotta
            )
            AttendanceMetric(
                "OFF",
                attendanceNumber(totalOff),
                Modifier.weight(1f),
                MutedBrown
            )
        }

        if (totalZero > 0) {
            AttendanceMetric(
                "ZERO RECORDED",
                attendanceNumber(totalZero),
                Modifier.fillMaxWidth(),
                MutedBrown
            )
        }

        Text(
            "Riwayat Kehadiran",
            color = Espresso,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        if (filteredAttendance.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Tidak ada data kehadiran untuk filter ini.",
                    modifier = Modifier.padding(18.dp),
                    color = MutedBrown
                )
            }
        } else {
            filteredAttendance.forEach { item ->
                AttendanceRow(
                    item = item,
                    trader = traders.firstOrNull { it.id == item.traderId }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AttendanceMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: androidx.compose.ui.graphics.Color = Terracotta
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(label, color = MutedBrown, fontSize = 11.sp)
            Text(
                value,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
private fun AttendanceRow(
    item: MerchantAttendanceEntity,
    trader: TraderEntity?
) {
    val statusColor = when (item.status) {
        "ON" -> BambooGreen
        "UNKNOWN" -> Gold
        "INCOMPLETE" -> Terracotta
        else -> MutedBrown
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    trader?.name ?: "Pedagang tidak ditemukan",
                    color = Espresso,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = statusColor.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        item.status,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                "${item.month} ${item.year} · ${item.week}",
                color = MutedBrown,
                fontSize = 12.sp
            )

            if (item.sourceKeping.isNotBlank()) {
                Text(
                    "Keping sumber: ${item.sourceKeping}",
                    color = Espresso,
                    fontSize = 11.sp
                )
            }

            item.sourceOmzet?.let {
                Text(
                    "Omzet sumber: Rp${attendanceNumber(it)}",
                    color = Espresso,
                    fontSize = 11.sp
                )
            }

            if (item.note.isNotBlank()) {
                Text(
                    item.note,
                    color = MutedBrown,
                    fontSize = 11.sp
                )
            }
        }
    }
}
