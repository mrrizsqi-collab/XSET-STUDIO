package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class PersonRole(val key: String, val label: String) {
    SUPIR("SUPIR", "Supir"),
    CREW("CREW", "Crew");

    companion object {
        fun fromKey(key: String): PersonRole =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.label.equals(key, ignoreCase = true) }
                ?: CREW
    }
}

enum class ExpenseCategory(val key: String, val label: String) {
    BBM("BBM", "BBM"),
    TOL("TOL", "Tol"),
    PARKIR("PARKIR", "Parkir"),
    MAKAN("MAKAN", "Makan"),
    LAINNYA("LAINNYA", "Lainnya");

    companion object {
        fun fromKey(key: String): ExpenseCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.label.equals(key, ignoreCase = true) }
                ?: LAINNYA
    }
}

enum class KasbonStatus(val key: String, val label: String) {
    BELUM_LUNAS("BELUM_LUNAS", "Belum Lunas"),
    LUNAS("LUNAS", "Lunas");

    companion object {
        fun fromKey(key: String): KasbonStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.label.equals(key, ignoreCase = true) }
                ?: BELUM_LUNAS
    }
}

@Entity(tableName = "persons")
data class PersonEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String, // "SUPIR" or "CREW"
    val createdAt: Long = System.currentTimeMillis()
) {
    val roleEnum: PersonRole
        get() = PersonRole.fromKey(role)
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // ISO yyyy-MM-dd
    val driverId: String,
    val driverName: String,
    val category: String, // BBM, TOL, PARKIR, MAKAN, LAINNYA
    val amount: Long,
    val note: String = "",
    val receiptBase64: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val categoryEnum: ExpenseCategory
        get() = ExpenseCategory.fromKey(category)
}

@Entity(tableName = "kasbons")
data class KasbonEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // ISO yyyy-MM-dd
    val crewId: String,
    val crewName: String,
    val amount: Long,
    val status: String = KasbonStatus.BELUM_LUNAS.key, // BELUM_LUNAS or LUNAS
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val statusEnum: KasbonStatus
        get() = KasbonStatus.fromKey(status)
}

data class BackupPayload(
    val version: Int = 1,
    val exportedAt: String,
    val persons: List<PersonEntity>,
    val expenses: List<ExpenseEntity>,
    val kasbons: List<KasbonEntity>
)
