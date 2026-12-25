package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.MonthDay
import java.util.UUID
import javax.inject.Inject

class UpsertPersonUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        personId: String? = null,
        name: String,
        relationship: String? = null,
        birthday: MonthDay? = null,
        birthYear: Int? = null,
        contactCadenceDays: Int? = null,
        accent: PersonAccent = PersonAccent.SAGE,
        notes: String? = null,
    ): Result<String> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return Result.failure(BlankNameException())

        val existing = personId?.let { personRepository.findPerson(it) }
        val now = clockProvider.now()

        val person = existing?.copy(
            name = trimmedName,
            relationship = relationship.orTrimmed(),
            birthday = birthday,
            birthYear = birthYear,
            contactCadenceDays = contactCadenceDays,
            accent = accent,
            notes = notes.orTrimmed(),
            updatedAt = now,
        ) ?: Person(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            relationship = relationship.orTrimmed(),
            birthday = birthday,
            birthYear = birthYear,
            contactCadenceDays = contactCadenceDays,
            accent = accent,
            notes = notes.orTrimmed(),
            createdAt = now,
            updatedAt = now,
        )

        personRepository.upsert(person)
        return Result.success(person.id)
    }

    private fun String?.orTrimmed(): String? = this?.trim()?.takeIf(String::isNotEmpty)

    class BlankNameException : IllegalArgumentException("A person needs a name")
}
