package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [CardEntity::class, PassEntity::class], version = 11, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun passDao(): PassDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private fun backfillBuiltInDemoCardsInSql(db: SupportSQLiteDatabase) {
            try {
                // Tag any pre-existing built-in demo cards and update their visible metadata to the latest demo standard
                db.execSQL(
                    """
                    UPDATE cards
                    SET isDemo = 1,
                        holderName = 'Card Vault',
                        expiryDate = 'xx/xx'
                    WHERE isDemo = 1
                       OR (
                         LOWER(TRIM(holderName)) IN ('alex johnson', 'jhon doe', 'john doe', 'card vault')
                         AND LOWER(TRIM(nickname)) IN ('personal', 'daily expenses', 'business obsidian', 'travel rewards')
                       )
                       OR (
                         (LOWER(TRIM(nickname)) = 'personal' AND LOWER(TRIM(expiryDate)) IN ('12/28', 'xx/xx') AND LOWER(TRIM(bankName)) IN ('chase', '')) OR
                         (LOWER(TRIM(nickname)) = 'daily expenses' AND LOWER(TRIM(expiryDate)) IN ('07/29', 'xx/xx') AND LOWER(TRIM(bankName)) IN ('hdfc bank', '')) OR
                         (LOWER(TRIM(nickname)) = 'business obsidian' AND LOWER(TRIM(expiryDate)) IN ('04/27', 'xx/xx') AND LOWER(TRIM(bankName)) IN ('barclays', '')) OR
                         (LOWER(TRIM(nickname)) = 'travel rewards' AND LOWER(TRIM(expiryDate)) IN ('09/26', 'xx/xx') AND LOWER(TRIM(bankName)) IN ('state bank', ''))
                       )
                    """.trimIndent()
                )
                // Backfill bankName on very old v1 demo rows where bankName was originally empty
                db.execSQL("UPDATE cards SET bankName = 'Chase' WHERE isDemo = 1 AND TRIM(bankName) = '' AND LOWER(TRIM(nickname)) = 'personal'")
                db.execSQL("UPDATE cards SET bankName = 'HDFC Bank' WHERE isDemo = 1 AND TRIM(bankName) = '' AND LOWER(TRIM(nickname)) = 'daily expenses'")
                db.execSQL("UPDATE cards SET bankName = 'Barclays' WHERE isDemo = 1 AND TRIM(bankName) = '' AND LOWER(TRIM(nickname)) = 'business obsidian'")
                db.execSQL("UPDATE cards SET bankName = 'State Bank' WHERE isDemo = 1 AND TRIM(bankName) = '' AND LOWER(TRIM(nickname)) = 'travel rewards'")
            } catch (_: Exception) {}
        }

        // Explicit Non-destructive migrations so user data is NEVER wiped between app builds
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_2_4 = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_1_4 = object : Migration(1, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Version 5 atomically backfills isDemo = 1 on pre-existing default demo cards in SQLite
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_3_5 = object : Migration(3, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_2_5 = object : Migration(2, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_1_5 = object : Migration(1, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_4_6 = object : Migration(4, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_3_6 = object : Migration(3, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_2_6 = object : Migration(2, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        val MIGRATION_1_6 = object : Migration(1, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
            }
        }

        private fun addPinAndTagColumnsInSql(db: SupportSQLiteDatabase) {
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
            } catch (_: Exception) {}
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN tag TEXT NOT NULL DEFAULT ''")
            } catch (_: Exception) {}
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addPinAndTagColumnsInSql(db)
            }
        }

        val MIGRATION_5_7 = object : Migration(5, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
            }
        }

        val MIGRATION_4_7 = object : Migration(4, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
            }
        }

        val MIGRATION_3_7 = object : Migration(3, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
            }
        }

        val MIGRATION_2_7 = object : Migration(2, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
            }
        }

        val MIGRATION_1_7 = object : Migration(1, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
            }
        }

        private fun addBillingDayColumnInSql(db: SupportSQLiteDatabase) {
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN billingDay INTEGER")
            } catch (_: Exception) {}
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addBillingDayColumnInSql(db)
            }
        }

        val MIGRATION_6_8 = object : Migration(6, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
            }
        }

        val MIGRATION_5_8 = object : Migration(5, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
            }
        }

        val MIGRATION_4_8 = object : Migration(4, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
            }
        }

        val MIGRATION_3_8 = object : Migration(3, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
            }
        }

        val MIGRATION_2_8 = object : Migration(2, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
            }
        }

        val MIGRATION_1_8 = object : Migration(1, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
            }
        }

        private fun addCreditLimitColumnInSql(db: SupportSQLiteDatabase) {
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN creditLimit TEXT NOT NULL DEFAULT ''")
            } catch (_: Exception) {}
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_7_9 = object : Migration(7, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_6_9 = object : Migration(6, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_5_9 = object : Migration(5, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_4_9 = object : Migration(4, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_3_9 = object : Migration(3, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_2_9 = object : Migration(2, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        val MIGRATION_1_9 = object : Migration(1, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
            }
        }

        private fun createPassesTableInSql(db: SupportSQLiteDatabase) {
            try {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS passes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        issuer TEXT NOT NULL DEFAULT '',
                        category TEXT NOT NULL DEFAULT 'LOYALTY',
                        encryptedCodeValue TEXT NOT NULL,
                        barcodeFormat TEXT NOT NULL DEFAULT 'QR_CODE',
                        eventDate TEXT NOT NULL DEFAULT '',
                        autoDeleteDate TEXT NOT NULL DEFAULT '',
                        colorTheme TEXT NOT NULL DEFAULT 'TICKET_AMBER',
                        isPinned INTEGER NOT NULL DEFAULT 0,
                        isDemo INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            } catch (_: Exception) {}
        }

        private fun addV11ColumnsInSql(db: SupportSQLiteDatabase) {
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN bankId TEXT NOT NULL DEFAULT ''")
            } catch (_: Exception) {}
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN customImagePath TEXT NOT NULL DEFAULT ''")
            } catch (_: Exception) {}
            try {
                db.execSQL("ALTER TABLE cards ADD COLUMN blurRadius REAL NOT NULL DEFAULT 0")
            } catch (_: Exception) {}
            try {
                db.execSQL("ALTER TABLE passes ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
            } catch (_: Exception) {}
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_8_10 = object : Migration(8, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_7_10 = object : Migration(7, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_6_10 = object : Migration(6, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_5_10 = object : Migration(5, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_4_10 = object : Migration(4, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_3_10 = object : Migration(3, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_2_10 = object : Migration(2, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_1_10 = object : Migration(1, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_9_11 = object : Migration(9, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_8_11 = object : Migration(8, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_7_11 = object : Migration(7, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_6_11 = object : Migration(6, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_5_11 = object : Migration(5, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_4_11 = object : Migration(4, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_3_11 = object : Migration(3, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_2_11 = object : Migration(2, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        val MIGRATION_1_11 = object : Migration(1, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN cardType TEXT NOT NULL DEFAULT 'CREDIT'")
                } catch (_: Exception) {}
                try {
                    db.execSQL("ALTER TABLE cards ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
                } catch (_: Exception) {}
                backfillBuiltInDemoCardsInSql(db)
                addPinAndTagColumnsInSql(db)
                addBillingDayColumnInSql(db)
                addCreditLimitColumnInSql(db)
                createPassesTableInSql(db)
                addV11ColumnsInSql(db)
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cardvault_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_1_3,
                        MIGRATION_3_4,
                        MIGRATION_2_4,
                        MIGRATION_1_4,
                        MIGRATION_4_5,
                        MIGRATION_3_5,
                        MIGRATION_2_5,
                        MIGRATION_1_5,
                        MIGRATION_5_6,
                        MIGRATION_4_6,
                        MIGRATION_3_6,
                        MIGRATION_2_6,
                        MIGRATION_1_6,
                        MIGRATION_6_7,
                        MIGRATION_5_7,
                        MIGRATION_4_7,
                        MIGRATION_3_7,
                        MIGRATION_2_7,
                        MIGRATION_1_7,
                        MIGRATION_7_8,
                        MIGRATION_6_8,
                        MIGRATION_5_8,
                        MIGRATION_4_8,
                        MIGRATION_3_8,
                        MIGRATION_2_8,
                        MIGRATION_1_8,
                        MIGRATION_8_9,
                        MIGRATION_7_9,
                        MIGRATION_6_9,
                        MIGRATION_5_9,
                        MIGRATION_4_9,
                        MIGRATION_3_9,
                        MIGRATION_2_9,
                        MIGRATION_1_9,
                        MIGRATION_9_10,
                        MIGRATION_8_10,
                        MIGRATION_7_10,
                        MIGRATION_6_10,
                        MIGRATION_5_10,
                        MIGRATION_4_10,
                        MIGRATION_3_10,
                        MIGRATION_2_10,
                        MIGRATION_1_10,
                        MIGRATION_10_11,
                        MIGRATION_9_11,
                        MIGRATION_8_11,
                        MIGRATION_7_11,
                        MIGRATION_6_11,
                        MIGRATION_5_11,
                        MIGRATION_4_11,
                        MIGRATION_3_11,
                        MIGRATION_2_11,
                        MIGRATION_1_11
                    )
                    // Note: We deliberately do NOT call fallbackToDestructiveMigration()
                    // so SQLite preserves all saved user cards intact during upgrades.
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
