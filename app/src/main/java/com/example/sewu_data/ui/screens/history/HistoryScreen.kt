package com.example.sewu_data.ui.screens.history

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.local.entity.TransactionEntity
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.ui.theme.*
import com.example.sewu_data.ui.components.SewuPageHeader
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")
private val monthNames = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
private val weekNames = (1..5).map { "Minggu $it" }
private const val MAX_EDIT_KEPING = 999_999_999L
private fun historyRupiah(value: Long): String = "Rp${NumberFormat.getNumberInstance(idLocale).format(value)}"
private fun historyNumber(value: Long): String = NumberFormat.getNumberInstance(idLocale).format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    showPageHeader: Boolean = true,
    hubHeaderContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container
    val transactions by container.transactionRepository.allTransactions.collectAsState(initial = emptyList())
    val traders by container.traderRepository.allTraders.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var searchText by remember { mutableStateOf("") }
    var selectedTraderId by remember { mutableIntStateOf(0) }
    var selectedPeriod by remember { mutableStateOf("Semua Periode") }
    var selectedWeek by remember { mutableStateOf("Semua Minggu") }
    var sortOption by remember { mutableStateOf("Terbaru") }
    var detailTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var editTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var deleteTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    val traderNames = remember(traders) { traders.associate { it.id to it.name } }
    val periodOptions = remember(transactions) {
        listOf("Semua Periode") + transactions.map { "${it.month} ${it.year}" }.distinct()
            .sortedWith(compareByDescending<String> { it.substringAfterLast(' ').toIntOrNull() ?: 0 }
                .thenByDescending { monthNames.indexOf(it.substringBeforeLast(' ')) })
    }

    val filteredTransactions = remember(transactions, searchText, selectedTraderId, selectedPeriod, selectedWeek, sortOption, traderNames) {
        val filtered = transactions.filter { tx ->
            val traderName = traderNames[tx.traderId].orEmpty()
            val query = searchText.trim()
            val searchMatch = query.isBlank() || traderName.contains(query, true) ||
                tx.month.contains(query, true) || tx.week.contains(query, true) || tx.year.toString().contains(query)
            val traderMatch = selectedTraderId == 0 || tx.traderId == selectedTraderId
            val periodMatch = selectedPeriod == "Semua Periode" || selectedPeriod == "${tx.month} ${tx.year}"
            val weekMatch = selectedWeek == "Semua Minggu" || selectedWeek == tx.week
            searchMatch && traderMatch && periodMatch && weekMatch
        }
        when (sortOption) {
            "Terlama" -> filtered.sortedBy { it.createdAt }
            "Omzet tertinggi" -> filtered.sortedByDescending { it.omzet }
            "Omzet terendah" -> filtered.sortedBy { it.omzet }
            else -> filtered.sortedByDescending { it.createdAt }
        }
    }

    val totalKeping = filteredTransactions.sumOf { it.keping }
    val totalOmzet = filteredTransactions.sumOf { it.omzet }
    val totalDeduction = filteredTransactions.sumOf { it.deductionAmount }
    val totalNet = filteredTransactions.sumOf { it.netIncome }

    Scaffold(
        containerColor = Parchment,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Parchment)
                .padding(padding),
            contentPadding = PaddingValues(
                start = 18.dp,
                top = 14.dp,
                end = 18.dp,
                bottom = 26.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hubHeaderContent != null) {
                item(key = "transaction-hub-header") {
                    Column {
                        hubHeaderContent()
                        Spacer(Modifier.height(18.dp))
                    }
                }
            }

            if (showPageHeader) {
                item(key = "history-header") {
                    Column {
                        SewuPageHeader(
                            eyebrow = "Transaksi",
                            title = "Riwayat Transaksi",
                            subtitle = "Kelola dan telusuri seluruh pencatatan penjualan"
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            item(key = "history-search") {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari nama pedagang atau periode...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            item(key = "history-filter-trader-period") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        HistoryDropdown(
                            "Pedagang",
                            if (selectedTraderId == 0) "Semua Pedagang" else traderNames[selectedTraderId] ?: "Pedagang",
                            listOf("Semua Pedagang") + traders.map { it.name }
                        ) { label ->
                            selectedTraderId = if (label == "Semua Pedagang") 0
                            else traders.firstOrNull { it.name == label }?.id ?: 0
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        HistoryDropdown("Bulan / Tahun", selectedPeriod, periodOptions) {
                            selectedPeriod = it
                        }
                    }
                }
            }

            item(key = "history-filter-week-sort") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        HistoryDropdown(
                            "Minggu",
                            selectedWeek,
                            listOf("Semua Minggu") + weekNames
                        ) { selectedWeek = it }
                    }
                    Box(Modifier.weight(1f)) {
                        HistoryDropdown(
                            "Urutkan",
                            sortOption,
                            listOf("Terbaru", "Terlama", "Omzet tertinggi", "Omzet terendah")
                        ) { sortOption = it }
                    }
                }
            }

            item(key = "history-summary") {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = White)
                ) {
                    Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SummaryItem("Jumlah transaksi", filteredTransactions.size.toString())
                            SummaryItem("Total keping", historyNumber(totalKeping), Alignment.End)
                        }
                        HorizontalDivider(color = CardBorder)
                        SummaryRow("Total omzet", historyRupiah(totalOmzet), true)
                        SummaryRow("Potongan pengelola (20%)", historyRupiah(totalDeduction))
                        SummaryRow("Pendapatan bersih", historyRupiah(totalNet), true)
                    }
                }
            }

            item(key = "history-list-heading") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daftar Transaksi", color = Espresso, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${filteredTransactions.size} data", color = MutedBrown, fontSize = 12.sp)
                }
            }

            if (filteredTransactions.isEmpty()) {
                item(key = "history-empty") {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = White)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = null,
                                tint = MutedBrown,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Transaksi tidak ditemukan", color = Espresso, fontWeight = FontWeight.SemiBold)
                            Text("Coba ubah kata kunci atau filter periode.", color = MutedBrown, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { transaction ->
                    TransactionHistoryCard(
                        transaction = transaction,
                        traderName = traderNames[transaction.traderId] ?: "Pedagang tidak ditemukan",
                        onDetail = { detailTransaction = transaction },
                        onEdit = { editTransaction = transaction },
                        onDelete = { deleteTransaction = transaction }
                    )
                }
            }
        }
    }

    detailTransaction?.let { tx ->
        val savedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", idLocale).format(Date(tx.createdAt))
        AlertDialog(
            onDismissRequest = { detailTransaction = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
            title = { Text("Detail Transaksi") },
            text = {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(traderNames[tx.traderId] ?: "Pedagang tidak ditemukan", fontWeight = FontWeight.Bold, color = Espresso)
                    Text("${tx.month} ${tx.year} · ${tx.week}", color = MutedBrown)
                    HorizontalDivider()
                    SummaryRow("Jumlah keping", "${historyNumber(tx.keping)} keping")
                    SummaryRow("Harga per keping", historyRupiah(tx.pricePerKeping))
                    SummaryRow("Omzet", historyRupiah(tx.omzet))
                    SummaryRow("Potongan pengelola (${tx.deductionRate}%)", historyRupiah(tx.deductionAmount))
                    SummaryRow("Pendapatan bersih", historyRupiah(tx.netIncome), true)
                    HorizontalDivider()
                    Text("Waktu pencatatan: $savedAt", color = MutedBrown, fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { detailTransaction = null }) { Text("Tutup") } },
            dismissButton = { TextButton(onClick = { detailTransaction = null; editTransaction = tx }) { Text("Edit") } }
        )
    }

    editTransaction?.let { original ->
        EditTransactionDialog(
            transaction = original,
            traders = traders,
            onDismiss = { editTransaction = null },
            onSave = { updated ->
                scope.launch {
                    try {
                        container.transactionRepository.updateTransaction(updated)
                        editTransaction = null
                        snackbar.showSnackbar("Transaksi berhasil diperbarui.")
                    } catch (e: Exception) {
                        snackbar.showSnackbar(e.message?.substringAfterLast(": ") ?: "Gagal memperbarui transaksi.")
                    }
                }
            }
        )
    }

    deleteTransaction?.let { tx ->
        AlertDialog(
            onDismissRequest = { deleteTransaction = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
            title = { Text("Hapus Transaksi?") },
            text = { Text("Transaksi ${traderNames[tx.traderId] ?: "pedagang"} · ${tx.month} ${tx.year} · ${tx.week} akan dihapus permanen dari perangkat.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            container.transactionRepository.deleteTransaction(tx)
                            deleteTransaction = null
                            snackbar.showSnackbar("Transaksi berhasil dihapus.")
                        } catch (e: Exception) { snackbar.showSnackbar("Gagal menghapus transaksi: ${e.message}") }
                    }
                }) { Text("Hapus", color = ErrorRed) }
            },
            dismissButton = { TextButton(onClick = { deleteTransaction = null }) { Text("Batal") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryDropdown(label: String, selected: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected, onValueChange = {}, readOnly = true, singleLine = true,
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
            label = { Text(label, fontSize = 10.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(11.dp), textStyle = MaterialTheme.typography.bodySmall
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelected(option); expanded = false })
            }
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String, alignment: Alignment.Horizontal = Alignment.Start) {
    Column(horizontalAlignment = alignment) {
        Text(label, color = MutedBrown, fontSize = 10.sp)
        Text(value, color = Espresso, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = if (emphasize) Espresso else MutedBrown, fontSize = 11.sp, fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal)
        Text(value, color = if (emphasize) Terracotta else Espresso, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TransactionHistoryCard(
    transaction: TransactionEntity,
    traderName: String,
    onDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val savedAt = remember(transaction.createdAt) { SimpleDateFormat("dd MMM yyyy, HH:mm", idLocale).format(Date(transaction.createdAt)) }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = White), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.padding(13.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(traderName, color = Espresso, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${transaction.month} ${transaction.year} · ${transaction.week}", color = MutedBrown, fontSize = 11.sp)
                }
                Text("${historyNumber(transaction.keping)} keping", color = Terracotta, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(Modifier.height(6.dp))
            SummaryRow("Omzet", historyRupiah(transaction.omzet))
            SummaryRow("Potongan pengelola (${transaction.deductionRate}%)", historyRupiah(transaction.deductionAmount))
            SummaryRow("Pendapatan bersih", historyRupiah(transaction.netIncome), true)
            Spacer(Modifier.height(4.dp))
            Text("Dicatat: $savedAt", color = MutedBrown, fontSize = 9.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDetail, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Detail") }
                TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Edit") }
                TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Hapus", color = ErrorRed) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditTransactionDialog(
    transaction: TransactionEntity,
    traders: List<TraderEntity>,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    var traderId by remember(transaction.id) { mutableIntStateOf(transaction.traderId) }
    var month by remember(transaction.id) { mutableStateOf(transaction.month) }
    var yearText by remember(transaction.id) { mutableStateOf(transaction.year.toString()) }
    var week by remember(transaction.id) { mutableStateOf(transaction.week) }
    var kepingText by remember(transaction.id) { mutableStateOf(transaction.keping.toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    val keping = kepingText.toLongOrNull()?.coerceAtLeast(0) ?: 0L
    val omzet = keping * transaction.pricePerKeping
    val deduction = omzet * transaction.deductionRate / 100
    val net = omzet - deduction
    val selectedTraderName = traders.firstOrNull { it.id == traderId }?.name ?: "Pilih pedagang"

    AlertDialog(
        onDismissRequest = onDismiss,
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
        title = { Text("Edit Transaksi") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HistoryDropdown("Pedagang", selectedTraderName, listOf("Pilih pedagang") + traders.map { it.name }) { name ->
                    traderId = traders.firstOrNull { it.name == name }?.id ?: 0
                }
                HistoryDropdown("Bulan", month, monthNames) { month = it }
                OutlinedTextField(yearText, { yearText = it.filter(Char::isDigit).take(4) }, label = { Text("Tahun") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                HistoryDropdown("Minggu", week, weekNames) { week = it }
                OutlinedTextField(
                    value = kepingText,
                    onValueChange = { kepingText = it.filter(Char::isDigit).take(9) },
                    label = { Text("Jumlah keping") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                HorizontalDivider()
                SummaryRow("Omzet", historyRupiah(omzet))
                SummaryRow("Potongan pengelola (${transaction.deductionRate}%)", historyRupiah(deduction))
                SummaryRow("Pendapatan bersih", historyRupiah(net), true)
                if (error != null) Text(error!!, color = ErrorRed, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val year = yearText.toIntOrNull()
                when {
                    traderId <= 0 -> error = "Pilih pedagang terlebih dahulu."
                    year == null || year !in 2000..2100 -> error = "Tahun harus antara 2000 sampai 2100."
                    keping <= 0 -> error = "Jumlah keping harus lebih dari nol."
                    keping > MAX_EDIT_KEPING -> error = "Jumlah keping maksimal ${historyNumber(MAX_EDIT_KEPING)}."
                    else -> onSave(transaction.copy(traderId = traderId, month = month, year = year, week = week, keping = keping, omzet = omzet, deductionAmount = deduction, netIncome = net))
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
