package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Note
import com.mahimmazidul.tiringbiring.core.domain.repository.NoteRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** What a clear action is allowed to take. */
enum class ClearScope {
    /** Everything written before today. Today's notes are the ones being edited right now. */
    BEFORE_TODAY,

    /** Everything, today included. */
    ALL,
}

class ObserveNotesUseCase @Inject constructor(
    private val repository: NoteRepository,
) {
    operator fun invoke(): Flow<List<Note>> = repository.observeAll()
}

/**
 * Writes a note, or rewrites the one that is already there.
 *
 * A blank line is a refusal rather than an empty row: the field is the whole interaction, so there
 * is nothing else for an empty note to mean.
 */
class SaveNoteUseCase @Inject constructor(
    private val repository: NoteRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(text: String, noteId: String? = null): Result<String> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Result.failure(BlankNoteException())

        val now = clockProvider.now()
        val existing = noteId?.let { repository.byId(it) }
        val note = existing?.copy(text = trimmed, updatedAt = now)
            ?: Note(
                id = UUID.randomUUID().toString(),
                text = trimmed,
                day = clockProvider.today(),
                createdAt = now,
                updatedAt = now,
            )

        repository.upsert(note)
        return Result.success(note.id)
    }

    class BlankNoteException : IllegalArgumentException("A note needs a line")
}

class DeleteNoteUseCase @Inject constructor(
    private val repository: NoteRepository,
) {
    suspend operator fun invoke(noteId: String) = repository.delete(noteId)
}

/**
 * The two destructive actions, in one place so the screen cannot invent a third.
 *
 * It reports how many rows went, because "cleared 6 notes" is a fact and "cleared" is a shrug, and
 * because the count before the delete is the only chance to say it.
 */
class ClearNotesUseCase @Inject constructor(
    private val repository: NoteRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(scope: ClearScope): Int = when (scope) {
        ClearScope.BEFORE_TODAY -> repository.deleteBefore(clockProvider.today())
        ClearScope.ALL -> repository.deleteAll()
    }

    suspend fun pending(scope: ClearScope): Int = when (scope) {
        ClearScope.BEFORE_TODAY -> repository.countBefore(clockProvider.today())
        ClearScope.ALL -> repository.listAll().size
    }
}
