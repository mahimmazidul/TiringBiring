package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.BirthdayEngine
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The next anniversary anyone has written down, whichever year it falls in. A day already gone
 * this year rolls to next year, so there is always one answer or none.
 */
class ObserveUpcomingAnniversaryUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<UpcomingAnniversary?> = personRepository.observePeople().map { people ->
        val today = clockProvider.today()

        people.asSequence()
            .filter { !it.isArchived }
            .mapNotNull { person -> person.toUpcoming(today) }
            .minByOrNull { anniversary -> anniversary.daysAway }
    }

    private fun Person.toUpcoming(today: LocalDate): UpcomingAnniversary? {
        val day = anniversary ?: return null
        val date = BirthdayEngine.nextOccurrence(day, today)

        return UpcomingAnniversary(
            person = this,
            date = date,
            daysAway = ChronoUnit.DAYS.between(today, date),
            years = anniversaryYear?.let { year -> date.year - year },
        )
    }
}
