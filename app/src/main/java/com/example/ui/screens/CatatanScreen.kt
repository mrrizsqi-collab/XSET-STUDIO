package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExpenseEntity
import com.example.data.KasbonEntity
import com.example.data.KasbonStatus
import com.example.data.PersonRole
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CleanCard
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.KasbonStatusBadge
import com.example.ui.components.PersonAvatar
import com.example.ui.components.ReceiptViewerDialog
import com.example.ui.components.categoryVisual
import com.example.ui.theme.ChartCoralInk
import com.example.ui.theme.MintBright
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintPrimaryDark
import com.example.ui.theme.StatusBelumBg
import com.example.ui.theme.StatusBelumInk
import com.example.ui.theme.StatusLunasBg
import com.example.ui.theme.StatusLunasInk
import com.example.util.FormatUtils
import com.example.viewmodel.CatatanTab
import com.example.viewmodel.SetStudioUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanScreen(
    uiState: SetStudioUiState,
    activeTab: CatatanTab,
    onTabChange: (CatatanTab) -> Unit,
    onExpenseSearchChange: (String) -> Unit,
    onExpenseDateFilterChange: (String?) -> Unit,
    onKasbonSearchChange: (String) -> Unit,
    onKasbonStatusFilterChange: (KasbonStatus?) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onEditKasbon: (KasbonEntity) -> Unit,
    onToggleKasbonStatus: (KasbonEntity) -> Unit,
    onDeleteKasbon: (KasbonEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewingReceipt by remember { mutableStateOf<ExpenseEntity?>(null) }
    var deletingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var deletingKasbon by remember { mutableStateOf<KasbonEntity?>(null) }
    var showDateFilterDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Segmented Pill Tab Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CatatanTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { onTabChange(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("catatan_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (tab == CatatanTab.PENGELUARAN) {
                                        Icons.Rounded.DirectionsCar
                                    } else {
                                        Icons.Rounded.AccountBalanceWallet
                                    },
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (tab == CatatanTab.PENGELUARAN) "Pengeluaran" else "Kasbon Crew",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
            label = "catatan_tab_content",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                CatatanTab.PENGELUARAN -> ExpenseListTab(
                    expenses = uiState.filteredExpenses,
                    searchQuery = uiState.expenseSearch,
                    dateFilter = uiState.expenseDateFilter,
                    onSearchChange = onExpenseSearchChange,
                    onOpenDateFilter = { showDateFilterDialog = true },
                    onClearDateFilter = { onExpenseDateFilterChange(null) },
                    onViewReceipt = { viewingReceipt = it },
                    onEdit = onEditExpense,
                    onDelete = { deletingExpense = it }
                )

                CatatanTab.KASBON -> KasbonListTab(
                    kasbons = uiState.filteredKasbons,
                    searchQuery = uiState.kasbonSearch,
                    statusFilter = uiState.kasbonStatusFilter,
                    onSearchChange = onKasbonSearchChange,
                    onStatusFilterChange = onKasbonStatusFilterChange,
                    onToggleStatus = onToggleKasbonStatus,
                    onEdit = onEditKasbon,
                    onDelete = { deletingKasbon = it }
                )
            }
        }
    }

    // Filter Date Dialog
    if (showDateFilterDialog) {
        val initialMillis = FormatUtils.isoToUtcMillis(uiState.expenseDateFilter ?: FormatUtils.todayIso())
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDateFilterDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            onExpenseDateFilterChange(FormatUtils.utcMillisToIso(it))
                        }
                        showDateFilterDialog = false
                    }
                ) {
                    Text("Filter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateFilterDialog = false }) {
                    Text(stringResource(R.string.action_batal))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    // Receipt Modal
    viewingReceipt?.let { exp ->
        exp.receiptBase64?.let { base64 ->
            ReceiptViewerDialog(
                title = "${exp.driverName} • ${exp.categoryEnum.label}",
                subtitle = "${FormatUtils.formatDisplayDate(exp.date)} • ${FormatUtils.formatRupiah(exp.amount)}",
                base64Image = base64,
                onDismiss = { viewingReceipt = null }
            )
        }
    }

    // Confirm Delete Expense
    deletingExpense?.let { exp ->
        AlertDialog(
            onDismissRequest = { deletingExpense = null },
            title = { Text("Hapus Pengeluaran?") },
            text = {
                Text(
                    "Catatan ${exp.categoryEnum.label} milik ${exp.driverName} (${FormatUtils.formatRupiah(exp.amount)}) akan dihapus permanen."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExpense(exp)
                        deletingExpense = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ChartCoralInk)
                ) {
                    Text(stringResource(R.string.action_hapus), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingExpense = null }) {
                    Text(stringResource(R.string.action_batal))
                }
            }
        )
    }

    // Confirm Delete Kasbon
    deletingKasbon?.let { k ->
        AlertDialog(
            onDismissRequest = { deletingKasbon = null },
            title = { Text("Hapus Kasbon?") },
            text = {
                Text(
                    "Kasbon milik ${k.crewName} (${FormatUtils.formatRupiah(k.amount)}) akan dihapus permanen."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteKasbon(k)
                        deletingKasbon = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ChartCoralInk)
                ) {
                    Text(stringResource(R.string.action_hapus), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingKasbon = null }) {
                    Text(stringResource(R.string.action_batal))
                }
            }
        )
    }
}

@Composable
private fun ExpenseListTab(
    expenses: List<ExpenseEntity>,
    searchQuery: String,
    dateFilter: String?,
    onSearchChange: (String) -> Unit,
    onOpenDateFilter: () -> Unit,
    onClearDateFilter: () -> Unit,
    onViewReceipt: (ExpenseEntity) -> Unit,
    onEdit: (ExpenseEntity) -> Unit,
    onDelete: (ExpenseEntity) -> Unit
) {
    val totalAmount = remember(expenses) { expenses.sumOf { it.amount } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero summary card with signature fresh mint gradient
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MintPrimary, MintPrimaryDark)
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (dateFilter == null) "Total Pengeluaran Supir" else "Pengeluaran ${FormatUtils.formatShortDate(dateFilter)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.formatRupiah(totalAmount),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${expenses.size} catatan ditampilkan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MintBright.copy(alpha = 0.25f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }

        // Search & Date Filter bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari supir / catatan...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("expense_search_input")
                )

                Surface(
                    onClick = onOpenDateFilter,
                    shape = RoundedCornerShape(14.dp),
                    color = if (dateFilter != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (dateFilter != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("expense_date_filter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = stringResource(R.string.cd_pilih_tanggal),
                            tint = if (dateFilter != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (dateFilter != null) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = true,
                        onClick = onClearDateFilter,
                        label = { Text("Tanggal: ${FormatUtils.formatDisplayDate(dateFilter)}") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus filter tanggal",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("clear_expense_date_chip")
                    )
                }
            }
        }

        if (expenses.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.DirectionsCar,
                    title = "Belum ada pengeluaran",
                    subtitle = if (searchQuery.isNotEmpty() || dateFilter != null) {
                        "Tidak ada catatan yang cocok dengan pencarian atau filter tanggal."
                    } else {
                        "Tekan tombol + di kanan bawah untuk mencatat pengeluaran supir pertama."
                    }
                )
            }
        } else {
            items(expenses, key = { it.id }) { expense ->
                ExpenseHistoryCard(
                    expense = expense,
                    onViewReceipt = { onViewReceipt(expense) },
                    onEdit = { onEdit(expense) },
                    onDelete = { onDelete(expense) }
                )
            }
        }
    }
}

@Composable
private fun ExpenseHistoryCard(
    expense: ExpenseEntity,
    onViewReceipt: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val visual = categoryVisual(expense.categoryEnum)
    val hasPhoto = !expense.receiptBase64.isNullOrBlank()

    CleanCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(visual.background),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.ink,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = expense.driverName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FormatUtils.formatRupiah(expense.amount),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryBadge(category = expense.categoryEnum)
                        Text(
                            text = FormatUtils.formatDisplayDate(expense.date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (expense.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = expense.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (hasPhoto) {
                    TextButton(
                        onClick = onViewReceipt,
                        modifier = Modifier.testTag("view_receipt_${expense.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = stringResource(R.string.cd_lihat_nota),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lihat Nota", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = "Tanpa foto nota",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_expense_${expense.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_item),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_expense_${expense.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_hapus_item),
                            tint = ChartCoralInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KasbonListTab(
    kasbons: List<KasbonEntity>,
    searchQuery: String,
    statusFilter: KasbonStatus?,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (KasbonStatus?) -> Unit,
    onToggleStatus: (KasbonEntity) -> Unit,
    onEdit: (KasbonEntity) -> Unit,
    onDelete: (KasbonEntity) -> Unit
) {
    val activeTotal = remember(kasbons) {
        kasbons.filter { it.statusEnum == KasbonStatus.BELUM_LUNAS }.sumOf { it.amount }
    }
    val paidTotal = remember(kasbons) {
        kasbons.filter { it.statusEnum == KasbonStatus.LUNAS }.sumOf { it.amount }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dual summary row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = StatusBelumBg,
                    border = BorderStroke(1.dp, StatusBelumInk.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Belum Lunas",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusBelumInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.formatRupiah(activeTotal),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StatusBelumInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = StatusLunasBg,
                    border = BorderStroke(1.dp, StatusLunasInk.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Sudah Lunas",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusLunasInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.formatRupiah(paidTotal),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StatusLunasInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Search
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari nama crew / catatan...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kasbon_search_input")
            )
        }

        // Quick status filter chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { onStatusFilterChange(null) },
                    label = { Text("Semua") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = statusFilter == KasbonStatus.BELUM_LUNAS,
                    onClick = { onStatusFilterChange(KasbonStatus.BELUM_LUNAS) },
                    label = { Text("Belum Lunas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusBelumBg,
                        selectedLabelColor = StatusBelumInk
                    )
                )
                FilterChip(
                    selected = statusFilter == KasbonStatus.LUNAS,
                    onClick = { onStatusFilterChange(KasbonStatus.LUNAS) },
                    label = { Text("Lunas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusLunasBg,
                        selectedLabelColor = StatusLunasInk
                    )
                )
            }
        }

        if (kasbons.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Belum ada catatan kasbon",
                    subtitle = "Tekan tombol + di kanan bawah untuk mencatat kasbon crew."
                )
            }
        } else {
            items(kasbons, key = { it.id }) { kasbon ->
                KasbonHistoryCard(
                    kasbon = kasbon,
                    onToggleStatus = { onToggleStatus(kasbon) },
                    onEdit = { onEdit(kasbon) },
                    onDelete = { onDelete(kasbon) }
                )
            }
        }
    }
}

@Composable
private fun KasbonHistoryCard(
    kasbon: KasbonEntity,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isPaid = kasbon.statusEnum == KasbonStatus.LUNAS
    CleanCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonAvatar(name = kasbon.crewName, role = PersonRole.CREW, size = 44.dp)

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = kasbon.crewName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FormatUtils.formatRupiah(kasbon.amount),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isPaid) StatusLunasInk else StatusBelumInk
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KasbonStatusBadge(status = kasbon.statusEnum)
                        Text(
                            text = FormatUtils.formatDisplayDate(kasbon.date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (kasbon.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = kasbon.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 1-click quick toggle button!
                OutlinedButton(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isPaid) StatusBelumInk.copy(alpha = 0.5f) else StatusLunasInk
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isPaid) StatusBelumInk else StatusLunasInk,
                        containerColor = if (isPaid) StatusBelumBg.copy(alpha = 0.5f) else StatusLunasBg.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_kasbon_${kasbon.id}")
                ) {
                    Icon(
                        imageVector = if (isPaid) Icons.Rounded.Replay else Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.cd_toggle_status),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPaid) "Tandai Belum Lunas" else "Tandai Lunas",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_kasbon_${kasbon.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_item),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_kasbon_${kasbon.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_hapus_item),
                            tint = ChartCoralInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
