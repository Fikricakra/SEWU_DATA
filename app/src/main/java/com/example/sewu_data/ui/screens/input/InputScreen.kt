package com.example.sewu_data.ui.screens.input

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.local.entity.TransactionEntity
import com.example.sewu_data.ui.theme.*
import com.example.sewu_data.ui.components.SewuPageHeader
import com.example.sewu_data.ui.components.SewuDropdownField
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

private val months = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)
private val weeks = (1..5).map { "Minggu $it" }
private val inputLocale = Locale.forLanguageTag("id-ID")
private const val PRICE_PER_KEPING = 2_000L
private const val DEDUCTION_RATE = 20
private const val MAX_KEPING = 999_999_999L

private fun rupiah(value: Long): String =
    "Rp${NumberFormat.getNumberInstance(inputLocale).format(value)}"

private fun number(value: Long): String =
    NumberFormat.getNumberInstance(inputLocale).format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    showPageHeader: Boolean = true,
    hubHeaderContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container
    val traders by container.traderRepository.activeTraders.collectAsState(initial = emptyList())
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val today = remember { Calendar.getInstance() }
    val currentYear = today.get(Calendar.YEAR)
    val currentMonthIndex = today.get(Calendar.MONTH)
    val currentDay = today.get(Calendar.DAY_OF_MONTH)
    val availableYears = remember(currentYear) { (2000..currentYear).toList().reversed().map { it.toString() } }

    // Simpan ID, bukan objek TraderEntity, agar state form aman dipulihkan.
    var selectedTraderId by rememberSaveable { mutableIntStateOf(0) }
    val selectedTrader = traders.firstOrNull { it.id == selectedTraderId }
    var selectedMonth by rememberSaveable { mutableStateOf(months[currentMonthIndex]) }
    var selectedYear by rememberSaveable { mutableIntStateOf(currentYear) }
    var selectedWeek by rememberSaveable {
        mutableStateOf(weeks[((currentDay - 1) / 7).coerceIn(0, 4)])
    }
    var kepingText by rememberSaveable { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    val keping = kepingText.toLongOrNull() ?: 0L
    val omzet = keping * PRICE_PER_KEPING
    val potongan = omzet * DEDUCTION_RATE / 100L
    val bersih = omzet - potongan

    Scaffold(
        containerColor = Parchment,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(Parchment)
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            if (hubHeaderContent != null) {
                hubHeaderContent()
                Spacer(Modifier.height(18.dp))
            }

            if (showPageHeader) {
                SewuPageHeader(
                    eyebrow = "Transaksi",
                    title = "Input Transaksi",
                    subtitle = "Catat keping penjualan pedagang per minggu."
                )
                Spacer(Modifier.height(18.dp))
            }

            SectionCard("Informasi Transaksi") {
                if (traders.isEmpty()) {
                    Text(
                        "Belum ada pedagang aktif. Tambahkan atau aktifkan pedagang terlebih dahulu pada menu Pedagang.",
                        color = MutedBrown,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                }
                SewuDropdownField(
                    label = "Nama Pedagang",
                    selected = selectedTrader?.name
                        ?: if (traders.isEmpty()) "Belum ada pedagang aktif" else "Pilih pedagang",
                    options = traders.map { it.name },
                    onSelected = { name -> selectedTraderId = traders.firstOrNull { it.name == name }?.id ?: 0 },
                    enabled = traders.isNotEmpty()
                )
                Spacer(Modifier.height(10.dp))
                SewuDropdownField(
                    label = "Bulan Transaksi",
                    selected = selectedMonth,
                    options = months,
                    onSelected = { selectedMonth = it }
                )
                Spacer(Modifier.height(10.dp))
                SewuDropdownField(
                    label = "Tahun Transaksi",
                    selected = selectedYear.toString(),
                    options = availableYears,
                    onSelected = { selectedYear = it.toIntOrNull() ?: currentYear }
                )
                Spacer(Modifier.height(10.dp))
                SewuDropdownField(
                    label = "Periode Minggu",
                    selected = selectedWeek,
                    options = weeks,
                    onSelected = { selectedWeek = it }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Satu pedagang hanya memiliki satu catatan untuk setiap kombinasi bulan, tahun, dan minggu. Jika sudah tercatat, gunakan menu Riwayat untuk mengeditnya.",
                    color = MutedBrown,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionCard("Jumlah Transaksi") {
                Text("Jumlah Keping", color = Espresso, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(
                    value = kepingText,
                    onValueChange = { value ->
                        if (value.length <= 9 && value.all(Char::isDigit)) kepingText = value
                    },
                    placeholder = { Text("Masukkan jumlah keping", color = TextDisabled, fontSize = 14.sp) },
                    suffix = { Text("Keping", color = MutedBrown, fontSize = 13.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = kepingText.isNotBlank() && keping <= 0L,
                    supportingText = {
                        if (kepingText.isNotBlank() && keping <= 0L) {
                            Text("Jumlah keping harus lebih dari nol.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Terracotta,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = Parchment,
                        unfocusedContainerColor = Parchment,
                        cursorColor = Terracotta
                    )
                )
                Spacer(Modifier.height(7.dp))
                Text("Harga per keping: ${rupiah(PRICE_PER_KEPING)}", color = MutedBrown, fontSize = 11.sp)
                Text("Maksimal input: ${number(MAX_KEPING)} keping per catatan.", color = MutedBrown, fontSize = 11.sp)
            }

            Spacer(Modifier.height(18.dp))
            SectionCard("Rincian Keuangan") {
                FinanceRow("Jumlah Keping", number(keping))
                FinanceRow("Omzet", rupiah(omzet))
                FinanceRow("Potongan pengelola ($DEDUCTION_RATE%)", rupiah(potongan))
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = CardBorder)
                Text("Pendapatan Bersih", color = MutedBrown, fontSize = 13.sp)
                Text(rupiah(bersih), color = Terracotta, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val trader = selectedTrader
                    when {
                        trader == null -> {
                            scope.launch { snackbar.showSnackbar("Pilih pedagang terlebih dahulu.") }
                        }
                        keping <= 0L -> {
                            scope.launch { snackbar.showSnackbar("Masukkan jumlah keping lebih dari nol.") }
                        }
                        keping > MAX_KEPING -> {
                            scope.launch { snackbar.showSnackbar("Jumlah keping melebihi batas input.") }
                        }
                        else -> {
                            saving = true
                            scope.launch {
                                try {
                                    container.transactionRepository.insertTransaction(
                                        TransactionEntity(
                                            traderId = trader.id,
                                            month = selectedMonth,
                                            year = selectedYear,
                                            week = selectedWeek,
                                            keping = keping,
                                            pricePerKeping = PRICE_PER_KEPING,
                                            omzet = omzet,
                                            deductionRate = DEDUCTION_RATE,
                                            deductionAmount = potongan,
                                            netIncome = bersih
                                        )
                                    )
                                    kepingText = ""
                                    selectedTraderId = 0
                                    snackbar.showSnackbar("Transaksi berhasil disimpan.")
                                } catch (e: Exception) {
                                    val message = e.message.orEmpty()
                                    val friendlyMessage = when {
                                        message.contains("sudah ada", ignoreCase = true) ||
                                            message.contains("already exists", ignoreCase = true) ||
                                            message.contains("UNIQUE constraint", ignoreCase = true) ->
                                            "Transaksi pedagang ini untuk periode tersebut sudah tercatat. Buka Riwayat untuk mengeditnya."
                                        message.isNotBlank() -> "Gagal menyimpan transaksi: $message"
                                        else -> "Gagal menyimpan transaksi. Periksa kembali data dan coba lagi."
                                    }
                                    snackbar.showSnackbar(friendlyMessage)
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Terracotta,
                    disabledContainerColor = CardBorder
                )
            ) {
                if (saving) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = White, strokeWidth = 2.dp)
                } else {
                    Text("Catat Transaksi", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Espresso)
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun FinanceRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MutedBrown, fontSize = 13.sp)
        Text(value, color = Espresso, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
