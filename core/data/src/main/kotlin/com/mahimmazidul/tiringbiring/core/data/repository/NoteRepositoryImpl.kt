package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.NoteDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.NoteEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Note
import com.mahimmazidul.tiringbiring.core.domain.repository.NoteRepository
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao,
) : NoteRepository {

    override fun observeAll(): Flow<List<Note>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun byId(noteId: String): Note? = dao.byId(noteId)?.toDomain()

    override suspend fun upsert(note: Note) = dao.upsert(note.toEntity())

    override suspend fun delete(noteId: String) = dao.delete(noteId)

    override suspend fun deleteBefore(day: LocalDate): Int = dao.deleteBefore(day.toString())

    override suspend fun deleteAll(): Int = dao.deleteAll()

    override suspend fun countBefore(day: LocalDate): Int = dao.countBefore(day.toString())

    override suspend fun listAll(): List<Note> = dao.listAll().map { it.toDomain() }

    override suspend fun upsertAll(notes: List<Note>) = dao.upsertAll(notes.map { it.toEntity() })
}

private fun NoteEntity.toDomain(): Note = Note(
    id = id,
    text = text,
    day = LocalDate.parse(day),
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

private fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    text = text,
    day = day.toString(),
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)
