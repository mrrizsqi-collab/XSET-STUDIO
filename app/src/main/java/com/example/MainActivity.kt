package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ExpenseEntity
import com.example.data.KasbonEntity
import com.example.ui.components.BrandLogoMark
import com.example.ui.screens.CatatanScreen
import com.example.ui.screens.ExpenseFormSheet
import com.example.ui.screens.KasbonFormSheet
import com.example.ui.screens.LaporanScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NamaScreen
import com.example.ui.theme.ChartCoralInk
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.SetStudioTheme
import com.example.viewmodel.CatatanTab
import com.example.viewmodel.MainDestination
import com.example.viewmodel.SetStudioViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SetStudioTheme(darkTheme = false) {
                SetStudioApp()
            }
        }
    }
}

private data class NavItemSpec(
    val destination: MainDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainNavItems = listOf(
    NavItemSpec(MainDestination.CATATAN, Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    NavItemSpec(MainDestination.LAPORAN, Icons.Rounded.Assessment, Icons.Outlined.Assessment),
    NavItemSpec(MainDestination.NAMA, Icons.Rounded.Groups, Icons.Outlined.Groups)
)

@Composable
fun SetStudioApp(viewModel: SetStudioViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val hasExistingAccount by viewModel.hasExistingAccount.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(MainDestination.CATATAN) }
    var activeCatatanTab by rememberSaveable { mutableStateOf(CatatanTab.PENGELUARAN) }

    var showExpenseSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    var showKasbonSheet by remember { mutableStateOf(false) }
    var editingKasbon by remember { mutableStateOf<KasbonEntity?>(null) }

    var showLogoutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (currentUser == null) {
        LoginScreen(
            hasExistingAccount = hasExistingAccount,
            errorMessage = authError,
            onClearError = viewModel::clearAuthError,
            onLogin = viewModel::login,
            onRegister = viewModel::register
        )
        return
    }

    // Back handler returns to Catatan from secondary tabs
    BackHandler(enabled = currentDestination != MainDestination.CATATAN) {
        currentDestination = MainDestination.CATATAN
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Column(
                            modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BrandLogoMark(size = 42.dp)
                            Spacer(modifier = Modifier.padding(top = 4.dp))
                            Text(
                                text = "SET",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MintPrimary
                            )
                        }
                    },
                    modifier = Modifier.fillMaxHeight()
                ) {
                    mainNavItems.forEach { item ->
                        val selected = currentDestination == item.destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentDestination = item.destination },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.destination.label
                                )
                            },
                            label = { Text(item.destination.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = OnMintContainer,
                                selectedTextColor = MintPrimary,
                                indicatorColor = MintContainer
                            ),
                            modifier = Modifier.testTag("nav_rail_${item.destination.name.lowercase()}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    SetStudioHeaderBar(
                        currentDestination = currentDestination,
                        onLogoutClick = { showLogoutDialog = true }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            mainNavItems.forEach { item ->
                                val selected = currentDestination == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentDestination = item.destination },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.destination.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.destination.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OnMintContainer,
                                        selectedTextColor = MintPrimary,
                                        indicatorColor = MintContainer
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${item.destination.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentDestination == MainDestination.CATATAN) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (activeCatatanTab == CatatanTab.PENGELUARAN) {
                                    editingExpense = null
                                    showExpenseSheet = true
                                } else {
                                    editingKasbon = null
                                    showKasbonSheet = true
                                }
                            },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = {
                                Text(
                                    text = if (activeCatatanTab == CatatanTab.PENGELUARAN) {
                                        "Catat Nota"
                                    } else {
                                        "Catat Kasbon"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("catatan_fab")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = currentDestination,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "main_destination_transition",
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) { destination ->
                        when (destination) {
                            MainDestination.CATATAN -> CatatanScreen(
                                uiState = uiState,
                                activeTab = activeCatatanTab,
                                onTabChange = { activeCatatanTab = it },
                                onExpenseSearchChange = viewModel::updateExpenseSearch,
                                onExpenseDateFilterChange = viewModel::updateExpenseDateFilter,
                                onKasbonSearchChange = viewModel::updateKasbonSearch,
                                onKasbonStatusFilterChange = viewModel::updateKasbonStatusFilter,
                                onEditExpense = { exp ->
                                    editingExpense = exp
                                    showExpenseSheet = true
                                },
                                onDeleteExpense = viewModel::deleteExpense,
                                onEditKasbon = { k ->
                                    editingKasbon = k
                                    showKasbonSheet = true
                                },
                                onToggleKasbonStatus = viewModel::toggleKasbonStatus,
                                onDeleteKasbon = viewModel::deleteKasbon
                            )

                            MainDestination.LAPORAN -> LaporanScreen(
                                report = uiState.report,
                                onPeriodChange = viewModel::updateReportPeriod,
                                onDateRangeChange = viewModel::updateReportDateRange,
                                onExportCsv = { uri, csv ->
                                    viewModel.exportCsvToUri(context, uri, csv)
                                },
                                onShowMessage = { msg ->
                                    uiScope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )

                            MainDestination.NAMA -> NamaScreen(
                                persons = uiState.persons,
                                currentUser = currentUser,
                                onLogout = { showLogoutDialog = true },
                                onSavePerson = viewModel::savePerson,
                                onDeletePerson = viewModel::deletePerson,
                                onExportBackup = { uri -> viewModel.exportBackupToUri(context, uri) },
                                onImportBackup = { uri -> viewModel.importBackupFromUri(context, uri) },
                                onResetData = viewModel::resetData
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExpenseSheet) {
        ExpenseFormSheet(
            editingExpense = editingExpense,
            drivers = uiState.drivers,
            isCompressing = isProcessing,
            onCompressUri = { uri -> viewModel.compressReceiptImage(context, uri) },
            onDismiss = { showExpenseSheet = false },
            onSave = { id, date, driver, cat, amount, note, receipt ->
                viewModel.saveExpense(id, date, driver, cat, amount, note, receipt)
                showExpenseSheet = false
            }
        )
    }

    if (showKasbonSheet) {
        KasbonFormSheet(
            editingKasbon = editingKasbon,
            crews = uiState.crews,
            onDismiss = { showKasbonSheet = false },
            onSave = { id, date, crew, amount, status, note ->
                viewModel.saveKasbon(id, date, crew, amount, status, note)
                showKasbonSheet = false
            }
        )
    }
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar Akun?") },
            text = { Text("Anda akan kembali ke halaman Login. Semua catatan operasional tetap tersimpan aman.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        currentDestination = MainDestination.CATATAN
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ChartCoralInk)
                ) {
                    Text("Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun SetStudioHeaderBar(
    currentDestination: MainDestination,
    onLogoutClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrandLogoMark(size = 42.dp)
                    Column {
                        Text(
                            text = "SET STUDIO",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = when (currentDestination) {
                                MainDestination.CATATAN -> "Pencatatan Operasional Harian"
                                MainDestination.LAPORAN -> "Ringkasan & Laporan Keuangan"
                                MainDestination.NAMA -> "Master Tim & Backup Data"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onLogoutClick,
                    modifier = Modifier.testTag("header_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Keluar akun",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
