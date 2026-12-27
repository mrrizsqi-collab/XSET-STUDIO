package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SetStudioDao {
    // Persons
    @Query("SELECT * FROM persons ORDER BY role DESC, name COLLATE NOCASE ASC")
    fun observePersons(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM persons ORDER BY role DESC, name COLLATE NOCASE ASC")
    suspend fun getAllPersonsOnce(): List<PersonEntity>

    @Query("SELECT COUNT(*) FROM persons")
    suspend fun countPersons(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPerson(person: PersonEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersons(persons: List<PersonEntity>)

    @Update
    suspend fun updatePerson(person: PersonEntity)

    @Query("DELETE FROM persons WHERE id = :id")
    suspend fun deletePersonById(id: String)

    @Query("DELETE FROM persons")
    suspend fun clearPersons()

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("UPDATE expenses SET driverName = :newName WHERE driverId = :driverId")
    suspend fun renameDriverInExpenses(driverId: String, newName: String)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    // Kasbons
    @Query("SELECT * FROM kasbons ORDER BY date DESC, createdAt DESC")
    fun observeKasbons(): Flow<List<KasbonEntity>>

    @Query("SELECT * FROM kasbons ORDER BY date DESC, createdAt DESC")
    suspend fun getAllKasbonsOnce(): List<KasbonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKasbon(kasbon: KasbonEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKasbons(kasbons: List<KasbonEntity>)

    @Query("UPDATE kasbons SET crewName = :newName WHERE crewId = :crewId")
    suspend fun renameCrewInKasbons(crewId: String, newName: String)

    @Query("UPDATE kasbons SET status = :status WHERE id = :id")
    suspend fun updateKasbonStatus(id: String, status: String)

    @Query("DELETE FROM kasbons WHERE id = :id")
    suspend fun deleteKasbonById(id: String)

    @Query("DELETE FROM kasbons")
    suspend fun clearKasbons()

    @Query("DELETE FROM expenses WHERE id IN ('exp-1','exp-2','exp-3','exp-4','exp-5','exp-6','exp-7','exp-8')")
    suspend fun clearLegacySampleExpenses()

    @Query("DELETE FROM kasbons WHERE id IN ('ksb-1','ksb-2','ksb-3','ksb-4','ksb-5')")
    suspend fun clearLegacySampleKasbons()

    @Transaction
    suspend fun replaceAllData(
        persons: List<PersonEntity>,
        expenses: List<ExpenseEntity>,
        kasbons: List<KasbonEntity>
    ) {
        clearExpenses()
        clearKasbons()
        clearPersons()
        if (persons.isNotEmpty()) insertPersons(persons)
        if (expenses.isNotEmpty()) insertExpenses(expenses)
        if (kasbons.isNotEmpty()) insertKasbons(kasbons)
    }

    @Transaction
    suspend fun updatePersonAndReferences(person: PersonEntity) {
        upsertPerson(person)
        if (person.roleEnum == PersonRole.SUPIR) {
            renameDriverInExpenses(person.id, person.name)
        } else {
            renameCrewInKasbons(person.id, person.name)
        }
    }
}
