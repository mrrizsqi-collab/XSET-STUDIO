package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthResult
import com.example.data.AuthUser
import com.example.data.ExpenseCategory
import com.example.data.ExpenseEntity
import com.example.data.KasbonEntity
import com.example.data.KasbonStatus
import com.example.data.LocalAuthManager
import com.example.data.LocalRoomStorage
import com.example.data.PersonEntity
import com.example.data.PersonRole
import com.example.data.SetStudioStorage
import com.example.util.FormatUtils
import com.example.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class MainDestination(val label: String) {
    CATATAN("Catatan"),
    LAPORAN("Laporan"),
    NAMA("Nama")
}

enum class CatatanTab(val label: String) {
    PENGELUARAN("Pengeluaran Supir"),
    KASBON("Kasbon Crew")
}

enum class ReportPeriod(val label: String) {
    HARI_INI("Hari Ini"),
    BULAN_INI("Bulan Ini"),
    SEMUA("Semua Waktu"),
    RENTANG("Rentang")
}

data class PersonSummary(
    val id: String,
    val name: String,
    val count: Int,
    val amount: Long
)

data class CategoryBreakdown(
    val category: ExpenseCategory,
    val amount: Long,
    val count: Int
)

data class ReportUiState(
    val period: ReportPeriod = ReportPeriod.BULAN_INI,
    val startDate: String = FormatUtils.startOfCurrentMonthIso(),
    val endDate: String = FormatUtils.todayIso(),
    val periodLabel: String = FormatUtils.currentMonthLabel(),
    val totalExpense: Long = 0L,
    val totalKasbonActive: Long = 0L,
    val totalKasbonPaid: Long = 0L,
    val expenseCount: Int = 0,
    val activeKasbonCount: Int = 0,
    val paidKasbonCount: Int = 0,
    val driverSummaries: List<PersonSummary> = emptyList(),
    val crewSummaries: List<PersonSummary> = emptyList(),
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val filteredKasbons: List<KasbonEntity> = emptyList()
)

data class SetStudioUiState(
    val persons: List<PersonEntity> = emptyList(),
    val drivers: List<PersonEntity> = emptyList(),
    val crews: List<PersonEntity> = emptyList(),
    val allExpenses: List<ExpenseEntity> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val allKasbons: List<KasbonEntity> = emptyList(),
    val filteredKasbons: List<KasbonEntity> = emptyList(),
    val expenseSearch: String = "",
    val expenseDateFilter: String? = null,
    val kasbonSearch: String = "",
    val kasbonStatusFilter: KasbonStatus? = null,
    val report: ReportUiState = ReportUiState(),
    val isReady: Boolean = false
)

private data class FilterState(
    val expenseSearch: String = "",
    val expenseDateFilter: String? = null,
    val kasbonSearch: String = "",
    val kasbonStatusFilter: KasbonStatus? = null,
    val reportPeriod: ReportPeriod = ReportPeriod.BULAN_INI,
    val reportStartDate: String = FormatUtils.startOfCurrentMonthIso(),
    val reportEndDate: String = FormatUtils.todayIso()
)

class SetStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val storage: SetStudioStorage = LocalRoomStorage.create(application)
    private val authManager: LocalAuthManager = LocalAuthManager(application)

    private val _currentUser = MutableStateFlow<AuthUser?>(authManager.getActiveUser())
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val _hasExistingAccount = MutableStateFlow(authManager.hasAnyAccount())
    val hasExistingAccount: StateFlow<Boolean> = _hasExistingAccount.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    private val _isReady = MutableStateFlow(false)

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    val uiState: StateFlow<SetStudioUiState> = combine(
        storage.persons,
        storage.expenses,
        storage.kasbons,
        _filterState,
        _isReady
    ) { persons, expenses, kasbons, filter, ready ->
        val drivers = persons.filter { it.roleEnum == PersonRole.SUPIR }
        val crews = persons.filter { it.roleEnum == PersonRole.CREW }

        val qExp = filter.expenseSearch.trim().lowercase()
        val filteredExpenses = expenses.filter { e ->
            val matchesQuery = qExp.isEmpty() ||
                e.driverName.lowercase().contains(qExp) ||
                e.note.lowercase().contains(qExp) ||
                e.categoryEnum.label.lowercase().contains(qExp)
            val matchesDate = filter.expenseDateFilter.isNullOrBlank() || e.date == filter.expenseDateFilter
            matchesQuery && matchesDate
        }

        val qKasbon = filter.kasbonSearch.trim().lowercase()
        val filteredKasbons = kasbons.filter { k ->
            val matchesQuery = qKasbon.isEmpty() ||
                k.crewName.lowercase().contains(qKasbon) ||
                k.note.lowercase().contains(qKasbon)
            val matchesStatus = filter.kasbonStatusFilter == null || k.statusEnum == filter.kasbonStatusFilter
            matchesQuery && matchesStatus
        }

        val report = computeReport(expenses, kasbons, filter)

        SetStudioUiState(
            persons = persons,
            drivers = drivers,
            crews = crews,
            allExpenses = expenses,
            filteredExpenses = filteredExpenses,
            allKasbons = kasbons,
            filteredKasbons = filteredKasbons,
            expenseSearch = filter.expenseSearch,
            expenseDateFilter = filter.expenseDateFilter,
            kasbonSearch = filter.kasbonSearch,
            kasbonStatusFilter = filter.kasbonStatusFilter,
            report = report,
            isReady = ready
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SetStudioUiState()
    )

    init {
        viewModelScope.launch {
            storage.ensureSeeded()
            _isReady.value = true
        }
    }

    // Auth actions
    fun clearAuthError() {
        _authError.value = null
    }

    fun login(username: String, password: String) {
        when (val result = authManager.login(username, password)) {
            is AuthResult.Success -> {
                _authError.value = null
                _currentUser.value = result.user
                _hasExistingAccount.value = true
                _snackbarMessage.tryEmit("Selamat datang, ${result.user.fullName}")
            }
            is AuthResult.Error -> {
                _authError.value = result.message
            }
        }
    }

    fun register(fullName: String, username: String, password: String, confirmPassword: String) {
        when (val result = authManager.register(fullName, username, password, confirmPassword)) {
            is AuthResult.Success -> {
                _authError.value = null
                _currentUser.value = result.user
                _hasExistingAccount.value = true
                _snackbarMessage.tryEmit("Akun dibuat. Halo, ${result.user.fullName}")
            }
            is AuthResult.Error -> {
                _authError.value = result.message
            }
        }
    }

    fun logout() {
        authManager.logout()
        _currentUser.value = null
        _authError.value = null
        _hasExistingAccount.value = authManager.hasAnyAccount()
    }

    private fun computeReport(
        expenses: List<ExpenseEntity>,
        kasbons: List<KasbonEntity>,
        filter: FilterState
    ): ReportUiState {
        val today = FormatUtils.todayIso()
        val monthStart = FormatUtils.startOfCurrentMonthIso()

        val (startBound, endBound, label) = when (filter.reportPeriod) {
            ReportPeriod.HARI_INI -> Triple(today, today, "Hari Ini (${FormatUtils.formatShortDate(today)})")
            ReportPeriod.BULAN_INI -> Triple(monthStart, today, "Bulan Ini (${FormatUtils.currentMonthLabel()})")
            ReportPeriod.SEMUA -> Triple(null, null, "Semua Waktu")
            ReportPeriod.RENTANG -> {
                val safeStart = minOf(filter.reportStartDate, filter.reportEndDate)
                val safeEnd = maxOf(filter.reportStartDate, filter.reportEndDate)
                Triple(
                    safeStart,
                    safeEnd,
                    "${FormatUtils.formatShortDate(safeStart)} - ${FormatUtils.formatShortDate(safeEnd)}"
                )
            }
        }

        fun inRange(dateIso: String): Boolean {
            if (startBound != null && dateIso < startBound) return false
            if (endBound != null && dateIso > endBound) return false
            return true
        }

        val repExpenses = expenses.filter { inRange(it.date) }
        val repKasbons = kasbons.filter { inRange(it.date) }

        val activeKasbons = repKasbons.filter { it.statusEnum == KasbonStatus.BELUM_LUNAS }
        val paidKasbons = repKasbons.filter { it.statusEnum == KasbonStatus.LUNAS }

        val driverSummaries = repExpenses
            .groupBy { it.driverId to it.driverName }
            .map { (key, list) ->
                PersonSummary(
                    id = key.first,
                    name = key.second,
                    count = list.size,
                    amount = list.sumOf { it.amount }
                )
            }
            .sortedByDescending { it.amount }

        val crewSummaries = activeKasbons
            .groupBy { it.crewId to it.crewName }
            .map { (key, list) ->
                PersonSummary(
                    id = key.first,
                    name = key.second,
                    count = list.size,
                    amount = list.sumOf { it.amount }
                )
            }
            .sortedByDescending { it.amount }

        val categoryBreakdown = repExpenses
            .groupBy { it.categoryEnum }
            .map { (cat, list) ->
                CategoryBreakdown(
                    category = cat,
                    amount = list.sumOf { it.amount },
                    count = list.size
                )
            }
            .sortedByDescending { it.amount }

        return ReportUiState(
            period = filter.reportPeriod,
            startDate = filter.reportStartDate,
            endDate = filter.reportEndDate,
            periodLabel = label,
            totalExpense = repExpenses.sumOf { it.amount },
            totalKasbonActive = activeKasbons.sumOf { it.amount },
            totalKasbonPaid = paidKasbons.sumOf { it.amount },
            expenseCount = repExpenses.size,
            activeKasbonCount = activeKasbons.size,
            paidKasbonCount = paidKasbons.size,
            driverSummaries = driverSummaries,
            crewSummaries = crewSummaries,
            categoryBreakdown = categoryBreakdown,
            filteredExpenses = repExpenses,
            filteredKasbons = repKasbons
        )
    }

    // Filters
    fun updateExpenseSearch(query: String) {
        _filterState.value = _filterState.value.copy(expenseSearch = query)
    }

    fun updateExpenseDateFilter(dateIso: String?) {
        _filterState.value = _filterState.value.copy(expenseDateFilter = dateIso)
    }

    fun updateKasbonSearch(query: String) {
        _filterState.value = _filterState.value.copy(kasbonSearch = query)
    }

    fun updateKasbonStatusFilter(status: KasbonStatus?) {
        _filterState.value = _filterState.value.copy(kasbonStatusFilter = status)
    }

    fun updateReportPeriod(period: ReportPeriod) {
        _filterState.value = _filterState.value.copy(reportPeriod = period)
    }

    fun updateReportDateRange(startIso: String, endIso: String) {
        _filterState.value = _filterState.value.copy(
            reportPeriod = ReportPeriod.RENTANG,
            reportStartDate = startIso,
            reportEndDate = endIso
        )
    }

    // Person CRUD
    fun savePerson(existingId: String?, name: String, role: PersonRole) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val isEdit = existingId != null
            val entity = PersonEntity(
                id = existingId ?: UUID.randomUUID().toString(),
                name = cleanName,
                role = role.key,
                createdAt = System.currentTimeMillis()
            )
            storage.savePerson(entity, isEdit)
            _snackbarMessage.tryEmit(
                if (isEdit) "Nama \"$cleanName\" diperbarui" else "${role.label} \"$cleanName\" ditambahkan"
            )
        }
    }

    fun deletePerson(person: PersonEntity) {
        viewModelScope.launch {
            storage.deletePerson(person.id)
            _snackbarMessage.tryEmit("${person.name} dihapus dari daftar")
        }
    }

    // Expense CRUD
    fun saveExpense(
        existingId: String?,
        dateIso: String,
        driver: PersonEntity,
        category: ExpenseCategory,
        amount: Long,
        note: String,
        receiptBase64: String?
    ) {
        if (amount <= 0L) return
        viewModelScope.launch {
            val entity = ExpenseEntity(
                id = existingId ?: UUID.randomUUID().toString(),
                date = dateIso,
                driverId = driver.id,
                driverName = driver.name,
                category = category.key,
                amount = amount,
                note = note.trim(),
                receiptBase64 = receiptBase64,
                createdAt = System.currentTimeMillis()
            )
            storage.saveExpense(entity)
            _snackbarMessage.tryEmit(
                if (existingId != null) "Pengeluaran diperbarui" else "Pengeluaran ${FormatUtils.formatRupiah(amount)} dicatat"
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            storage.deleteExpense(expense.id)
            _snackbarMessage.tryEmit("Catatan pengeluaran dihapus")
        }
    }

    // Kasbon CRUD
    fun saveKasbon(
        existingId: String?,
        dateIso: String,
        crew: PersonEntity,
        amount: Long,
        status: KasbonStatus,
        note: String
    ) {
        if (amount <= 0L) return
        viewModelScope.launch {
            val entity = KasbonEntity(
                id = existingId ?: UUID.randomUUID().toString(),
                date = dateIso,
                crewId = crew.id,
                crewName = crew.name,
                amount = amount,
                status = status.key,
                note = note.trim(),
                createdAt = System.currentTimeMillis()
            )
            storage.saveKasbon(entity)
            _snackbarMessage.tryEmit(
                if (existingId != null) "Kasbon diperbarui" else "Kasbon ${FormatUtils.formatRupiah(amount)} dicatat"
            )
        }
    }

    fun toggleKasbonStatus(kasbon: KasbonEntity) {
        viewModelScope.launch {
            storage.toggleKasbonStatus(kasbon.id, kasbon.statusEnum)
            val msg = if (kasbon.statusEnum == KasbonStatus.BELUM_LUNAS) {
                "Kasbon ${kasbon.crewName} ditandai Lunas"
            } else {
                "Kasbon ${kasbon.crewName} kembali Belum Lunas"
            }
            _snackbarMessage.tryEmit(msg)
        }
    }

    fun deleteKasbon(kasbon: KasbonEntity) {
        viewModelScope.launch {
            storage.deleteKasbon(kasbon.id)
            _snackbarMessage.tryEmit("Catatan kasbon dihapus")
        }
    }

    // Receipt Compression
    suspend fun compressReceiptImage(context: Context, uri: Uri): String? {
        _isProcessing.value = true
        return try {
            val result = ImageUtils.compressUriToBase64(context, uri)
            if (result == null) {
                _snackbarMessage.tryEmit("Gagal memproses foto nota")
            }
            result
        } finally {
            _isProcessing.value = false
        }
    }

    // Backup Export / Import / Reset
    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isProcessing.value = true
            try {
                val json = storage.exportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Tidak bisa menulis file")
                }
                _snackbarMessage.tryEmit("Backup JSON berhasil disimpan")
            } catch (e: Exception) {
                _snackbarMessage.tryEmit("Gagal export backup: ${e.message ?: "Error"}")
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun importBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isProcessing.value = true
            try {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: throw IllegalStateException("Tidak bisa membaca file")
                }
                val res = storage.importBackupJson(json)
                _snackbarMessage.tryEmit(
                    "Import berhasil: ${res.personCount} nama, ${res.expenseCount} pengeluaran, ${res.kasbonCount} kasbon"
                )
            } catch (e: Exception) {
                _snackbarMessage.tryEmit("Gagal import backup: ${e.message ?: "Format tidak valid"}")
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun exportCsvToUri(context: Context, uri: Uri, csvContent: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csvContent.toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Tidak bisa menulis file CSV")
                }
                _snackbarMessage.tryEmit("Laporan CSV berhasil diunduh")
            } catch (e: Exception) {
                _snackbarMessage.tryEmit("Gagal simpan CSV: ${e.message ?: "Error"}")
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun resetData(reloadSample: Boolean) {
        viewModelScope.launch {
            _isProcessing.value = true
            try {
                storage.resetAllData(reloadSample)
                _filterState.value = FilterState()
                _snackbarMessage.tryEmit(
                    if (reloadSample) "Data direset ke contoh awal" else "Semua data berhasil dikosongkan"
                )
            } finally {
                _isProcessing.value = false
            }
        }
    }
}
