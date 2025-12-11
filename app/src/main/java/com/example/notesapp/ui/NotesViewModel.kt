package com.example.notesapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.model.Note
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {
    private val _notes = MutableLiveData<List<Note>>()
    val notes : LiveData<List<Note>> = _notes

    fun insertNote(note: Note){
        viewModelScope.launch {
            repository.insertNote(note)
            _notes.value = repository.getAllNotes()
        }
    }

    fun deleteNote(note: Note){
        viewModelScope.launch {
            repository.deleteNote(note)
            _notes.value = repository.getAllNotes()
        }
    }

    fun updateNote(note: Note){
        viewModelScope.launch {
            repository.updateNote(note)
            _notes.value = repository.getAllNotes()
        }
    }

    fun getAllNotes(){
        viewModelScope.launch {
           _notes.value = repository.getAllNotes()
        }
    }
}