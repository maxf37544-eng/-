package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
  @PrimaryKey val id: String,
  val name: String,
  val phoneNumber: String,
  val identity: String,
  val note: String,
  val favorite: Boolean,
  val updatedAtEpochMs: Long,
)

@Entity(tableName = "reminders")
data class ReminderEntity(
  @PrimaryKey val id: String,
  val title: String,
  val details: String,
  val triggerAtEpochMs: Long,
  val repeatKey: String,
  val completed: Boolean,
  val updatedAtEpochMs: Long,
)

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey val id: String,
  val typeKey: String,
  val amount: Double,
  val category: String,
  val description: String,
  val timestampEpochMs: Long,
)

fun ContactEntity.toDomain(): ContactEntry =
  ContactEntry(
    id = id,
    name = name,
    phoneNumber = phoneNumber,
    identity = identity,
    note = note,
    favorite = favorite,
    updatedAtEpochMs = updatedAtEpochMs,
  )

fun ContactEntry.toEntity(): ContactEntity =
  ContactEntity(
    id = id,
    name = name,
    phoneNumber = phoneNumber,
    identity = identity,
    note = note,
    favorite = favorite,
    updatedAtEpochMs = updatedAtEpochMs,
  )

fun ReminderEntity.toDomain(): ReminderEntry =
  ReminderEntry(
    id = id,
    title = title,
    details = details,
    triggerAtEpochMs = triggerAtEpochMs,
    repeat = ReminderRepeat.fromKey(repeatKey),
    completed = completed,
    updatedAtEpochMs = updatedAtEpochMs,
  )

fun ReminderEntry.toEntity(): ReminderEntity =
  ReminderEntity(
    id = id,
    title = title,
    details = details,
    triggerAtEpochMs = triggerAtEpochMs,
    repeatKey = repeat.key,
    completed = completed,
    updatedAtEpochMs = updatedAtEpochMs,
  )

fun TransactionEntity.toDomain(): WalletTransaction =
  WalletTransaction(
    id = id,
    type = TransactionType.fromKey(typeKey),
    amount = amount,
    category = category,
    description = description,
    timestampEpochMs = timestampEpochMs,
  )

fun WalletTransaction.toEntity(): TransactionEntity =
  TransactionEntity(
    id = id,
    typeKey = type.key,
    amount = amount,
    category = category,
    description = description,
    timestampEpochMs = timestampEpochMs,
  )
