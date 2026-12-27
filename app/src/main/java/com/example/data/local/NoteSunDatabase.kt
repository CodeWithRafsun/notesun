package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [VaultItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NoteSunDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    companion object {
        const val DATABASE_NAME = "notesun_vault.db"

        /** Placeholder migration scaffold for future schema upgrades without losing user data. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Schema v1 -> v2 migration hook
            }
        }

        @Volatile
        private var INSTANCE: NoteSunDatabase? = null

        fun getInstance(context: Context): NoteSunDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoteSunDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
