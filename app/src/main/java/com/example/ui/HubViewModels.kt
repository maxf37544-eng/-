package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ContactEntry
import com.example.data.NotesRepository
import com.example.data.ReminderEntry
import com.example.data.ReminderRepeat
import com.example.data.TransactionType
import com.example.data.WalletCategories
import com.example.data.WalletTransaction
import com.example.util.WalletCalculator
import com.example.util.WalletSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------- CONTACTS VIEW MODEL ----------------

data class ContactsUiState(
  val contacts: List<ContactEntry> = emptyList(),
  val searchQuery: String = "",
  val favoritesOnly: Boolean = false,
  val totalCount: Int = 0,
  val favoriteCount: Int = 0,
)

data class ContactEditorState(
  val editingId: String? = null,
  val name: String = "",
  val phoneNumber: String = "",
  val identity: String = "",
  val note: String = "",
  val favorite: Boolean = false,
)

class ContactsViewModel(
  private val repository: NotesRepository,
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val favoritesOnly = MutableStateFlow(false)
  private val _editorState = MutableStateFlow<ContactEditorState?>(null)
  val editorState: StateFlow<ContactEditorState?> = _editorState.asStateFlow()

  val uiState: StateFlow<ContactsUiState> =
    combine(repository.allContacts, searchQuery, favoritesOnly) { all, query, favOnly ->
      val q = query.trim().lowercase()
      val filtered =
        all.filter { contact ->
          val matchesFav = !favOnly || contact.favorite
          val matchesQuery =
            q.isEmpty() ||
              contact.name.lowercase().contains(q) ||
              contact.phoneNumber.lowercase().contains(q) ||
              contact.identity.lowercase().contains(q) ||
              contact.note.lowercase().contains(q)
          matchesFav && matchesQuery
        }
      ContactsUiState(
        contacts = filtered,
        searchQuery = query,
        favoritesOnly = favOnly,
        totalCount = all.size,
        favoriteCount = all.count { it.favorite },
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ContactsUiState(),
    )

  fun updateSearch(query: String) {
    searchQuery.value = query
  }

  fun toggleFavoritesOnly() {
    favoritesOnly.value = !favoritesOnly.value
  }

  fun openNewContact() {
    _editorState.value = ContactEditorState()
  }

  fun openEditContact(contact: ContactEntry) {
    _editorState.value =
      ContactEditorState(
        editingId = contact.id,
        name = contact.name,
        phoneNumber = contact.phoneNumber,
        identity = contact.identity,
        note = contact.note,
        favorite = contact.favorite,
      )
  }

  fun closeEditor() {
    _editorState.value = null
  }

  fun updateEditor(transform: (ContactEditorState) -> ContactEditorState) {
    _editorState.update { it?.let(transform) }
  }

  fun saveContact() {
    val current = _editorState.value ?: return
    val name = current.name.trim()
    val phone = current.phoneNumber.trim()
    if (name.isEmpty() && phone.isEmpty()) {
      _editorState.value = null
      return
    }
    viewModelScope.launch {
      val now = System.currentTimeMillis()
      val entry =
        ContactEntry(
          id = current.editingId ?: "contact-$now",
          name = name.ifBlank { phone },
          phoneNumber = phone,
          identity = current.identity.trim(),
          note = current.note.trim(),
          favorite = current.favorite,
          updatedAtEpochMs = now,
        )
      repository.upsertContact(entry)
      _editorState.value = null
    }
  }

  fun toggleFavorite(contact: ContactEntry) {
    viewModelScope.launch {
      repository.upsertContact(contact.copy(favorite = !contact.favorite))
    }
  }

  fun deleteContact(id: String) {
    viewModelScope.launch {
      repository.deleteContact(id)
      if (_editorState.value?.editingId == id) {
        _editorState.value = null
      }
    }
  }

  class Factory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      ContactsViewModel(repository) as T
  }
}

// ---------------- REMINDERS VIEW MODEL ----------------

data class RemindersUiState(
  val upcomingReminders: List<ReminderEntry> = emptyList(),
  val completedReminders: List<ReminderEntry> = emptyList(),
  val upcomingCount: Int = 0,
  val completedCount: Int = 0,
)

data class ReminderEditorState(
  val editingId: String? = null,
  val title: String = "",
  val details: String = "",
  val triggerAtEpochMs: Long = System.currentTimeMillis() + 3600_000L,
  val repeat: ReminderRepeat = ReminderRepeat.ONCE,
  val completed: Boolean = false,
)

class RemindersViewModel(
  private val repository: NotesRepository,
) : ViewModel() {

  private val _editorState = MutableStateFlow<ReminderEditorState?>(null)
  val editorState: StateFlow<ReminderEditorState?> = _editorState.asStateFlow()

  val uiState: StateFlow<RemindersUiState> =
    repository.allReminders
      .combine(MutableStateFlow(Unit)) { all, _ ->
        val upcoming = all.filter { !it.completed }.sortedBy { it.triggerAtEpochMs }
        val completed = all.filter { it.completed }.sortedByDescending { it.updatedAtEpochMs }
        RemindersUiState(
          upcomingReminders = upcoming,
          completedReminders = completed,
          upcomingCount = upcoming.size,
          completedCount = completed.size,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RemindersUiState(),
      )

  fun openNewReminder() {
    _editorState.value =
      ReminderEditorState(triggerAtEpochMs = System.currentTimeMillis() + 3600_000L)
  }

  fun openEditReminder(reminder: ReminderEntry) {
    _editorState.value =
      ReminderEditorState(
        editingId = reminder.id,
        title = reminder.title,
        details = reminder.details,
        triggerAtEpochMs = reminder.triggerAtEpochMs,
        repeat = reminder.repeat,
        completed = reminder.completed,
      )
  }

  fun closeEditor() {
    _editorState.value = null
  }

  fun updateEditor(transform: (ReminderEditorState) -> ReminderEditorState) {
    _editorState.update { it?.let(transform) }
  }

  fun saveReminder(onSaved: (ReminderEntry) -> Unit) {
    val current = _editorState.value ?: return
    val cleanTitle = current.title.trim()
    if (cleanTitle.isEmpty()) {
      _editorState.value = null
      return
    }
    val now = System.currentTimeMillis()
    val entry =
      ReminderEntry(
        id = current.editingId ?: "rem-$now",
        title = cleanTitle,
        details = current.details.trim(),
        triggerAtEpochMs = current.triggerAtEpochMs,
        repeat = current.repeat,
        completed = current.completed,
        updatedAtEpochMs = now,
      )
    viewModelScope.launch {
      repository.upsertReminder(entry)
      _editorState.value = null
      onSaved(entry)
    }
  }

  fun toggleCompleted(reminder: ReminderEntry, onUpdated: (ReminderEntry) -> Unit) {
    val updated =
      reminder.copy(
        completed = !reminder.completed,
        updatedAtEpochMs = System.currentTimeMillis(),
      )
    viewModelScope.launch {
      repository.upsertReminder(updated)
      onUpdated(updated)
    }
  }

  fun deleteReminder(id: String, onDeleted: (String) -> Unit) {
    viewModelScope.launch {
      repository.deleteReminder(id)
      if (_editorState.value?.editingId == id) {
        _editorState.value = null
      }
      onDeleted(id)
    }
  }

  class Factory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      RemindersViewModel(repository) as T
  }
}

// ---------------- WALLET / ACCOUNTS VIEW MODEL ----------------

enum class WalletPeriodFilter {
  ALL,
  TODAY,
  THIS_MONTH,
}

enum class WalletTypeFilter {
  ALL,
  INCOME,
  EXPENSE,
}

data class WalletUiState(
  val summary: WalletSummary = WalletSummary(),
  val transactions: List<WalletTransaction> = emptyList(),
  val periodFilter: WalletPeriodFilter = WalletPeriodFilter.ALL,
  val typeFilter: WalletTypeFilter = WalletTypeFilter.ALL,
  val searchQuery: String = "",
)

data class WalletEditorState(
  val editingId: String? = null,
  val type: TransactionType = TransactionType.EXPENSE,
  val amountText: String = "",
  val category: String = WalletCategories.expenseCategories.first(),
  val description: String = "",
  val timestampEpochMs: Long = System.currentTimeMillis(),
)

class WalletViewModel(
  private val repository: NotesRepository,
) : ViewModel() {

  private val periodFilter = MutableStateFlow(WalletPeriodFilter.ALL)
  private val typeFilter = MutableStateFlow(WalletTypeFilter.ALL)
  private val searchQuery = MutableStateFlow("")
  private val _editorState = MutableStateFlow<WalletEditorState?>(null)
  val editorState: StateFlow<WalletEditorState?> = _editorState.asStateFlow()

  val uiState: StateFlow<WalletUiState> =
    combine(repository.allTransactions, periodFilter, typeFilter, searchQuery) {
        all,
        period,
        tFilter,
        query,
      ->
      val now = System.currentTimeMillis()
      val summary = WalletCalculator.computeSummary(all, now)
      val q = query.trim().lowercase()

      val filtered =
        all.filter { tx ->
          val matchesPeriod =
            when (period) {
              WalletPeriodFilter.ALL -> true
              WalletPeriodFilter.TODAY -> WalletCalculator.isSameDay(tx.timestampEpochMs, now)
              WalletPeriodFilter.THIS_MONTH -> WalletCalculator.isSameMonth(tx.timestampEpochMs, now)
            }
          val matchesType =
            when (tFilter) {
              WalletTypeFilter.ALL -> true
              WalletTypeFilter.INCOME -> tx.type == TransactionType.INCOME
              WalletTypeFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
            }
          val matchesQuery =
            q.isEmpty() ||
              tx.category.lowercase().contains(q) ||
              tx.description.lowercase().contains(q)
          matchesPeriod && matchesType && matchesQuery
        }

      WalletUiState(
        summary = summary,
        transactions = filtered,
        periodFilter = period,
        typeFilter = tFilter,
        searchQuery = query,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = WalletUiState(),
    )

  fun setPeriodFilter(filter: WalletPeriodFilter) {
    periodFilter.value = filter
  }

  fun setTypeFilter(filter: WalletTypeFilter) {
    typeFilter.value = filter
  }

  fun updateSearch(query: String) {
    searchQuery.value = query
  }

  fun openNewTransaction(type: TransactionType) {
    val defaultCat =
      if (type == TransactionType.INCOME) WalletCategories.incomeCategories.first()
      else WalletCategories.expenseCategories.first()
    _editorState.value =
      WalletEditorState(
        type = type,
        category = defaultCat,
        timestampEpochMs = System.currentTimeMillis(),
      )
  }

  fun openEditTransaction(tx: WalletTransaction) {
    _editorState.value =
      WalletEditorState(
        editingId = tx.id,
        type = tx.type,
        amountText =
          if (tx.amount % 1.0 == 0.0) tx.amount.toLong().toString() else tx.amount.toString(),
        category = tx.category,
        description = tx.description,
        timestampEpochMs = tx.timestampEpochMs,
      )
  }

  fun closeEditor() {
    _editorState.value = null
  }

  fun updateEditor(transform: (WalletEditorState) -> WalletEditorState) {
    _editorState.update { it?.let(transform) }
  }

  fun switchEditorType(type: TransactionType) {
    _editorState.update { current ->
      if (current == null) return@update null
      val validCats =
        if (type == TransactionType.INCOME) WalletCategories.incomeCategories
        else WalletCategories.expenseCategories
      val nextCat = if (current.category in validCats) current.category else validCats.first()
      current.copy(type = type, category = nextCat)
    }
  }

  fun saveTransaction() {
    val current = _editorState.value ?: return
    val parsedAmount = current.amountText.trim().toDoubleOrNull()
    if (parsedAmount == null || parsedAmount <= 0.0) {
      return
    }
    val now = System.currentTimeMillis()
    val tx =
      WalletTransaction(
        id = current.editingId ?: "tx-$now",
        type = current.type,
        amount = parsedAmount,
        category = current.category.ifBlank { "অন্যান্য" },
        description = current.description.trim(),
        timestampEpochMs = current.timestampEpochMs,
      )
    viewModelScope.launch {
      repository.upsertTransaction(tx)
      _editorState.value = null
    }
  }

  fun deleteTransaction(id: String) {
    viewModelScope.launch {
      repository.deleteTransaction(id)
      if (_editorState.value?.editingId == id) {
        _editorState.value = null
      }
    }
  }

  class Factory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      WalletViewModel(repository) as T
  }
}
