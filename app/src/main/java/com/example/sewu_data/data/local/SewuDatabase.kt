package com.example.sewu_data.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.sewu_data.data.local.dao.MerchantAttendanceDao
import com.example.sewu_data.data.local.dao.TraderDao
import com.example.sewu_data.data.local.dao.TransactionDao
import com.example.sewu_data.data.local.entity.MerchantAttendanceEntity
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.data.local.entity.TransactionEntity

@Database(
    entities = [
        TraderEntity::class,
        TransactionEntity::class,
        MerchantAttendanceEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class SewuDatabase : RoomDatabase() {

    abstract fun traderDao(): TraderDao
    abstract fun transactionDao(): TransactionDao
    abstract fun merchantAttendanceDao(): MerchantAttendanceDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_transactions_traderId_month_year_week " +
                        "ON transactions (traderId, month, year, week)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `merchant_attendance` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`traderId` INTEGER NOT NULL, " +
                        "`month` TEXT NOT NULL, " +
                        "`year` INTEGER NOT NULL, " +
                        "`week` TEXT NOT NULL, " +
                        "`sessionDate` INTEGER NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "`sourceSheet` TEXT NOT NULL, " +
                        "`sourceRow` INTEGER NOT NULL, " +
                        "`sourceKeping` TEXT NOT NULL, " +
                        "`sourceOmzet` INTEGER, " +
                        "`note` TEXT NOT NULL, " +
                        "FOREIGN KEY(`traderId`) REFERENCES `traders`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_merchant_attendance_traderId` " +
                        "ON `merchant_attendance` (`traderId`)"
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_merchant_attendance_traderId_month_year_week` " +
                        "ON `merchant_attendance` (`traderId`, `month`, `year`, `week`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: SewuDatabase? = null

        fun getDatabase(context: Context): SewuDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SewuDatabase::class.java,
                    "sewu_data_batch2_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
