package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PersonEntity::class, ExpenseEntity::class, KasbonEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SetStudioDatabase : RoomDatabase() {
    abstract fun setStudioDao(): SetStudioDao

    companion object {
        @Volatile
        private var INSTANCE: SetStudioDatabase? = null

        fun getInstance(context: Context): SetStudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SetStudioDatabase::class.java,
                    "set_studio_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
