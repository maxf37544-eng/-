package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    NoteEntity::class,
    ContactEntity::class,
    ReminderEntity::class,
    TransactionEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun noteDao(): NoteDao

  abstract fun contactDao(): ContactDao

  abstract fun reminderDao(): ReminderDao

  abstract fun transactionDao(): TransactionDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `contacts` (
              `id` TEXT NOT NULL,
              `name` TEXT NOT NULL,
              `phoneNumber` TEXT NOT NULL,
              `identity` TEXT NOT NULL,
              `note` TEXT NOT NULL,
              `favorite` INTEGER NOT NULL,
              `updatedAtEpochMs` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reminders` (
              `id` TEXT NOT NULL,
              `title` TEXT NOT NULL,
              `details` TEXT NOT NULL,
              `triggerAtEpochMs` INTEGER NOT NULL,
              `repeatKey` TEXT NOT NULL,
              `completed` INTEGER NOT NULL,
              `updatedAtEpochMs` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions` (
              `id` TEXT NOT NULL,
              `typeKey` TEXT NOT NULL,
              `amount` REAL NOT NULL,
              `category` TEXT NOT NULL,
              `description` TEXT NOT NULL,
              `timestampEpochMs` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): AppDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "smart_notes.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { instance = it }
        }
  }
}
