package com.naeneun.librarycard.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(entities = [LibraryCard::class], version = 3, exportSchema = false)
abstract class LibraryCardDatabase : RoomDatabase() {
    abstract fun libraryCardDao(): LibraryCardDao

    companion object {
        @Volatile
        private var instance: LibraryCardDatabase? = null

        fun getInstance(context: Context): LibraryCardDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE library_cards ADD COLUMN accentColorHex TEXT NOT NULL DEFAULT '#111111'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    UPDATE library_cards
                    SET
                        themeColorHex = CASE (id % 6)
                            WHEN 0 THEN '#1F3C88'
                            WHEN 1 THEN '#0E7490'
                            WHEN 2 THEN '#9A3412'
                            WHEN 3 THEN '#166534'
                            WHEN 4 THEN '#7C3AED'
                            ELSE '#BE185D'
                        END,
                        accentColorHex = CASE (id % 6)
                            WHEN 0 THEN '#102A62'
                            WHEN 1 THEN '#155E75'
                            WHEN 2 THEN '#7C2D12'
                            WHEN 3 THEN '#14532D'
                            WHEN 4 THEN '#5B21B6'
                            ELSE '#9D174D'
                        END
                    WHERE themeColorHex = '#2D3A4B'
                    """.trimIndent()
                )
            }
        }

        private fun buildDatabase(context: Context): LibraryCardDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                context,
                LibraryCardDatabase::class.java,
                "library_cards.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    scope.launch {
                        val dao = getInstance(context).libraryCardDao()
                        if (dao.count() == 0) {
                            dao.insert(
                                LibraryCard(
                                    libraryName = "태백교육도서관",
                                    memberName = "김나은",
                                    memberNumber = "14201424015373",
                                    themeColorHex = "#8F39FB",
                                    accentColorHex = "#2B1454"
                                )
                            )
                        }
                    }
                }
            }).build()
        }
    }
}
