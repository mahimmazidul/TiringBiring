package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.VoiceNoteDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class VoiceNoteRepositoryImpl @Inject constructor(
    private val voiceNoteDao: VoiceNoteDao,
) : VoiceNoteRepository {

    override fun observeForTask(taskId: String): Flow<List<VoiceNote>> =
        voiceNoteDao.observeForTask(taskId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun notesForTask(taskId: String): List<VoiceNote> =
        voiceNoteDao.listForTask(taskId).map { row -> row.toDomain() }

    override suspend fun add(note: VoiceNote) = voiceNoteDao.upsert(note.toEntity())

    override suspend fun delete(noteId: String) = voiceNoteDao.deleteById(noteId)
}
