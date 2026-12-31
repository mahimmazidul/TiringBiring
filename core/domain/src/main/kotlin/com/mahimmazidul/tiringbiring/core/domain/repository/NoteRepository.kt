package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Note
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeAll(): Flow<List<Note>>

    suspend fun byId(noteId: String): Note?

    suspend fun upsert(note: Note)

    suspend fun delete(noteId: String)

    /** Deletes every note written before [day] and says how many went. */
    suspend fun deleteBefore(day: LocalDate): Int

    suspend fun deleteAll(): Int

    suspend fun countBefore(day: LocalDate): Int

    suspend fun listAll(): List<Note>

    suspend fun upsertAll(notes: List<Note>)
}
