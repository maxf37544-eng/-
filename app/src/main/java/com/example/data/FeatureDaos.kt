package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
  @Query("SELECT * FROM contacts ORDER BY favorite DESC, name ASC")
  fun observeAllContacts(): Flow<List<ContactEntity>>

  @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): ContactEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(contact: ContactEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(contacts: List<ContactEntity>)

  @Query("DELETE FROM contacts WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM contacts")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(contacts: List<ContactEntity>) {
    deleteAll()
    upsertAll(contacts)
  }
}

@Dao
interface ReminderDao {
  @Query("SELECT * FROM reminders ORDER BY completed ASC, triggerAtEpochMs ASC")
  fun observeAllReminders(): Flow<List<ReminderEntity>>

  @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): ReminderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(reminder: ReminderEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(reminders: List<ReminderEntity>)

  @Query("DELETE FROM reminders WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM reminders")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(reminders: List<ReminderEntity>) {
    deleteAll()
    upsertAll(reminders)
  }
}

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestampEpochMs DESC")
  fun observeAllTransactions(): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): TransactionEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(transaction: TransactionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(transactions: List<TransactionEntity>)

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM transactions")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(transactions: List<TransactionEntity>) {
    deleteAll()
    upsertAll(transactions)
  }
}
