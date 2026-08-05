package com.example.notesapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NoteAdapter(
    private var notes: List<Note>,
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val textViewTitle: TextView =
            itemView.findViewById(R.id.textViewNoteTitle)

        val textViewContent: TextView =
            itemView.findViewById(R.id.textViewNoteContent)

        val buttonEdit: Button =
            itemView.findViewById(R.id.buttonEditNote)

        val buttonDelete: Button =
            itemView.findViewById(R.id.buttonDeleteNote)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NoteViewHolder {

        val view = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_note, parent, false)

        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: NoteViewHolder,
        position: Int
    ) {
        val note = notes[position]

        holder.textViewTitle.text = note.title
        holder.textViewContent.text = note.content

        holder.buttonEdit.setOnClickListener {
            onEditClick(note)
        }

        holder.buttonDelete.setOnClickListener {
            onDeleteClick(note)
        }
    }

    override fun getItemCount(): Int {
        return notes.size
    }

    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}