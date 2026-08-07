package com.example.notesapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun NotesScreen(
    notes: List<Note>,
    onAddNote: (
        title: String,
        content: String
    ) -> Unit,
    onUpdateNote: (
        note: Note,
        title: String,
        content: String
    ) -> Unit,
    onDeleteNote: (Note) -> Unit,
    onSearchChange: (String) -> Unit
) {
    var title by rememberSaveable {
        mutableStateOf("")
    }

    var content by rememberSaveable {
        mutableStateOf("")
    }

    var searchText by rememberSaveable {
        mutableStateOf("")
    }

    var noteBeingEdited by remember {
        mutableStateOf<Note?>(null)
    }

    var notePendingDeletion by remember {
        mutableStateOf<Note?>(null)
    }

    fun clearEditor() {
        title = ""
        content = ""
        noteBeingEdited = null
    }

    fun saveNote() {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()

        if (
            cleanTitle.isEmpty() ||
            cleanContent.isEmpty()
        ) {
            return
        }

        val selectedNote = noteBeingEdited

        if (selectedNote == null) {
            onAddNote(
                cleanTitle,
                cleanContent
            )
        } else {
            onUpdateNote(
                selectedNote,
                cleanTitle,
                cleanContent
            )
        }

        clearEditor()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor =
            MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
        ) {
            Text(
                text = "Notes App",
                style =
                    MaterialTheme.typography.headlineMedium,
                color =
                    MaterialTheme.colorScheme.primary
            )

            Text(
                text =
                    "Capture your thoughts and keep them organised.",
                modifier = Modifier.padding(top = 4.dp),
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme
                        .onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text =
                            if (noteBeingEdited == null) {
                                "Create a new note"
                            } else {
                                "Edit note"
                            },
                        style =
                            MaterialTheme.typography.titleMedium,
                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { newTitle ->
                            title = newTitle
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(text = "Note title")
                        },
                        singleLine = true,
                        shape =
                            RoundedCornerShape(14.dp),
                        keyboardOptions =
                            KeyboardOptions(
                                imeAction =
                                    ImeAction.Next
                            ),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    MaterialTheme
                                        .colorScheme.primary,
                                focusedLabelColor =
                                    MaterialTheme
                                        .colorScheme.primary
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = { newContent ->
                            content = newContent
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(text = "Note content")
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape =
                            RoundedCornerShape(14.dp),
                        keyboardOptions =
                            KeyboardOptions(
                                imeAction =
                                    ImeAction.Done
                            ),
                        keyboardActions =
                            KeyboardActions(
                                onDone = {
                                    saveNote()
                                }
                            ),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    MaterialTheme
                                        .colorScheme.primary,
                                focusedLabelColor =
                                    MaterialTheme
                                        .colorScheme.primary
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                10.dp
                            )
                    ) {
                        Button(
                            onClick = {
                                saveNote()
                            },
                            modifier =
                                Modifier.weight(1f),
                            enabled =
                                title.isNotBlank() &&
                                        content.isNotBlank(),
                            shape =
                                RoundedCornerShape(14.dp),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        MaterialTheme
                                            .colorScheme.primary
                                )
                        ) {
                            Text(
                                text =
                                    if (
                                        noteBeingEdited ==
                                        null
                                    ) {
                                        "Add Note"
                                    } else {
                                        "Update Note"
                                    }
                            )
                        }

                        if (noteBeingEdited != null) {
                            OutlinedButton(
                                onClick = {
                                    clearEditor()
                                },
                                shape =
                                    RoundedCornerShape(
                                        14.dp
                                    )
                            ) {
                                Text(text = "Cancel")
                            }
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            OutlinedTextField(
                value = searchText,
                onValueChange = { newSearchText ->
                    searchText = newSearchText

                    onSearchChange(
                        newSearchText.trim()
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = "Search notes")
                },
                placeholder = {
                    Text(
                        text =
                            "Search by title or content"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor =
                            MaterialTheme
                                .colorScheme.primary,
                        focusedLabelColor =
                            MaterialTheme
                                .colorScheme.primary
                    )
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Notes",
                    style =
                        MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text =
                        "${notes.size} ${
                            if (notes.size == 1) {
                                "note"
                            } else {
                                "notes"
                            }
                        }",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape =
                            RoundedCornerShape(18.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme
                                        .colorScheme
                                        .surfaceVariant
                            )
                    ) {
                        Column(
                            modifier =
                                Modifier.padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                text =
                                    if (
                                        searchText.isBlank()
                                    ) {
                                        "No notes yet"
                                    } else {
                                        "No matching notes"
                                    },
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    if (
                                        searchText.isBlank()
                                    ) {
                                        "Create your first note above."
                                    } else {
                                        "Try a different search term."
                                    },
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyMedium,
                                color =
                                    MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = notes,
                        key = { note ->
                            note.id
                        }
                    ) { note ->

                        NoteItem(
                            note = note,

                            onEditClick = {
                                    selectedNote ->

                                noteBeingEdited =
                                    selectedNote

                                title =
                                    selectedNote.title

                                content =
                                    selectedNote.content
                            },

                            onDeleteClick = {
                                    selectedNote ->

                                notePendingDeletion =
                                    selectedNote
                            }
                        )
                    }
                }
            }
        }
    }

    val noteToDelete = notePendingDeletion

    if (noteToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                notePendingDeletion = null
            },

            shape = RoundedCornerShape(20.dp),

            title = {
                Text(text = "Delete note")
            },

            text = {
                Text(
                    text =
                        "Are you sure you want to delete \"${noteToDelete.title}\"?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNote(noteToDelete)

                        if (
                            noteBeingEdited?.id ==
                            noteToDelete.id
                        ) {
                            clearEditor()
                        }

                        notePendingDeletion = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color =
                            MaterialTheme
                                .colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        notePendingDeletion = null
                    }
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}