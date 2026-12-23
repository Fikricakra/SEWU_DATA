package com.example.sewu_data.ui.screens.traders

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.ui.theme.*
import com.example.sewu_data.ui.components.SewuPageHeader
import kotlinx.coroutines.launch

private val traderLocale = Locale.forLanguageTag("id-ID")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradersScreen() {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container
    val traders by container.traderRepository.allTraders.collectAsState(initial = emptyList())
    val transactions by container.transactionRepository.allTransactions.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<TraderEntity?>(null) }
    var detailSelected by remember { mutableStateOf<TraderEntity?>(null) }
    var detailMonth by remember { mutableStateOf("Semua") }
    val snackbar = remember { SnackbarHostState() }
    val filtered = traders.filter { it.name.contains(query, ignoreCase = true) }

    Scaffold(
        containerColor = Parchment,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = Terracotta, contentColor = White) {
                Text("+", fontSize = 26.sp)
            }
        }

    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Parchment)
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 18.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header halaman ikut di-scroll
            item {
                SewuPageHeader(
                    eyebrow = "Pedagang",
                    title = "Daftar Pedagang",
                    subtitle = "${traders.count { it.isActive }} pedagang aktif · ${traders.size} terdaftar"
                )
            }

            // Kolom pencarian ikut di-scroll
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text("Cari nama pedagang")
                    },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Pesan jika data kosong
            if (filtered.isEmpty()) {
                item {
                    Text(
                        if (traders.isEmpty()) {
                            "Belum ada data pedagang. Tekan + untuk menambahkan."
                        } else {
                            "Pedagang tidak ditemukan."
                        },
                        color = MutedBrown,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                // Daftar pedagang menggunakan LazyColumn yang sama
                items(filtered, key = { it.id }) { trader ->

                    val records = transactions.filter {
                        it.traderId == trader.id
                    }

                    val totalKeping = records.sumOf { it.keping }
                    val totalOmzet = records.sumOf { it.omzet }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = White
                        )
                    ) {
                        Column(
                            Modifier.padding(16.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    Modifier.weight(1f)
                                ) {
                                    Text(
                                        trader.name,
                                        color = Espresso,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )

                                    Text(
                                        if (trader.phone.isBlank()) {
                                            "Nomor telepon belum diisi"
                                        } else {
                                            trader.phone
                                        },
                                        color = MutedBrown,
                                        fontSize = 12.sp
                                    )
                                }

                                AssistChip(
                                    onClick = {
                                        val nextStatus = !trader.isActive

                                        scope.launch {
                                            try {
                                                container.traderRepository.updateTrader(
                                                    trader.copy(
                                                        isActive = nextStatus
                                                    )
                                                )

                                                snackbar.showSnackbar(
                                                    if (nextStatus) {
                                                        "Pedagang diaktifkan kembali."
                                                    } else {
                                                        "Pedagang dinonaktifkan. Riwayat transaksi tetap tersimpan."
                                                    }
                                                )
                                            } catch (e: Exception) {
                                                snackbar.showSnackbar(
                                                    e.message
                                                        ?: "Status pedagang gagal diperbarui."
                                                )
                                            }
                                        }
                                    },
                                    label = {
                                        Text(
                                            if (trader.isActive) {
                                                "Aktif"
                                            } else {
                                                "Nonaktif"
                                            }
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        labelColor = if (trader.isActive) {
                                            BambooGreen
                                        } else {
                                            ErrorRed
                                        }
                                    )
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "Total keping",
                                        color = MutedBrown,
                                        fontSize = 11.sp
                                    )

                                    Text(
                                        totalKeping.toString(),
                                        color = Espresso,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Column {
                                    Text(
                                        "Total omzet",
                                        color = MutedBrown,
                                        fontSize = 11.sp
                                    )

                                    Text(
                                        "Rp${"%,d".format(traderLocale, totalOmzet)}",
                                        color = Espresso,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        detailSelected = trader
                                        detailMonth = "Semua"
                                    }
                                ) {
                                    Text("Detail")
                                }

                                TextButton(
                                    onClick = {
                                        selected = trader
                                    }
                                ) {
                                    Text("Edit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
            title = { Text("Tambah Pedagang") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nama pedagang") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Nomor telepon") }, singleLine = true)
                    OutlinedTextField(address, { address = it }, label = { Text("Alamat") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isBlank()) {
                        scope.launch { snackbar.showSnackbar("Nama pedagang wajib diisi.") }
                    } else {
                        scope.launch {
                            try {
                                container.traderRepository.insertTrader(TraderEntity(name = name.trim(), phone = phone.trim(), address = address.trim()))
                                name = ""; phone = ""; address = ""; showAdd = false
                                snackbar.showSnackbar("Pedagang berhasil ditambahkan.")
                            } catch (e: Exception) { snackbar.showSnackbar("Gagal menambahkan: ${e.message}") }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }

    detailSelected?.let { trader ->
        val records = transactions.filter { it.traderId == trader.id }
            .filter { detailMonth == "Semua" || it.month == detailMonth }
            .sortedByDescending { it.createdAt }
        val totalKeping = records.sumOf { it.keping }
        val totalOmzet = records.sumOf { it.omzet }
        val totalPotongan = records.sumOf { it.deductionAmount }
        val totalBersih = records.sumOf { it.netIncome }
        val periodOptions = listOf("Semua", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")

        AlertDialog(
            onDismissRequest = { detailSelected = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
            title = { Text("Detail Pedagang") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(trader.name, color = Espresso, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Telepon: ${trader.phone.ifBlank { "Belum diisi" }}", color = MutedBrown, fontSize = 13.sp)
                    Text("Alamat: ${trader.address.ifBlank { "Belum diisi" }}", color = MutedBrown, fontSize = 13.sp)
                    Text("Status: ${if (trader.isActive) "Aktif" else "Nonaktif"}", color = if (trader.isActive) BambooGreen else ErrorRed, fontWeight = FontWeight.SemiBold)
                    HorizontalDivider()
                    Text("Ringkasan Transaksi", fontWeight = FontWeight.Bold, color = Espresso)
                    Text("Filter bulan", color = MutedBrown, fontSize = 12.sp)
                    var expandedPeriod by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expandedPeriod, onExpandedChange = { expandedPeriod = !expandedPeriod }) {
                        OutlinedTextField(
                            value = detailMonth,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPeriod) },
                            singleLine = true
                        )
                        ExposedDropdownMenu(expanded = expandedPeriod, onDismissRequest = { expandedPeriod = false }) {
                            periodOptions.forEach { option ->
                                DropdownMenuItem(text = { Text(option) }, onClick = { detailMonth = option; expandedPeriod = false })
                            }
                        }
                    }
                    Text("Total transaksi: ${records.size}")
                    Text("Total keping: $totalKeping")
                    Text("Total omzet: Rp${"%,d".format(traderLocale, totalOmzet)}")
                    Text("Potongan pengelola: Rp${"%,d".format(traderLocale, totalPotongan)}")
                    Text("Pendapatan bersih: Rp${"%,d".format(traderLocale, totalBersih)}", fontWeight = FontWeight.Bold, color = Terracotta)
                    HorizontalDivider()
                    Text("Riwayat Transaksi", fontWeight = FontWeight.Bold, color = Espresso)
                    if (records.isEmpty()) {
                        Text("Belum ada transaksi pada periode ini.", color = MutedBrown, fontSize = 13.sp)
                    } else {
                        records.forEach { record ->
                            Card(colors = CardDefaults.cardColors(containerColor = Parchment), shape = RoundedCornerShape(10.dp)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${record.month} ${record.year} · ${record.week}", fontWeight = FontWeight.SemiBold, color = Espresso)
                                    Text("${record.keping} keping · Omzet Rp${"%,d".format(traderLocale, record.omzet)}", fontSize = 12.sp)
                                    Text("Potongan Rp${"%,d".format(traderLocale, record.deductionAmount)} · Bersih Rp${"%,d".format(traderLocale, record.netIncome)}", fontSize = 11.sp, color = MutedBrown)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detailSelected = null }) { Text("Tutup") } }
        )
    }

    selected?.let { trader ->
        var editName by remember(trader.id) { mutableStateOf(trader.name) }
        var editPhone by remember(trader.id) { mutableStateOf(trader.phone) }
        var editAddress by remember(trader.id) { mutableStateOf(trader.address) }
        AlertDialog(
            onDismissRequest = { selected = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
            title = { Text("Ubah Data Pedagang") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(editName, { editName = it }, label = { Text("Nama") }, singleLine = true)
                    OutlinedTextField(editPhone, { editPhone = it }, label = { Text("Telepon") }, singleLine = true)
                    OutlinedTextField(editAddress, { editAddress = it }, label = { Text("Alamat") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            container.traderRepository.updateTrader(
                                trader.copy(
                                    name = editName.trim(),
                                    phone = editPhone.trim(),
                                    address = editAddress.trim()
                                )
                            )
                            selected = null
                            snackbar.showSnackbar("Data pedagang diperbarui.")
                        } catch (e: Exception) {
                            snackbar.showSnackbar(e.message ?: "Data pedagang gagal diperbarui.")
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Batal") } }
        )
    }
}
