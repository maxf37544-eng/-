package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class UnifiedBackupPayload(
  val notes: List<Note>,
  val contacts: List<ContactEntry>,
  val reminders: List<ReminderEntry>,
  val transactions: List<WalletTransaction>,
  val isLegacyNotesOnly: Boolean = false,
)

object UnifiedBackupCodec {

  fun exportUnifiedJson(
    notes: List<Note>,
    contacts: List<ContactEntry>,
    reminders: List<ReminderEntry>,
    transactions: List<WalletTransaction>,
  ): String {
    val root = JSONObject()
    root.put("version", 2)
    root.put("exportedAt", NotesJsonCodec.nowIso())
    root.put("notes", JSONArray(NotesJsonCodec.exportBackupJson(notes)))

    val contactsArray = JSONArray()
    contacts.forEach { c ->
      contactsArray.put(
        JSONObject().apply {
          put("id", c.id)
          put("name", c.name)
          put("phoneNumber", c.phoneNumber)
          put("identity", c.identity)
          put("note", c.note)
          put("favorite", c.favorite)
          put("updatedAtEpochMs", c.updatedAtEpochMs)
        }
      )
    }
    root.put("contacts", contactsArray)

    val remindersArray = JSONArray()
    reminders.forEach { r ->
      remindersArray.put(
        JSONObject().apply {
          put("id", r.id)
          put("title", r.title)
          put("details", r.details)
          put("triggerAtEpochMs", r.triggerAtEpochMs)
          put("repeat", r.repeat.key)
          put("completed", r.completed)
          put("updatedAtEpochMs", r.updatedAtEpochMs)
        }
      )
    }
    root.put("reminders", remindersArray)

    val txArray = JSONArray()
    transactions.forEach { tx ->
      txArray.put(
        JSONObject().apply {
          put("id", tx.id)
          put("type", tx.type.key)
          put("amount", tx.amount)
          put("category", tx.category)
          put("description", tx.description)
          put("timestampEpochMs", tx.timestampEpochMs)
        }
      )
    }
    root.put("transactions", txArray)

    return root.toString(2)
  }

  fun importUnifiedJson(rawJson: String): UnifiedBackupPayload {
    val trimmed = rawJson.trim()
    if (trimmed.startsWith("[")) {
      return UnifiedBackupPayload(
        notes = NotesJsonCodec.importBackupJson(trimmed),
        contacts = emptyList(),
        reminders = emptyList(),
        transactions = emptyList(),
        isLegacyNotesOnly = true,
      )
    }

    val root = JSONObject(trimmed)
    val notesJson = root.optJSONArray("notes")?.toString() ?: "[]"
    val notes = NotesJsonCodec.importBackupJson(notesJson)

    val contacts = buildList {
      val arr = root.optJSONArray("contacts") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        add(
          ContactEntry(
            id = obj.optString("id", "contact-$i"),
            name = obj.optString("name", ""),
            phoneNumber = obj.optString("phoneNumber", ""),
            identity = obj.optString("identity", ""),
            note = obj.optString("note", ""),
            favorite = obj.optBoolean("favorite", false),
            updatedAtEpochMs = obj.optLong("updatedAtEpochMs", System.currentTimeMillis()),
          )
        )
      }
    }

    val reminders = buildList {
      val arr = root.optJSONArray("reminders") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        add(
          ReminderEntry(
            id = obj.optString("id", "rem-$i"),
            title = obj.optString("title", ""),
            details = obj.optString("details", ""),
            triggerAtEpochMs = obj.optLong("triggerAtEpochMs", System.currentTimeMillis()),
            repeat = ReminderRepeat.fromKey(obj.optString("repeat", "once")),
            completed = obj.optBoolean("completed", false),
            updatedAtEpochMs = obj.optLong("updatedAtEpochMs", System.currentTimeMillis()),
          )
        )
      }
    }

    val transactions = buildList {
      val arr = root.optJSONArray("transactions") ?: JSONArray()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        add(
          WalletTransaction(
            id = obj.optString("id", "tx-$i"),
            type = TransactionType.fromKey(obj.optString("type", "expense")),
            amount = obj.optDouble("amount", 0.0),
            category = obj.optString("category", "অন্যান্য"),
            description = obj.optString("description", ""),
            timestampEpochMs = obj.optLong("timestampEpochMs", System.currentTimeMillis()),
          )
        )
      }
    }

    return UnifiedBackupPayload(
      notes = notes,
      contacts = contacts,
      reminders = reminders,
      transactions = transactions,
      isLegacyNotesOnly = false,
    )
  }
}
