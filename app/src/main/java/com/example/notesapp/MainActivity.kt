package com.example.notesapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var noteDao: NoteDao
    private lateinit var noteAdapter: NoteAdapter

    private var selectedNote: Note? = null
    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editTextTitle =
            findViewById<EditText>(R.id.editTextTitle)

        val editTextContent =
            findViewById<EditText>(R.id.editTextContent)

        val editTextSearch =
            findViewById<EditText>(R.id.editTextSearch)

        val buttonAddNote =
            findViewById<Button>(R.id.buttonAddNote)

        val recyclerViewNotes =
            findViewById<RecyclerView>(R.id.recyclerViewNotes)

        val database =
            NoteDatabase.getDatabase(applicationContext)

        noteDao = database.noteDao()

        noteAdapter = NoteAdapter(
            notes = emptyList(),

            onEditClick = { note ->

                selectedNote = note

                editTextTitle.setText(note.title)
                editTextContent.setText(note.content)

                buttonAddNote.text = "Update Note"

                editTextTitle.requestFocus()
            },

            onDeleteClick = { note ->

                AlertDialog.Builder(this)
                    .setTitle("Delete note")
                    .setMessage(
                        "Are you sure you want to delete this note?"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete") { _, _ ->

                        lifecycleScope.launch {

                            noteDao.deleteNote(note)

                            if (selectedNote?.id == note.id) {
                                selectedNote = null

                                editTextTitle.text.clear()
                                editTextContent.text.clear()

                                buttonAddNote.text = "Add Note"
                            }

                            refreshNotes(
                                editTextSearch.text
                                    .toString()
                                    .trim()
                            )

                            Toast.makeText(
                                this@MainActivity,
                                "Note deleted",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .show()
            }
        )

        recyclerViewNotes.layoutManager =
            LinearLayoutManager(this)

        recyclerViewNotes.adapter = noteAdapter

        lifecycleScope.launch {
            loadAllNotes()
        }

        buttonAddNote.setOnClickListener {

            val title =
                editTextTitle.text.toString().trim()

            val content =
                editTextContent.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please enter both title and content",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            lifecycleScope.launch {

                val noteBeingEdited = selectedNote

                if (noteBeingEdited == null) {

                    val newNote = Note(
                        title = title,
                        content = content
                    )

                    noteDao.insertNote(newNote)

                    Toast.makeText(
                        this@MainActivity,
                        "Note added",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    val updatedNote = noteBeingEdited.copy(
                        title = title,
                        content = content
                    )

                    noteDao.updateNote(updatedNote)

                    selectedNote = null
                    buttonAddNote.text = "Add Note"

                    Toast.makeText(
                        this@MainActivity,
                        "Note updated",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                editTextTitle.text.clear()
                editTextContent.text.clear()

                refreshNotes(
                    editTextSearch.text
                        .toString()
                        .trim()
                )

                editTextTitle.requestFocus()
            }
        }

        editTextSearch.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    text: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    text: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    searchJob?.cancel()

                    searchJob = lifecycleScope.launch {
                        refreshNotes(
                            text?.toString()
                                .orEmpty()
                                .trim()
                        )
                    }
                }

                override fun afterTextChanged(
                    editable: Editable?
                ) {
                }
            }
        )
    }

    private suspend fun loadAllNotes() {
        val notes = noteDao.getAllNotes()
        noteAdapter.updateNotes(notes)
    }

    private suspend fun refreshNotes(
        searchText: String
    ) {
        val notes = if (searchText.isBlank()) {
            noteDao.getAllNotes()
        } else {
            noteDao.searchNotes(searchText)
        }

        noteAdapter.updateNotes(notes)
    }
}