package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "notes")
data class NoteEntity(
  @PrimaryKey val id: String,
  val title: String,
  val bodyHtml: String,
  val checklistJson: String,
  val colorKey: String,
  val tagsJson: String,
  val pinned: Boolean,
  val archived: Boolean,
  val trashed: Boolean,
  val updatedAtIso: String,
  val updatedAtEpochMs: Long,
)

object NotesJsonCodec {

  private fun isoFormat(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }

  fun nowIso(epochMs: Long = System.currentTimeMillis()): String =
    isoFormat().format(Date(epochMs))

  fun parseIsoToEpochMs(iso: String?): Long {
    if (iso.isNullOrBlank()) return System.currentTimeMillis()
    val patterns = listOf(
      "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
      "yyyy-MM-dd'T'HH:mm:ss'Z'",
      "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
      "yyyy-MM-dd'T'HH:mm:ssXXX",
    )
    for (pattern in patterns) {
      try {
        val sdf = SimpleDateFormat(pattern, Locale.US).apply {
          timeZone = TimeZone.getTimeZone("UTC")
        }
        val parsed = sdf.parse(iso)
        if (parsed != null) return parsed.time
      } catch (_: Exception) {
      }
    }
    return System.currentTimeMillis()
  }

  fun checklistToJson(list: List<ChecklistItem>): String {
    val array = JSONArray()
    list.forEach { item ->
      val obj = JSONObject()
      obj.put("text", item.text)
      obj.put("done", item.done)
      array.put(obj)
    }
    return array.toString()
  }

  fun checklistFromJson(json: String?): List<ChecklistItem> {
    if (json.isNullOrBlank()) return emptyList()
    return try {
      val array = JSONArray(json)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          add(
            ChecklistItem(
              text = obj.optString("text", ""),
              done = obj.optBoolean("done", false),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun tagsToJson(tags: List<String>): String {
    val array = JSONArray()
    tags.forEach { array.put(it) }
    return array.toString()
  }

  fun tagsFromJson(json: String?): List<String> {
    if (json.isNullOrBlank()) return emptyList()
    return try {
      val array = JSONArray(json)
      buildList {
        for (i in 0 until array.length()) {
          val value = array.optString(i, "").trim()
          if (value.isNotEmpty()) add(value)
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun exportBackupJson(notes: List<Note>): String {
    val array = JSONArray()
    notes.forEach { note ->
      val obj = JSONObject()
      obj.put("id", note.id)
      obj.put("title", note.title)
      obj.put("body", note.bodyHtml)
      val checklistArray = JSONArray()
      note.checklist.forEach { item ->
        checklistArray.put(
          JSONObject().apply {
            put("text", item.text)
            put("done", item.done)
          }
        )
      }
      obj.put("checklist", checklistArray)
      obj.put("color", note.color.key)
      val tagsArray = JSONArray()
      note.tags.forEach { tagsArray.put(it) }
      obj.put("tags", tagsArray)
      obj.put("pinned", note.pinned)
      obj.put("archived", note.archived)
      obj.put("trashed", note.trashed)
      obj.put("updatedAt", note.updatedAtIso)
      array.put(obj)
    }
    return array.toString(2)
  }

  fun importBackupJson(rawJson: String): List<Note> {
    val array = JSONArray(rawJson)
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val id = obj.optString("id", "").ifBlank { "note-${System.currentTimeMillis()}-$i" }
        val title = obj.optString("title", "")
        val bodyHtml = obj.optString("body", "")
        val checklistJson = obj.optJSONArray("checklist")?.toString() ?: "[]"
        val tagsJson = obj.optJSONArray("tags")?.toString() ?: "[]"
        val color = NoteColor.fromKey(obj.optString("color", NoteColor.DEFAULT.key))
        val updatedAtIso = obj.optString("updatedAt", "").ifBlank { nowIso() }
        val epochMs = parseIsoToEpochMs(updatedAtIso)
        add(
          Note(
            id = id,
            title = title,
            bodyHtml = bodyHtml,
            checklist = checklistFromJson(checklistJson),
            color = color,
            tags = tagsFromJson(tagsJson),
            pinned = obj.optBoolean("pinned", false),
            archived = obj.optBoolean("archived", false),
            trashed = obj.optBoolean("trashed", false),
            updatedAtIso = updatedAtIso,
            updatedAtEpochMs = epochMs,
          )
        )
      }
    }
  }
}

fun NoteEntity.toDomain(): Note =
  Note(
    id = id,
    title = title,
    bodyHtml = bodyHtml,
    checklist = NotesJsonCodec.checklistFromJson(checklistJson),
    color = NoteColor.fromKey(colorKey),
    tags = NotesJsonCodec.tagsFromJson(tagsJson),
    pinned = pinned,
    archived = archived,
    trashed = trashed,
    updatedAtIso = updatedAtIso,
    updatedAtEpochMs = updatedAtEpochMs,
  )

fun Note.toEntity(): NoteEntity =
  NoteEntity(
    id = id,
    title = title,
    bodyHtml = bodyHtml,
    checklistJson = NotesJsonCodec.checklistToJson(checklist),
    colorKey = color.key,
    tagsJson = NotesJsonCodec.tagsToJson(tags),
    pinned = pinned,
    archived = archived,
    trashed = trashed,
    updatedAtIso = updatedAtIso,
    updatedAtEpochMs = updatedAtEpochMs,
  )
