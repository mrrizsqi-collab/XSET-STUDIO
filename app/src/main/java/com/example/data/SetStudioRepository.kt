package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Clean storage abstraction layer (equivalent to storage.js).
 * Default implementation uses local Room database so the app works zero-setup offline,
 * while remaining ready to swap with Firebase Firestore or Supabase in the future.
 */
interface SetStudioStorage {
    val persons: Flow<List<PersonEntity>>
    val expenses: Flow<List<ExpenseEntity>>
    val kasbons: Flow<List<KasbonEntity>>

    suspend fun ensureSeeded()
    suspend fun savePerson(person: PersonEntity, isEdit: Boolean)
    suspend fun deletePerson(id: String)
    suspend fun saveExpense(expense: ExpenseEntity)
    suspend fun deleteExpense(id: String)
    suspend fun saveKasbon(kasbon: KasbonEntity)
    suspend fun toggleKasbonStatus(id: String, currentStatus: KasbonStatus)
    suspend fun deleteKasbon(id: String)
    suspend fun exportBackupJson(): String
    suspend fun importBackupJson(jsonString: String): ImportResult
    suspend fun resetAllData(reloadSample: Boolean)
}

data class ImportResult(
    val personCount: Int,
    val expenseCount: Int,
    val kasbonCount: Int
)

class LocalRoomStorage(
    private val dao: SetStudioDao,
    private val prefs: SharedPreferences
) : SetStudioStorage {

    override val persons: Flow<List<PersonEntity>> = dao.observePersons()
    override val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    override val kasbons: Flow<List<KasbonEntity>> = dao.observeKasbons()

    override suspend fun ensureSeeded() {
        val alreadySeeded = prefs.getBoolean(KEY_INITIAL_SEEDED, false)
        if (!alreadySeeded && dao.countPersons() == 0) {
            val sample = SeedData.buildSampleBackup()
            dao.replaceAllData(sample.persons, sample.expenses, sample.kasbons)
            prefs.edit()
                .putBoolean(KEY_INITIAL_SEEDED, true)
                .putBoolean(KEY_CLEARED_LEGACY_SAMPLES, true)
                .apply()
        } else {
            if (!alreadySeeded) {
                prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
            }
            if (!prefs.getBoolean(KEY_CLEARED_LEGACY_SAMPLES, false)) {
                dao.clearLegacySampleExpenses()
                dao.clearLegacySampleKasbons()
                prefs.edit().putBoolean(KEY_CLEARED_LEGACY_SAMPLES, true).apply()
            }
        }
    }

    override suspend fun savePerson(person: PersonEntity, isEdit: Boolean) {
        if (isEdit) {
            dao.updatePersonAndReferences(person)
        } else {
            dao.upsertPerson(person)
        }
    }

    override suspend fun deletePerson(id: String) {
        dao.deletePersonById(id)
    }

    override suspend fun saveExpense(expense: ExpenseEntity) {
        dao.upsertExpense(expense)
    }

    override suspend fun deleteExpense(id: String) {
        dao.deleteExpenseById(id)
    }

    override suspend fun saveKasbon(kasbon: KasbonEntity) {
        dao.upsertKasbon(kasbon)
    }

    override suspend fun toggleKasbonStatus(id: String, currentStatus: KasbonStatus) {
        val next = if (currentStatus == KasbonStatus.BELUM_LUNAS) {
            KasbonStatus.LUNAS
        } else {
            KasbonStatus.BELUM_LUNAS
        }
        dao.updateKasbonStatus(id, next.key)
    }

    override suspend fun deleteKasbon(id: String) {
        dao.deleteKasbonById(id)
    }

    override suspend fun exportBackupJson(): String {
        val personsList = dao.getAllPersonsOnce()
        val expensesList = dao.getAllExpensesOnce()
        val kasbonsList = dao.getAllKasbonsOnce()

        val root = JSONObject().apply {
            put("app", "SET STUDIO")
            put("version", 1)
            put("exportedAt", FormatUtils.nowTimestampIso())

            put("persons", JSONArray().apply {
                personsList.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("role", p.role)
                        put("createdAt", p.createdAt)
                    })
                }
            })

            put("expenses", JSONArray().apply {
                expensesList.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("date", e.date)
                        put("driverId", e.driverId)
                        put("driverName", e.driverName)
                        put("category", e.category)
                        put("amount", e.amount)
                        put("note", e.note)
                        if (!e.receiptBase64.isNullOrBlank()) {
                            put("receiptBase64", e.receiptBase64)
                        } else {
                            put("receiptBase64", JSONObject.NULL)
                        }
                        put("createdAt", e.createdAt)
                    })
                }
            })

            put("kasbons", JSONArray().apply {
                kasbonsList.forEach { k ->
                    put(JSONObject().apply {
                        put("id", k.id)
                        put("date", k.date)
                        put("crewId", k.crewId)
                        put("crewName", k.crewName)
                        put("amount", k.amount)
                        put("status", k.status)
                        put("note", k.note)
                        put("createdAt", k.createdAt)
                    })
                }
            })
        }

        return root.toString(2)
    }

    override suspend fun importBackupJson(jsonString: String): ImportResult {
        val root = JSONObject(jsonString)
        if (!root.has("persons") && !root.has("expenses") && !root.has("kasbons")) {
            throw IllegalArgumentException("Format file backup tidak dikenali.")
        }

        val personsList = mutableListOf<PersonEntity>()
        root.optJSONArray("persons")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue
                val role = PersonRole.fromKey(obj.optString("role", "CREW")).key
                personsList.add(
                    PersonEntity(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = name,
                        role = role,
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val expensesList = mutableListOf<ExpenseEntity>()
        root.optJSONArray("expenses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val driverName = obj.optString("driverName").trim()
                val amount = obj.optLong("amount", 0L)
                if (driverName.isEmpty() || amount <= 0L) continue
                val receipt = if (obj.isNull("receiptBase64")) null else obj.optString("receiptBase64").ifBlank { null }
                expensesList.add(
                    ExpenseEntity(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        date = obj.optString("date").ifBlank { FormatUtils.todayIso() },
                        driverId = obj.optString("driverId").ifBlank { "imp-$i" },
                        driverName = driverName,
                        category = ExpenseCategory.fromKey(obj.optString("category", "LAINNYA")).key,
                        amount = amount,
                        note = obj.optString("note", ""),
                        receiptBase64 = receipt,
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val kasbonsList = mutableListOf<KasbonEntity>()
        root.optJSONArray("kasbons")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val crewName = obj.optString("crewName").trim()
                val amount = obj.optLong("amount", 0L)
                if (crewName.isEmpty() || amount <= 0L) continue
                kasbonsList.add(
                    KasbonEntity(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        date = obj.optString("date").ifBlank { FormatUtils.todayIso() },
                        crewId = obj.optString("crewId").ifBlank { "imp-k-$i" },
                        crewName = crewName,
                        amount = amount,
                        status = KasbonStatus.fromKey(obj.optString("status", "BELUM_LUNAS")).key,
                        note = obj.optString("note", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        dao.replaceAllData(personsList, expensesList, kasbonsList)
        prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
        return ImportResult(personsList.size, expensesList.size, kasbonsList.size)
    }

    override suspend fun resetAllData(reloadSample: Boolean) {
        if (reloadSample) {
            val sample = SeedData.buildSampleBackup()
            dao.replaceAllData(sample.persons, sample.expenses, sample.kasbons)
        } else {
            dao.replaceAllData(emptyList(), emptyList(), emptyList())
        }
        prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "set_studio_prefs"
        private const val KEY_INITIAL_SEEDED = "initial_seed_completed"
        private const val KEY_CLEARED_LEGACY_SAMPLES = "cleared_legacy_samples_v1"

        fun create(context: Context): SetStudioStorage {
            val db = SetStudioDatabase.getInstance(context)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return LocalRoomStorage(db.setStudioDao(), prefs)
        }
    }
}
