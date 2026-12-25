package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject

class AddPersonMomentUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val momentRepository: PersonMomentRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        personId: String,
        kind: MomentKind,
        note: String? = null,
    ): String? {
        if (personRepository.findPerson(personId) == null) return null

        val moment = PersonMoment(
            id = UUID.randomUUID().toString(),
            personId = personId,
            kind = kind,
            occurredAt = clockProvider.now(),
            note = note?.trim()?.takeIf(String::isNotEmpty),
        )

        momentRepository.addMoment(moment)
        return moment.id
    }
}
