package com.example.notesapp

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesapp.data.local.DatabaseProvider
import com.example.notesapp.data.model.Note
import com.example.notesapp.databinding.ActivityMainBinding
import com.example.notesapp.ui.NotesAdapter
import com.example.notesapp.ui.NotesRepository
import com.example.notesapp.ui.NotesViewModel
import com.example.notesapp.ui.VMFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var notesViewModel: NotesViewModel
    private lateinit var notesAdapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolBar)
        window.statusBarColor = getColor(R.color.myPrimary)
//        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }

        setupUi()
        setupViewModel()
        setupObservers()
        notesViewModel.getAllNotes()
    }

    private fun setupUi() {
        notesAdapter = NotesAdapter(
            emptyList(),
            onEditClicK = {
                showAddEditNoteDialog(true,it)
            },
            onDeleteClick = {
                showDeleteDialog(it)
            }
        )
        binding.rvNotes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = notesAdapter
        }

        binding.addBtn.setOnClickListener {
            showAddEditNoteDialog(false, null)
        }
    }

    private fun setupViewModel() {
        val dao = DatabaseProvider.getDatabase(this).getDao()
        val repository = NotesRepository(dao)
        notesViewModel = ViewModelProvider.create(this, VMFactory(repository))[NotesViewModel::class.java]
    }

    private fun setupObservers(){
        notesViewModel.notes.observe(this){notes->
            Log.d("notes are: ", "$notes")
            notesAdapter.updateNotes(notes)
        }

    }

    private fun showAddEditNoteDialog(isEdit: Boolean, note: Note?){
        val dialogView = layoutInflater.inflate(R.layout.add_note_layout, null)
        val etNoteTile = dialogView.findViewById<EditText>(R.id.etTitle)
        val etDescription = dialogView.findViewById<EditText>(R.id.etDescription)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Add Note")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val noteTitle = etNoteTile.text.toString()
                val noteDescription = etDescription.text.toString()
                if (noteTitle.isNotEmpty()) {
                    lifecycleScope.launch {
                        if(isEdit){
                            note!!.title = noteTitle
                            notesViewModel.updateNote(note)
                        }else{
                            notesViewModel.insertNote(Note(title = noteTitle, description = noteDescription))
                        }
                    }
                } else {
                    Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Canel",null)
            .create()

        dialog.show()
    }

    private fun showDeleteDialog(note: Note){
        val alertDialogBuilder = AlertDialog.Builder(this)
        alertDialogBuilder.apply {
            setTitle("Are you sure you want to delete the note?")
            setPositiveButton("Yes"){_, _->
                notesViewModel.deleteNote(note)
            }
            setNegativeButton("Cancel"){dialog, _ ->
                dialog.dismiss()
            }
        }

        alertDialogBuilder.show()
    }
}