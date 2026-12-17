package com.example.ui

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ChecklistItem
import com.example.data.Note
import com.example.data.NoteColor
import com.example.data.NoteFilter
import com.example.data.NotesJsonCodec
import com.example.data.NotesRepository
import com.example.data.UserPreferences
import com.example.util.EditorStyleFlags
import com.example.util.NoteExportHelper
import com.example.util.RichTextEditorHelper
import com.example.util.RichTextHtmlConverter
import com.example.util.StyleKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotesUiState(
  val filter: NoteFilter = NoteFilter.ALL,
  val selectedTag: String? = null,
  val searchQuery: String = "",
  val isDarkTheme: Boolean = false,
  val isListView: Boolean = false,
  val countAll: Int = 0,
  val countPinned: Int = 0,
  val countArchive: Int = 0,
  val countTrash: Int = 0,
  val tagCounts: List<Pair<String, Int>> = emptyList(),
  val pinnedNotes: List<Note> = emptyList(),
  val regularNotes: List<Note> = emptyList(),
  val pendingPermanentDeleteId: String? = null,
)

data class NoteEditorState(
  val editingId: String? = null,
  val title: String = "",
  val bodyField: TextFieldValue = TextFieldValue(""),
  val styleFlags: EditorStyleFlags = EditorStyleFlags(),
  val checklist: List<ChecklistItem> = emptyList(),
  val color: NoteColor = NoteColor.DEFAULT,
  val tagsText: String = "",
  val pinned: Boolean = false,
  val archived: Boolean = false,
  val trashed: Boolean = false,
)

class NotesViewModel(
  private val repository: NotesRepository,
) : ViewModel() {

  private val filterState = MutableStateFlow(NoteFilter.ALL)
  private val selectedTagState = MutableStateFlow<String?>(null)
  private val searchQueryState = MutableStateFlow("")
  private val pendingDeleteIdState = MutableStateFlow<String?>(null)

  private val _editorState = MutableStateFlow<NoteEditorState?>(null)
  val editorState: StateFlow<NoteEditorState?> = _editorState.asStateFlow()

  private data class QueryParams(
    val filter: NoteFilter,
    val tag: String?,
    val query: String,
    val pendingDeleteId: String?,
  )

  private val queryParamsFlow =
    combine(filterState, selectedTagState, searchQueryState, pendingDeleteIdState) {
      filter,
      tag,
      query,
      pendingDelete ->
      QueryParams(filter, tag, query, pendingDelete)
    }

  val uiState: StateFlow<NotesUiState> =
    combine(repository.allNotes, repository.preferences, queryParamsFlow) {
        notes: List<Note>,
        prefs: UserPreferences,
        params: QueryParams,
      ->
      val activeNotes = notes.filter { !it.archived && !it.trashed }
      val archivedNotes = notes.filter { it.archived && !it.trashed }
      val trashedNotes = notes.filter { it.trashed }

      val tagCountMap = linkedMapOf<String, Int>()
      activeNotes.forEach { note ->
        note.tags.forEach { tag ->
          tagCountMap[tag] = (tagCountMap[tag] ?: 0) + 1
        }
      }

      val filteredByTab =
        when (params.filter) {
          NoteFilter.ALL -> activeNotes
          NoteFilter.PINNED -> activeNotes.filter { it.pinned }
          NoteFilter.ARCHIVE -> archivedNotes
          NoteFilter.TRASH -> trashedNotes
          NoteFilter.TAG -> {
            val tag = params.tag
            if (tag == null) activeNotes else activeNotes.filter { tag in it.tags }
          }
        }

      val q = params.query.trim().lowercase()
      val searched =
        if (q.isEmpty()) {
          filteredByTab
        } else {
          filteredByTab.filter { note ->
            val plainBody = RichTextHtmlConverter.htmlToPlainText(note.bodyHtml).lowercase()
            val checksText = note.checklist.joinToString(" ") { it.text.lowercase() }
            val tagsText = note.tags.joinToString(" ").lowercase()
            note.title.lowercase().contains(q) ||
              plainBody.contains(q) ||
              checksText.contains(q) ||
              tagsText.contains(q)
          }
        }

      val (pinnedList, regularList) =
        if (params.filter == NoteFilter.ALL) {
          searched.filter { it.pinned } to searched.filter { !it.pinned }
        } else {
          emptyList<Note>() to searched
        }

      NotesUiState(
        filter = params.filter,
        selectedTag = params.tag,
        searchQuery = params.query,
        isDarkTheme = prefs.isDarkTheme,
        isListView = prefs.isListView,
        countAll = activeNotes.size,
        countPinned = activeNotes.count { it.pinned },
        countArchive = archivedNotes.size,
        countTrash = trashedNotes.size,
        tagCounts = tagCountMap.entries.map { it.key to it.value },
        pinnedNotes = pinnedList,
        regularNotes = regularList,
        pendingPermanentDeleteId = params.pendingDeleteId,
      )
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = NotesUiState(),
    )

  init {
    viewModelScope.launch {
      repository.ensureWelcomeNoteSeeded()
    }
  }

  fun setFilter(filter: NoteFilter) {
    filterState.value = filter
    selectedTagState.value = null
  }

  fun setTagFilter(tag: String) {
    filterState.value = NoteFilter.TAG
    selectedTagState.value = tag
  }

  fun updateSearchQuery(query: String) {
    searchQueryState.value = query
  }

  fun toggleTheme() {
    val next = !uiState.value.isDarkTheme
    viewModelScope.launch { repository.setDarkTheme(next) }
  }

  fun toggleViewMode() {
    val next = !uiState.value.isListView
    viewModelScope.launch { repository.setListView(next) }
  }

  fun togglePinNote(noteId: String) {
    viewModelScope.launch {
      val note = repository.getNoteById(noteId) ?: return@launch
      repository.upsertNote(note.copy(pinned = !note.pinned))
    }
  }

  fun trashNote(noteId: String) {
    viewModelScope.launch {
      val note = repository.getNoteById(noteId) ?: return@launch
      repository.upsertNote(note.copy(trashed = true, pinned = false))
    }
  }

  fun restoreNote(noteId: String) {
    viewModelScope.launch {
      val note = repository.getNoteById(noteId) ?: return@launch
      repository.upsertNote(note.copy(trashed = false))
    }
  }

  fun requestPermanentDelete(noteId: String) {
    pendingDeleteIdState.value = noteId
  }

  fun dismissPermanentDelete() {
    pendingDeleteIdState.value = null
  }

  fun confirmPermanentDelete() {
    val id = pendingDeleteIdState.value ?: return
    pendingDeleteIdState.value = null
    viewModelScope.launch { repository.deleteNoteForever(id) }
  }

  fun openNewNote() {
    _editorState.value = NoteEditorState()
  }

  fun openNote(note: Note) {
    val annotated = RichTextHtmlConverter.htmlToAnnotatedString(note.bodyHtml)
    _editorState.value =
      NoteEditorState(
        editingId = note.id,
        title = note.title,
        bodyField = TextFieldValue(annotated, TextRange(annotated.length)),
        styleFlags = EditorStyleFlags(),
        checklist = note.checklist,
        color = note.color,
        tagsText = note.tags.joinToString(", "),
        pinned = note.pinned,
        archived = note.archived,
        trashed = note.trashed,
      )
  }

  fun closeEditor() {
    _editorState.value = null
  }

  fun updateEditorTitle(title: String) {
    _editorState.update { it?.copy(title = title) }
  }

  fun updateEditorBody(newValue: TextFieldValue) {
    _editorState.update { current ->
      if (current == null) return@update null
      val (updatedField, updatedFlags) =
        RichTextEditorHelper.applyTypingAndListContinuation(
          oldValue = current.bodyField,
          newValue = newValue,
          activeFlags = current.styleFlags,
        )
      current.copy(bodyField = updatedField, styleFlags = updatedFlags)
    }
  }

  fun toggleEditorStyle(kind: StyleKind) {
    _editorState.update { current ->
      if (current == null) return@update null
      val (updatedField, updatedFlags) =
        RichTextEditorHelper.toggleStyleOnSelection(
          value = current.bodyField,
          styleKind = kind,
          currentFlags = current.styleFlags,
        )
      current.copy(bodyField = updatedField, styleFlags = updatedFlags)
    }
  }

  fun toggleEditorList(ordered: Boolean) {
    _editorState.update { current ->
      if (current == null) return@update null
      val updatedField = RichTextEditorHelper.toggleLinePrefix(current.bodyField, ordered = ordered)
      current.copy(bodyField = updatedField)
    }
  }

  fun updateEditorTags(tagsText: String) {
    _editorState.update { it?.copy(tagsText = tagsText) }
  }

  fun selectEditorColor(color: NoteColor) {
    _editorState.update { it?.copy(color = color) }
  }

  fun toggleEditorPin() {
    _editorState.update { it?.copy(pinned = !it.pinned) }
  }

  fun addChecklistItem() {
    _editorState.update { current ->
      current?.copy(checklist = current.checklist + ChecklistItem(text = "", done = false))
    }
  }

  fun toggleChecklistItem(index: Int, done: Boolean) {
    _editorState.update { current ->
      if (current == null || index !in current.checklist.indices) return@update current
      val updated = current.checklist.toMutableList()
      updated[index] = updated[index].copy(done = done)
      current.copy(checklist = updated)
    }
  }

  fun updateChecklistItemText(index: Int, text: String) {
    _editorState.update { current ->
      if (current == null || index !in current.checklist.indices) return@update current
      val updated = current.checklist.toMutableList()
      updated[index] = updated[index].copy(text = text)
      current.copy(checklist = updated)
    }
  }

  fun removeChecklistItem(index: Int) {
    _editorState.update { current ->
      if (current == null || index !in current.checklist.indices) return@update current
      val updated = current.checklist.toMutableList()
      updated.removeAt(index)
      current.copy(checklist = updated)
    }
  }

  fun saveEditorNote() {
    val current = _editorState.value ?: return
    val cleanTitle = current.title.trim()
    val bodyHtml = RichTextHtmlConverter.annotatedStringToHtml(current.bodyField.annotatedString).trim()
    val cleanChecklist = current.checklist.filter { it.text.isNotBlank() }
    val cleanTags = NoteExportHelper.parseTagsCsv(current.tagsText)

    if (cleanTitle.isEmpty() && bodyHtml.isEmpty() && cleanChecklist.isEmpty()) {
      _editorState.value = null
      return
    }

    viewModelScope.launch {
      val nowMs = System.currentTimeMillis()
      val existing = current.editingId?.let { repository.getNoteById(it) }
      val note =
        Note(
          id = existing?.id ?: "note-$nowMs",
          title = cleanTitle,
          bodyHtml = bodyHtml,
          checklist = cleanChecklist,
          color = current.color,
          tags = cleanTags,
          pinned = current.pinned,
          archived = existing?.archived ?: current.archived,
          trashed = existing?.trashed ?: current.trashed,
          updatedAtIso = NotesJsonCodec.nowIso(nowMs),
          updatedAtEpochMs = nowMs,
        )
      repository.upsertNote(note)
      _editorState.value = null
    }
  }

  fun toggleEditorArchive() {
    val current = _editorState.value ?: return
    val id = current.editingId ?: return
    viewModelScope.launch {
      val existing = repository.getNoteById(id) ?: return@launch
      repository.upsertNote(
        existing.copy(
          archived = !existing.archived,
          pinned = false,
        )
      )
      _editorState.value = null
    }
  }

  fun trashEditorNote() {
    val current = _editorState.value ?: return
    val id = current.editingId ?: return
    viewModelScope.launch {
      val existing = repository.getNoteById(id) ?: return@launch
      repository.upsertNote(existing.copy(trashed = true, pinned = false))
      _editorState.value = null
    }
  }

  fun restoreEditorNote() {
    val current = _editorState.value ?: return
    val id = current.editingId ?: return
    viewModelScope.launch {
      val existing = repository.getNoteById(id) ?: return@launch
      repository.upsertNote(existing.copy(trashed = false))
      _editorState.value = null
    }
  }

  fun buildEditorTxt(): String {
    val current = _editorState.value ?: return ""
    val bodyHtml = RichTextHtmlConverter.annotatedStringToHtml(current.bodyField.annotatedString)
    return NoteExportHelper.buildTxtContent(current.title, bodyHtml, current.checklist)
  }

  fun buildEditorHtml(): String {
    val current = _editorState.value ?: return ""
    val bodyHtml = RichTextHtmlConverter.annotatedStringToHtml(current.bodyField.annotatedString)
    val tags = NoteExportHelper.parseTagsCsv(current.tagsText)
    return NoteExportHelper.buildHtmlDocument(current.title, bodyHtml, current.checklist, tags)
  }

  suspend fun exportAllNotesJson(): String = repository.exportAllAsJson()

  suspend fun importBackupJson(rawJson: String): Result<Int> =
    runCatching { repository.importBackupJson(rawJson) }

  class Factory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return NotesViewModel(repository) as T
    }
  }
}
