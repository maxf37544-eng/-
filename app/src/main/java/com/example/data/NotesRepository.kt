package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NotesRepository(
  private val noteDao: NoteDao,
  private val contactDao: ContactDao,
  private val reminderDao: ReminderDao,
  private val transactionDao: TransactionDao,
  private val preferencesRepository: UserPreferencesRepository,
) {
  val allNotes: Flow<List<Note>> =
    noteDao.observeAllNotes().map { list -> list.map { it.toDomain() } }

  val allContacts: Flow<List<ContactEntry>> =
    contactDao.observeAllContacts().map { list -> list.map { it.toDomain() } }

  val allReminders: Flow<List<ReminderEntry>> =
    reminderDao.observeAllReminders().map { list -> list.map { it.toDomain() } }

  val allTransactions: Flow<List<WalletTransaction>> =
    transactionDao.observeAllTransactions().map { list -> list.map { it.toDomain() } }

  val preferences: Flow<UserPreferences> = preferencesRepository.preferencesFlow

  suspend fun ensureWelcomeNoteSeeded() {
    val alreadySeeded = preferencesRepository.getHasSeededWelcome()
    if (!alreadySeeded && noteDao.getNoteCount() == 0) {
      val nowMs = System.currentTimeMillis()
      val welcomeNote =
        Note(
          id = "welcome-1",
          title = "নোটবুক অ্যাপে স্বাগতম! 🎉",
          bodyHtml =
            "এটি আপনার ব্যক্তিগত ও অফলাইন নোটবুক, নম্বর, রিমাইন্ডার এবং দৈনন্দিন হিসাবের ওয়ালেট অ্যাপ।<br><ul><li><b>নোটস:</b> রঙিন নোট ও চেকলিস্ট তৈরি করুন।</li><li><b>নম্বর:</b> নাম ও পরিচয় সহ জরুরি ফোন নম্বর সেভ করুন।</li><li><b>রিমাইন্ডার:</b> তারিখ ও সময় দিয়ে রিমাইন্ডার সেট করুন।</li><li><b>ওয়ালেট:</b> দৈনন্দিন আয়-খরচ লিখলে ব্যালেন্স অটোমেটিক হিসাব হবে।</li></ul>",
          checklist =
            listOf(
              ChecklistItem(text = "প্রথম নোট তৈরি করা", done = true),
              ChecklistItem(text = "দৈনন্দিন কাজের তালিকা লেখা", done = false),
            ),
          color = NoteColor.YELLOW,
          tags = listOf("নির্দেশিকা", "শুরু"),
          pinned = true,
          archived = false,
          trashed = false,
          updatedAtIso = NotesJsonCodec.nowIso(nowMs),
          updatedAtEpochMs = nowMs,
        )
      noteDao.upsertNote(welcomeNote.toEntity())
    }
    if (!alreadySeeded) {
      preferencesRepository.markWelcomeSeeded()
    }
  }

  // Notes
  suspend fun getNoteById(id: String): Note? = noteDao.getNoteById(id)?.toDomain()

  suspend fun upsertNote(note: Note) = noteDao.upsertNote(note.toEntity())

  suspend fun deleteNoteForever(id: String) = noteDao.deleteNoteById(id)

  // Contacts
  suspend fun getContactById(id: String): ContactEntry? = contactDao.getById(id)?.toDomain()

  suspend fun upsertContact(contact: ContactEntry) = contactDao.upsert(contact.toEntity())

  suspend fun deleteContact(id: String) = contactDao.deleteById(id)

  // Reminders
  suspend fun getReminderById(id: String): ReminderEntry? = reminderDao.getById(id)?.toDomain()

  suspend fun upsertReminder(reminder: ReminderEntry) = reminderDao.upsert(reminder.toEntity())

  suspend fun deleteReminder(id: String) = reminderDao.deleteById(id)

  // Wallet Transactions
  suspend fun getTransactionById(id: String): WalletTransaction? =
    transactionDao.getById(id)?.toDomain()

  suspend fun upsertTransaction(transaction: WalletTransaction) =
    transactionDao.upsert(transaction.toEntity())

  suspend fun deleteTransaction(id: String) = transactionDao.deleteById(id)

  // Unified Backup
  suspend fun exportAllAsJson(): String {
    val notes = allNotes.first()
    val contacts = allContacts.first()
    val reminders = allReminders.first()
    val transactions = allTransactions.first()
    return UnifiedBackupCodec.exportUnifiedJson(notes, contacts, reminders, transactions)
  }

  suspend fun importBackupJson(rawJson: String): Int {
    val payload = UnifiedBackupCodec.importUnifiedJson(rawJson)
    noteDao.replaceAll(payload.notes.map { it.toEntity() })
    if (!payload.isLegacyNotesOnly) {
      contactDao.replaceAll(payload.contacts.map { it.toEntity() })
      reminderDao.replaceAll(payload.reminders.map { it.toEntity() })
      transactionDao.replaceAll(payload.transactions.map { it.toEntity() })
    }
    preferencesRepository.markWelcomeSeeded()
    return payload.notes.size + payload.contacts.size + payload.reminders.size + payload.transactions.size
  }

  suspend fun setDarkTheme(isDark: Boolean) = preferencesRepository.setDarkTheme(isDark)

  suspend fun setListView(isList: Boolean) = preferencesRepository.setListView(isList)
}
