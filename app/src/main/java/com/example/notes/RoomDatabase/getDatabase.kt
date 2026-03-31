package com.example.notes.RoomDatabase

import android.content.Context
import androidx.room.Room

object NotesDatabaseInstance {
    private var INSTANCE: NotesDatabase? = null

    fun getDatabase(context: Context): NotesDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                NotesDatabase::class.java,
                "notes_db"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}

