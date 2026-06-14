package com.coffeebliss.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.coffeebliss.app.data.dao.MemberDao
import com.coffeebliss.app.data.dao.RedeemHistoryDao
import com.coffeebliss.app.data.dao.TransactionDao
import com.coffeebliss.app.data.entity.Member
import com.coffeebliss.app.data.entity.RedeemHistory
import com.coffeebliss.app.data.entity.Transaction

@Database(
    entities = [Member::class, Transaction::class, RedeemHistory::class],
    version = 3,
    exportSchema = false
)
abstract class CoffeeBlissDatabase : RoomDatabase() {

    abstract fun memberDao(): MemberDao
    abstract fun transactionDao(): TransactionDao
    abstract fun redeemHistoryDao(): RedeemHistoryDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_transactions_memberId " +
                        "ON transactions (memberId)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE members ADD COLUMN totalPointsEarned INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL("UPDATE members SET totalPointsEarned = points")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS redeem_history (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "memberId INTEGER NOT NULL, rewardName TEXT NOT NULL, " +
                        "pointsUsed INTEGER NOT NULL, date TEXT NOT NULL, " +
                        "FOREIGN KEY(memberId) REFERENCES members(id) ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_redeem_history_memberId " +
                        "ON redeem_history (memberId)"
                )
            }
        }

        @Volatile
        private var INSTANCE: CoffeeBlissDatabase? = null

        fun getDatabase(context: Context): CoffeeBlissDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CoffeeBlissDatabase::class.java,
                    "coffee_bliss_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
