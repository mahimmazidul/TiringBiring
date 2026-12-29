package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonDraft
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject

/**
 * Creates a person when [personId] is null, otherwise updates the existing record in place.
 * A blank name is rejected; surrounding whitespace and empty notes are normalised away.
 */
class UpsertPersonUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(draft: PersonDraft, personId: String? = null): Result<String> {
        val trimmedName = draft.name.trim()
        if (trimmedName.isEmpty()) return Result.failure(BlankNameException())

        val existing = personId?.let { personRepository.findPerson(it) }
        val now = clockProvider.now()

        val person = existing?.copy(
            name = trimmedName,
            relationship = draft.relationship.orTrimmed(),
            birthday = draft.birthday,
            birthYear = draft.birthYear,
            anniversary = draft.anniversary,
            anniversaryYear = draft.anniversaryYear,
            contactCadenceDays = draft.contactCadenceDays,
            accent = draft.accent,
            photoPath = draft.photoPath,
            notes = draft.notes.orTrimmed(),
            updatedAt = now,
        ) ?: Person(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            relationship = draft.relationship.orTrimmed(),
            birthday = draft.birthday,
            birthYear = draft.birthYear,
            anniversary = draft.anniversary,
            anniversaryYear = draft.anniversaryYear,
            contactCadenceDays = draft.contactCadenceDays,
            accent = draft.accent,
            notes = draft.notes.orTrimmed(),
            createdAt = now,
            updatedAt = now,
        )

        personRepository.upsert(person)
        return Result.success(person.id)
    }

    private fun String?.orTrimmed(): String? = this?.trim()?.takeIf(String::isNotEmpty)

    class BlankNameException : IllegalArgumentException("A person needs a name")
}
