package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.notesapp.ui.theme.NotesAppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var noteDao: NoteDao

    private var notes by mutableStateOf<List<Note>>(
        emptyList()
    )

    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database =
            NoteDatabase.getDatabase(applicationContext)

        noteDao = database.noteDao()

        loadAllNotes()

        setContent {
            NotesAppTheme {
                Surface {
                    NotesScreen(
                        notes = notes,

                        onAddNote = { title, content ->
                            addNote(
                                title = title,
                                content = content
                            )
                        },

                        onUpdateNote = {
                                note,
                                title,
                                content ->

                            updateNote(
                                note = note,
                                title = title,
                                content = content
                            )
                        },

                        onDeleteNote = { note ->
                            deleteNote(note)
                        },

                        onSearchChange = { searchText ->
                            searchNotes(searchText)
                        }
                    )
                }
            }
        }
    }

    private fun loadAllNotes() {
        lifecycleScope.launch {
            notes = noteDao.getAllNotes()
        }
    }

    private fun addNote(
        title: String,
        content: String
    ) {
        lifecycleScope.launch {
            val newNote = Note(
                title = title,
                content = content
            )

            noteDao.insertNote(newNote)

            notes = noteDao.getAllNotes()
        }
    }

    private fun updateNote(
        note: Note,
        title: String,
        content: String
    ) {
        lifecycleScope.launch {
            val updatedNote = note.copy(
                title = title,
                content = content
            )

            noteDao.updateNote(updatedNote)

            notes = noteDao.getAllNotes()
        }
    }

    private fun deleteNote(note: Note) {
        lifecycleScope.launch {
            noteDao.deleteNote(note)

            notes = noteDao.getAllNotes()
        }
    }

    private fun searchNotes(searchText: String) {
        searchJob?.cancel()

        searchJob = lifecycleScope.launch {
            notes = if (searchText.isBlank()) {
                noteDao.getAllNotes()
            } else {
                noteDao.searchNotes(searchText)
            }
        }
    }
}