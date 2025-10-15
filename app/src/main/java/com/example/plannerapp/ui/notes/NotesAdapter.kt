package com.example.plannerapp.ui.notes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.plannerapp.R
import com.example.plannerapp.data.models.Note

class NotesAdapter(
    private var notes: List<Note>,
    private val onNoteClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val tvImportance: TextView = itemView.findViewById(R.id.tvNoteImportance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]

        holder.tvTitle.text = note.title
        holder.tvDate.text = note.formattedDate
        holder.tvImportance.text = note.importanceText

        when (note.importance) {
            3 -> holder.tvImportance.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
            2 -> holder.tvImportance.setTextColor(holder.itemView.context.getColor(android.R.color.holo_orange_dark))
            else -> holder.tvImportance.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
        }

        holder.itemView.setOnClickListener {
            onNoteClick(note)
        }
    }

    override fun getItemCount() = notes.size

    fun updateList(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}