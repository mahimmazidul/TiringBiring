package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

class AddPersonMomentUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val momentRepository: PersonMomentRepository,
    private val clockProvider: ClockProvider,
) {
    /**
     * [on] is the day the reader picked, and it may be behind or ahead of today. Left null it means
     * "now", which is what a call or a coffee actually is.
     */
    suspend operator fun invoke(
        personId: String,
        kind: MomentKind,
        note: String? = null,
        on: LocalDate? = null,
    ): String? {
        if (personRepository.findPerson(personId) == null) return null

        val moment = PersonMoment(
            id = UUID.randomUUID().toString(),
            personId = personId,
            kind = kind,
            occurredAt = at(on),
            note = note?.trim()?.takeIf(String::isNotEmpty),
        )

        momentRepository.addMoment(moment)
        return moment.id
    }

    /**
     * A moment dated today keeps the clock, because "called at 20:15" is a fact worth having. A
     * moment dated another day is a day, not an hour, so it lands at noon: midday cannot slip into
     * the day before under any timezone, which midnight can.
     */
    private fun at(on: LocalDate?): Instant {
        if (on == null || on == clockProvider.today()) return clockProvider.now()

        return on.atTime(LocalTime.NOON).atZone(ZoneId.systemDefault()).toInstant()
    }
}
