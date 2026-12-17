package com.example.data

enum class AppTab {
  NOTES,
  CONTACTS,
  REMINDERS,
  WALLET,
}

data class ContactEntry(
  val id: String,
  val name: String,
  val phoneNumber: String,
  val identity: String,
  val note: String,
  val favorite: Boolean,
  val updatedAtEpochMs: Long,
)

enum class ReminderRepeat(val key: String) {
  ONCE("once"),
  DAILY("daily"),
  WEEKLY("weekly"),
  MONTHLY("monthly");

  companion object {
    fun fromKey(key: String?): ReminderRepeat =
      entries.firstOrNull { it.key == key } ?: ONCE
  }
}

data class ReminderEntry(
  val id: String,
  val title: String,
  val details: String,
  val triggerAtEpochMs: Long,
  val repeat: ReminderRepeat,
  val completed: Boolean,
  val updatedAtEpochMs: Long,
)

enum class TransactionType(val key: String) {
  INCOME("income"),
  EXPENSE("expense");

  companion object {
    fun fromKey(key: String?): TransactionType =
      entries.firstOrNull { it.key == key } ?: EXPENSE
  }
}

data class WalletTransaction(
  val id: String,
  val type: TransactionType,
  val amount: Double,
  val category: String,
  val description: String,
  val timestampEpochMs: Long,
)

object WalletCategories {
  val expenseCategories =
    listOf("খাবার", "বাজার", "যাতায়াত", "বিল ও রিচার্জ", "চিকিৎসা", "বাসা ভাড়া", "অন্যান্য")

  val incomeCategories =
    listOf("বেতন ও আয়", "ব্যবসা", "উপহার", "হাতে জমা", "অন্যান্য")
}
