package com.example.notes

interface onClickListener {
    fun onLongClick(note: Note, currentAdapter: NoteAdapter)
    fun onChecked(note: Note)
}