package com.example.data

import com.example.util.FormatUtils

object SeedData {
    fun buildSampleBackup(): BackupPayload {
        val now = System.currentTimeMillis()

        val persons = listOf(
            PersonEntity(id = "drv-budi", name = "Budi Santoso", role = PersonRole.SUPIR.key, createdAt = now - 8000),
            PersonEntity(id = "drv-andi", name = "Andi Pratama", role = PersonRole.SUPIR.key, createdAt = now - 7000),
            PersonEntity(id = "drv-joko", name = "Joko Widodo", role = PersonRole.SUPIR.key, createdAt = now - 6000),
            PersonEntity(id = "crw-raka", name = "Raka Mahendra", role = PersonRole.CREW.key, createdAt = now - 5000),
            PersonEntity(id = "crw-dimas", name = "Dimas Saputra", role = PersonRole.CREW.key, createdAt = now - 4000),
            PersonEntity(id = "crw-siska", name = "Siska Amelia", role = PersonRole.CREW.key, createdAt = now - 3000),
            PersonEntity(id = "crw-fajar", name = "Fajar Hidayat", role = PersonRole.CREW.key, createdAt = now - 2000)
        )

        return BackupPayload(
            version = 1,
            exportedAt = FormatUtils.nowTimestampIso(),
            persons = persons,
            expenses = emptyList(),
            kasbons = emptyList()
        )
    }
}
