package com.example.notes

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class DatabaseHelper (context: Context) : SQLiteOpenHelper(
    context, Constants.DATABASE_NAME,
    null,
    Constants.DATABASE_VERSION
){
    // sirve para crear la tabla la primera vez que se crea la base de datos
    override fun onCreate(db: SQLiteDatabase?) {
        val  createTable = "CREATE TABLE ${Constants.ENTITY_NOTE}(" +
                "${Constants.PROPERTY_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "${Constants.PROPERTY_DESCRIPTION} VARCHAR(60), " +
                "${Constants.PROPERTY_IS_FINISHED} BOOLEAN)"
        db?.execSQL(createTable)
    }

    // actualizar o rehacer la base de datos si cambia la version
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS ${Constants.ENTITY_NOTE}")
        onCreate(db)
    }

    // insertar nota en db
    fun insertNote(note: Note): Long {
        val database = this.writableDatabase
        val contentValues = ContentValues().apply{
            put(Constants.PROPERTY_DESCRIPTION, note.description)
            put(Constants.PROPERTY_IS_FINISHED, note.isFinished)
        }
        val resultId = database.insert(Constants.ENTITY_NOTE, null, contentValues)
        return resultId
    }

    // obtener la lista de notas
    fun getAllNotes(): MutableList<Note>{
        val notes: MutableList<Note> = mutableListOf()
        val database = this.readableDatabase
        val query = "SELECT * FROM ${Constants.ENTITY_NOTE}"
        val result = database.rawQuery(query, null)

        if (result.moveToFirst()){
            do {
                val note = Note()
                note.id = result.getLong(result.getColumnIndex(Constants.PROPERTY_ID))
                note.description = result.getString(result.getColumnIndex(Constants.PROPERTY_DESCRIPTION))
                note.isFinished = result.getInt(result.getColumnIndex(Constants.PROPERTY_IS_FINISHED)) == Constants.TRUE
                notes.add(note)
            } while (result.moveToNext())
        }
        result.close()
        return notes
    }

    fun updateNote(note: Note): Boolean {
        val database = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(Constants.PROPERTY_DESCRIPTION, note.description)
            put(Constants.PROPERTY_IS_FINISHED, note.isFinished)
        }
        val result = database.update(
            Constants.ENTITY_NOTE,
            contentValues,
            "${Constants.PROPERTY_ID} = ${note.id}",
            null
        )
        return result == Constants.TRUE
    }

    fun deleteNote(note: Note): Boolean {
        val database = this.writableDatabase
        val result = database.delete(
            Constants.ENTITY_NOTE,
            "${Constants.PROPERTY_ID} = ${note.id}",
            null
        )
        return result == Constants.TRUE
    }
}