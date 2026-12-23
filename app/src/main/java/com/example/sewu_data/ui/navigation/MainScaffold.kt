package com.example.sewu_data.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.sewu_data.ui.components.SewuPageHeader
import com.example.sewu_data.ui.screens.dashboard.DashboardScreen
import com.example.sewu_data.ui.screens.history.HistoryScreen
import com.example.sewu_data.ui.screens.input.InputScreen
import com.example.sewu_data.ui.screens.reports.ReportsScreen
import com.example.sewu_data.ui.screens.statistics.StatisticsScreen
import com.example.sewu_data.ui.screens.attendance.AttendanceScreen
import com.example.sewu_data.ui.screens.traders.TradersScreen
import com.example.sewu_data.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class MainTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun MainScaffold(
    onLogout: () -> Unit = {},
    currentUser: String = "Manajer",
    currentRole: String = "Manajer"
) {
    val navController = rememberNavController()
    var profileExpanded by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }
    var selectedTransactionTab by rememberSaveable { mutableIntStateOf(0) }
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    val items = listOf(
        MainTab("home", "Beranda", Icons.Default.Home),
        MainTab("transactions", "Transaksi", Icons.AutoMirrored.Filled.ReceiptLong),
        MainTab("traders", "Pedagang", Icons.Default.People),
        MainTab("analysis", "Analisis", Icons.Default.Analytics),
        MainTab("attendance", "Kehadiran", Icons.Default.Groups)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Parchment)) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = Parchment,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SewuTopBar(
                    currentUser = currentUser,
                    currentRole = currentRole,
                    showDate = maxWidth >= 520.dp,
                    onProfileClick = { profileExpanded = true },
                    profileExpanded = profileExpanded,
                    onDismissProfile = { profileExpanded = false },
                    onSwitchUser = {
                        profileExpanded = false
                        onLogout()
                    },
                    onRequestLogout = {
                        profileExpanded = false
                        showLogoutConfirmation = true
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    SewuBottomNavigation(items, currentRoute) { route ->
                        navigateTo(navController, route)
                    }
                }
            }
        ) { padding ->
            Row(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (useNavigationRail) {
                    SewuNavigationRail(items, currentRoute) { route ->
                        navigateTo(navController, route)
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    composable("home") {
                        DashboardScreen(
                            onCreateTransaction = {
                                selectedTransactionTab = 0
                                navController.navigate("transactions") { launchSingleTop = true }
                            }
                        )
                    }
                    composable("transactions") {
                        TransactionsHubScreen(
                            selectedTab = selectedTransactionTab,
                            onSelectedTab = { selectedTransactionTab = it }
                        )
                    }
                    composable("traders") { TradersScreen() }
                    composable("analysis") { AnalysisHubScreen() }
                    composable("attendance") {
                        AttendanceScreen()
                    }
                }
            }
        }
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            shape = RoundedCornerShape(22.dp),
            containerColor = Parchment,
            tonalElevation = 0.dp,
            titleContentColor = Espresso,
            textContentColor = MutedBrown,
            title = { Text("Keluar dari akun?") },
            text = { Text("Anda akan kembali ke halaman login dan dapat masuk menggunakan akun Admin atau Manajer.") },
            confirmButton = {
                TextButton(onClick = { showLogoutConfirmation = false; onLogout() }) {
                    Text("Keluar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) { Text("Batal") }
            }
        )
    }
}

private fun navigateTo(navController: androidx.navigation.NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun SewuTopBar(
    currentUser: String,
    currentRole: String,
    showDate: Boolean,
    onProfileClick: () -> Unit,
    profileExpanded: Boolean,
    onDismissProfile: () -> Unit,
    onSwitchUser: () -> Unit,
    onRequestLogout: () -> Unit
) {
    val dateLabel = remember {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
    }

    Surface(color = Espresso, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding()
                .heightIn(min = 66.dp).padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Image(
                painter = painterResource(id = com.example.sewu_data.R.drawable.sewu_app_icon),
                contentDescription = "Logo SEWU DATA",
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("SEWU DATA", color = Parchment, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
                Text("Pasar Pring Sewu · Binangun", color = Color(0xFFD9C8B5), fontSize = 10.sp)
            }
            if (showDate) {
                Text(dateLabel, color = Color(0xFFE8DCCB), fontSize = 11.sp, maxLines = 1)
            }
            Box {
                IconButton(onClick = onProfileClick) {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Profil pengguna", tint = Parchment, modifier = Modifier.size(27.dp))
                }
                DropdownMenu(
                    expanded = profileExpanded,
                    onDismissRequest = onDismissProfile,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = White,
                    tonalElevation = 0.dp
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(currentUser, fontWeight = FontWeight.Bold, color = Espresso)
                        Text("Akun $currentRole", fontSize = 12.sp, color = MutedBrown)
                    }
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("Ganti Pengguna") }, onClick = onSwitchUser)
                    DropdownMenuItem(
                        text = { Text("Keluar dari Akun", color = MaterialTheme.colorScheme.error) },
                        onClick = onRequestLogout
                    )
                }
            }
        }
    }
}

@Composable
private fun SewuBottomNavigation(
    items: List<MainTab>,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Espresso,
        contentColor = Parchment,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 11.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Espresso,
                    selectedTextColor = Parchment,
                    unselectedIconColor = Color(0xFFD4C3AF),
                    unselectedTextColor = Color(0xFFD4C3AF),
                    indicatorColor = Color(0xFFFFE4BF)
                )
            )
        }
    }
}


@Composable
private fun SewuNavigationRail(
    items: List<MainTab>,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationRail(
        containerColor = Espresso,
        contentColor = Parchment,

    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEach { item ->
                NavigationRailItem(
                    selected = currentRoute == item.route,
                    onClick = { onNavigate(item.route) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = Espresso,
                        selectedTextColor = Parchment,
                        unselectedIconColor = Color(0xFFD4C3AF),
                        unselectedTextColor = Color(0xFFD4C3AF),
                        indicatorColor = Color(0xFFFFE4BF)
                    )
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}


@Composable
private fun HubTabs(selected: Int, onSelected: (Int) -> Unit, first: String, second: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ColorContainer).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(first, second).forEachIndexed { index, label ->
            val isSelected = selected == index
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) White else Color.Transparent)
                    .clickable { onSelected(index) }
                    .padding(horizontal = 8.dp, vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Terracotta else MutedBrown,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}


@Composable
private fun TransactionsHubScreen(
    selectedTab: Int,
    onSelectedTab: (Int) -> Unit
) {
    val stateHolder = rememberSaveableStateHolder()

    val hubHeaderContent: @Composable () -> Unit = {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SewuPageHeader(
                eyebrow = "Operasional",
                title = "Transaksi",
                subtitle = "Kelola pencatatan dan riwayat penjualan pedagang"
            )

            HubTabs(
                selectedTab,
                onSelectedTab,
                "Input Transaksi",
                "Riwayat"
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
    ) {
        stateHolder.SaveableStateProvider(
            key = "transaction-tab-$selectedTab"
        ) {
            if (selectedTab == 0) {
                InputScreen(
                    showPageHeader = false,
                    hubHeaderContent = hubHeaderContent
                )
            } else {
                HistoryScreen(
                    showPageHeader = false,
                    hubHeaderContent = hubHeaderContent
                )
            }
        }
    }
}



@Composable
private fun AnalysisHubScreen() {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    val stateHolder = rememberSaveableStateHolder()

    val hubHeaderContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SewuPageHeader(
                eyebrow = "Insight",
                title = "Analisis",
                subtitle = "Pantau kinerja dan hasil keuangan SEWU DATA"
            )

            HubTabs(
                selectedTab,
                { selectedTab = it },
                "Statistik",
                "Laporan"
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
    ) {
        stateHolder.SaveableStateProvider(
            key = "analysis-tab-$selectedTab"
        ) {
            if (selectedTab == 0) {
                StatisticsScreen(
                    showPageHeader = false,
                    hubHeaderContent = hubHeaderContent
                )
            } else {
                ReportsScreen(
                    showPageHeader = false,
                    hubHeaderContent = hubHeaderContent
                )
            }
        }
    }
}
