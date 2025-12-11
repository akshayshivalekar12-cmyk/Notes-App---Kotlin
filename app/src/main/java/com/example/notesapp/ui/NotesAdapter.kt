package com.example.notesapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapp.data.model.Note
import com.example.notesapp.databinding.ItemNoteBinding

class NotesAdapter(
    private var notes: List<Note>,
    private val onEditClicK : (Note)-> Unit,
    private val onDeleteClick: (Note) -> Unit) : RecyclerView.Adapter<NotesAdapter.NotesViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotesViewHolder {
        return NotesViewHolder(
            ItemNoteBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false))
    }

    override fun onBindViewHolder(
        holder: NotesViewHolder,
        position: Int
    ) {
       val note = notes[position]
        holder.binding.apply {
            noteTitle.text = note.title
            noteDescription.text = note.description
            editBtn.setOnClickListener { onEditClicK(note) }
            deleteBtn.setOnClickListener { onDeleteClick(note) }
        }
    }

    override fun getItemCount() = notes.size

    fun updateNotes(newNotes: List<Note>){
        notes = newNotes
        notifyDataSetChanged()
    }

    inner class NotesViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)
}