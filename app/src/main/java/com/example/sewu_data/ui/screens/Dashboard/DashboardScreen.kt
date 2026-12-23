package com.example.sewu_data.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import com.example.sewu_data.SewuDataApp
import com.example.sewu_data.data.local.entity.TransactionEntity
import com.example.sewu_data.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val sewuLocale = Locale.forLanguageTag("id-ID")
private fun money(value: Long): String = "Rp${NumberFormat.getNumberInstance(sewuLocale).format(value)}"
private fun number(value: Long): String = NumberFormat.getNumberInstance(sewuLocale).format(value)

@Composable
fun DashboardScreen(onCreateTransaction: () -> Unit = {}) {
    val context = LocalContext.current
    val container = (context.applicationContext as SewuDataApp).container
    val transactions by container.transactionRepository.allTransactions.collectAsState(initial = emptyList())
    val traders by container.traderRepository.allTraders.collectAsState(initial = emptyList())
    val activeCount by container.traderRepository.activeTraderCount.collectAsState(initial = 0)

    val traderNames = remember(traders) { traders.associate { it.id to it.name } }
    val rankedTraders = remember(transactions, traders) {
        transactions.groupBy { it.traderId }
            .mapNotNull { (id, rows) ->
                traders.firstOrNull { it.id == id }?.let { trader ->
                    Triple(trader, rows.sumOf { it.omzet }, rows.sumOf { it.keping })
                }
            }
            .sortedByDescending { it.second }
    }
    val recentTransactions = remember(transactions) { transactions.take(4) }
    val totalKeping = transactions.sumOf { it.keping }
    val totalOmzet = transactions.sumOf { it.omzet }
    val totalNet = transactions.sumOf { it.netIncome }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Parchment)
    ) {
        val isTablet = maxWidth >= 760.dp
        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.08f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    GreetingHeader()
                    MarketStoryCard()
                    CashStoryCard(totalKeping, totalOmzet, totalNet, transactions.size)
                    CreateTransactionButton(onCreateTransaction)
                }
                Column(modifier = Modifier.weight(0.92f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    ActivitySection(recentTransactions, traderNames)
                    MerchantSpotlight(rankedTraders, traders.size, activeCount)
                    MarketFooterNote()
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                GreetingHeader()
                MarketStoryCard()
                ActivitySection(recentTransactions, traderNames)
                CashStoryCard(totalKeping, totalOmzet, totalNet, transactions.size)
                MerchantSpotlight(rankedTraders, traders.size, activeCount)
                CreateTransactionButton(onCreateTransaction)
                MarketFooterNote()
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun GreetingHeader() {
    val today = remember {
        SimpleDateFormat("EEEE, dd MMMM yyyy", sewuLocale).format(Date())
    }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = "PASAR PRING SEWU  /  BINANGUN",
            color = Terracotta,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.25.sp
        )
        Text(
            text = "Sugeng Rawuh",
            color = Espresso,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 31.sp,
            lineHeight = 36.sp
        )
        Text("Aktivitas pasar hari ini", color = MutedBrown, fontSize = 15.sp)
        Text(today, color = MutedBrown.copy(alpha = 0.82f), fontSize = 12.sp)
    }
}

@Composable
private fun MarketStoryCard() {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = White,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(205.dp)) {
                Image(
                    painter = painterResource(id = com.example.sewu_data.R.drawable.sewu_pasar_pring_sewu),
                    contentDescription = "Foto asli Pasar Pring Sewu bersama komunitas Binangun",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
                    color = Espresso.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "PASAR TRADISIONAL • BINANGUN",
                        color = Parchment,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 15.dp)) {
                Text(
                    "Cerita dari Pasar Pring Sewu",
                    color = Espresso,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Semangat pedagang, menggerakkan ekonomi Binangun. Setiap transaksi adalah bagian dari cerita pasar.",
                    color = MutedBrown,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun ActivitySection(
    recent: List<TransactionEntity>,
    traderNames: Map<Int, String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeading("Yang sedang berlangsung", "Aktivitas")
        Surface(
            color = White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (recent.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoundIcon(Icons.Filled.Storefront, BambooGreen, Color(0xFFEAF0E4))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pasar siap mencatat aktivitas", color = Espresso, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Transaksi pertama akan muncul di bagian ini.", color = MutedBrown, fontSize = 12.sp)
                    }
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)) {
                    recent.forEachIndexed { index, tx ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            RoundIcon(Icons.Filled.CheckCircle, BambooGreen, Color(0xFFEAF0E4))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    traderNames[tx.traderId] ?: "Pedagang",
                                    color = Espresso,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("${tx.week} • ${tx.month} ${tx.year}", color = MutedBrown, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${number(tx.keping)} keping", color = BambooGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(money(tx.omzet), color = MutedBrown, fontSize = 11.sp)
                            }
                        }
                        if (index != recent.lastIndex) HorizontalDivider(color = Parchment, thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CashStoryCard(keping: Long, omzet: Long, net: Long, transactionCount: Int) {
    Surface(
        color = Color(0xFFFFFCF7),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFFE8D7BE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Catatan kas terkumpul", color = Espresso, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Text("Rekap dari seluruh transaksi tersimpan", color = MutedBrown, fontSize = 11.sp)
                }
                Surface(color = Color(0xFFF1E5D2), shape = RoundedCornerShape(12.dp)) {
                    Text("${transactionCount} catatan", color = Espresso, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                }
            }
            CashLine(Icons.Filled.LocalActivity, "Keping bambu tercatat", "${number(keping)} keping", Terracotta)
            HorizontalDivider(color = Color(0xFFEFE4D6))
            CashLine(Icons.Filled.Storefront, "Total omzet pasar", money(omzet), Espresso)
            HorizontalDivider(color = Color(0xFFEFE4D6))
            CashLine(Icons.Filled.Eco, "Pendapatan bersih pedagang", money(net), BambooGreen)
        }
    }
}

@Composable
private fun CashLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RoundIcon(icon, valueColor, if (valueColor == BambooGreen) Color(0xFFEAF0E4) else Color(0xFFF5E9D9))
        Text(label, color = MutedBrown, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MerchantSpotlight(
    ranked: List<Triple<com.example.sewu_data.data.local.entity.TraderEntity, Long, Long>>,
    totalTraders: Int,
    activeCount: Int
) {
    val items = if (ranked.isNotEmpty()) ranked.take(3) else emptyList()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Pedagang pilihan", color = Espresso, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Text("Komunitas yang menghidupkan pasar", color = MutedBrown, fontSize = 11.sp)
            }
            Text("$activeCount aktif / $totalTraders", color = BambooGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (items.isEmpty()) {
            Surface(
                color = White,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    RoundIcon(Icons.Filled.People, Terracotta, Color(0xFFF7E9DD))
                    Column {
                        Text("Kenali para pedagang", color = Espresso, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Data pedagang akan tampil di sini.", color = MutedBrown, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items.forEachIndexed { index, (trader, sales, keping) ->
                Surface(
                    color = White,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = listOf(Color(0xFFF2E1C2), Color(0xFFE9E6D7), Color(0xFFF2E6DF))[index % 3], shape = CircleShape, modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(trader.name.trim().take(1).uppercase(), color = Espresso, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(trader.name, color = Espresso, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (trader.isActive) "Pedagang aktif" else "Tidak aktif", color = MutedBrown, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(money(sales), color = Espresso, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${number(keping)} keping", color = BambooGreen, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTransactionButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = White),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(9.dp))
        Text("Catat Transaksi", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun SectionHeading(title: String, eyebrow: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(eyebrow.uppercase(), color = Terracotta, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(title, color = Espresso, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
    }
}

@Composable
private fun RoundIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    background: Color
) {
    Surface(color = background, shape = CircleShape, modifier = Modifier.size(38.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun MarketFooterNote() {
    Text(
        "SEWU DATA  •  Pasar Pring Sewu, Dusun Binangun, Desa Plintahan, Pandaan",
        color = MutedBrown.copy(alpha = 0.78f),
        fontSize = 10.sp,
        lineHeight = 15.sp
    )
}
