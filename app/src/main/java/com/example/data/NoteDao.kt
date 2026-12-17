package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
  @Query("SELECT * FROM notes ORDER BY updatedAtEpochMs DESC")
  fun observeAllNotes(): Flow<List<NoteEntity>>

  @Query("SELECT COUNT(*) FROM notes")
  suspend fun getNoteCount(): Int

  @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
  suspend fun getNoteById(id: String): NoteEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertNote(note: NoteEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(notes: List<NoteEntity>)

  @Query("DELETE FROM notes WHERE id = :id")
  suspend fun deleteNoteById(id: String)

  @Query("DELETE FROM notes")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(notes: List<NoteEntity>) {
    deleteAll()
    upsertAll(notes)
  }
}
