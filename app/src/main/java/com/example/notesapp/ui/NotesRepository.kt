package com.example.notesapp.ui

import androidx.lifecycle.LiveData
import com.example.notesapp.data.local.NotesDao
import com.example.notesapp.data.model.Note

class NotesRepository(private val dao: NotesDao) {

    suspend fun insertNote(note: Note){
        dao.insertNote(note)
    }

    suspend fun deleteNote(note: Note){
        dao.deleteNote(note)
    }

    suspend fun updateNote(note: Note){
        dao.updateNote(note)
    }

    suspend fun getAllNotes() : List<Note>{
        return dao.getAllNotes()
    }
}