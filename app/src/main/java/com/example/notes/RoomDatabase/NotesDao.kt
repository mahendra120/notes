package com.example.notes.RoomDatabase

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes")
    fun getAllNotes(): Flow<List<Notesdata>>

    @Query("SELECT * FROM notes ORDER BY id ASC")
    fun getOldToNew(): Flow<List<Notesdata>>

    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getNewToOld(): Flow<List<Notesdata>>

    @Query("SELECT * FROM notes ORDER BY title ASC")
    fun getAToZ(): Flow<List<Notesdata>>

    @Query("SELECT * FROM notes ORDER BY title DESC")
    fun getZToA(): Flow<List<Notesdata>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Notesdata)

    @Update
    suspend fun updateNote(note: Notesdata)

    @Delete
    suspend fun deleteNote(note: Notesdata)
}
