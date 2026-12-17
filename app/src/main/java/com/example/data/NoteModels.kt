package com.example.data

enum class NoteColor(val key: String) {
  DEFAULT("note-default"),
  YELLOW("note-yellow"),
  GREEN("note-green"),
  BLUE("note-blue"),
  PURPLE("note-purple"),
  PINK("note-pink");

  companion object {
    fun fromKey(key: String?): NoteColor =
      entries.firstOrNull { it.key == key } ?: DEFAULT
  }
}

data class ChecklistItem(
  val text: String,
  val done: Boolean = false,
)

enum class NoteFilter {
  ALL,
  PINNED,
  ARCHIVE,
  TRASH,
  TAG,
}

data class Note(
  val id: String,
  val title: String,
  val bodyHtml: String,
  val checklist: List<ChecklistItem>,
  val color: NoteColor,
  val tags: List<String>,
  val pinned: Boolean,
  val archived: Boolean,
  val trashed: Boolean,
  val updatedAtIso: String,
  val updatedAtEpochMs: Long,
)
