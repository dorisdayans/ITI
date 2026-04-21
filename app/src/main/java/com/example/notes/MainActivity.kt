package com.example.notes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notes.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), onClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var noteFinishAdapter: NoteAdapter
    private lateinit var database: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = DatabaseHelper(this)

        noteAdapter = NoteAdapter(mutableListOf(), this)
        binding.recyclerViewNotes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = noteAdapter
        }

        noteFinishAdapter = NoteAdapter(mutableListOf(), this)
        binding.recyclerViewNotesFinished.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = noteFinishAdapter
        }

        getData()

        binding.btnAddNote.setOnClickListener {
            val description = binding.etDescription.text.toString().trim()

            if (description.isNotBlank()) {
                val note = Note(description = description)
                val resultId = database.insertNote(note)

                if (resultId != -1L) {
                    note.id = resultId
                    addNoteAuto(note)
                    binding.etDescription.text?.clear()
                    Toast.makeText(this, "Nota guardada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                }
            } else {
                binding.etDescription.error = "Campo requerido"
            }
        }
    }

    private fun getData() {
        val data = database.getAllNotes()
        data.forEach { note ->
            addNoteAuto(note)
        }
    }

    private fun addNoteAuto(note: Note) {
        if (note.isFinished)
            noteFinishAdapter.add(note)
        else
            noteAdapter.add(note)
    }

    private fun deleteNoteAuto(note: Note) {
        if (note.isFinished)
            noteAdapter.remove(note)
        else
            noteFinishAdapter.remove(note)
    }

    override fun onChecked(note: Note) {
        if (database.updateNote(note)) {
            deleteNoteAuto(note)
            addNoteAuto(note)
        } else {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onLongClick(note: Note, currentAdapter: NoteAdapter) {
        AlertDialog.Builder(this)
            .setTitle("¿Eliminar nota?")
            .setPositiveButton("Sí") { _, _ ->
                if (database.deleteNote(note)) {
                    currentAdapter.remove(note)
                    Toast.makeText(this, "Eliminada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }
}