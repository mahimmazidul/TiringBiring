package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import kotlinx.coroutines.flow.Flow

interface VoiceNoteRepository {

    fun observeForTask(taskId: String): Flow<List<VoiceNote>>

    /** Every note kept with one task, so a delete can carry them back. */
    suspend fun notesForTask(taskId: String): List<VoiceNote>

    suspend fun add(note: VoiceNote)

    suspend fun delete(noteId: String)
}
