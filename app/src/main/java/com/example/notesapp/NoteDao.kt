package com.example.notesapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface NoteDao {

    @Insert
    suspend fun insertNote(note: Note)

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("SELECT * FROM notes ORDER BY id DESC")
    suspend fun getAllNotes(): List<Note>

    @Query(
        """
        SELECT * FROM notes
        WHERE title LIKE '%' || :searchText || '%'
        OR content LIKE '%' || :searchText || '%'
        ORDER BY id DESC
        """
    )
    suspend fun searchNotes(searchText: String): List<Note>
}