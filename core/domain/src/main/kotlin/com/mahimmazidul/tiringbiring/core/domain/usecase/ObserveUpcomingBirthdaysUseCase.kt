package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.BirthdayEngine
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Birthdays inside the next [windowDays] days, soonest first. The window is inclusive, so a
 * birthday today is always listed.
 */
class ObserveUpcomingBirthdaysUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(windowDays: Int = DEFAULT_WINDOW_DAYS): Flow<List<UpcomingBirthday>> =
        personRepository.observePeople().map { people ->
            val today = clockProvider.today()

            people.asSequence()
                .filter { !it.isArchived }
                .mapNotNull { person -> person.toUpcoming(today) }
                .filter { it.daysAway <= windowDays }
                .sortedBy { it.daysAway }
                .toList()
        }

    private fun Person.toUpcoming(today: LocalDate): UpcomingBirthday? {
        val birthday = birthday ?: return null

        return UpcomingBirthday(
            person = this,
            date = BirthdayEngine.nextOccurrence(birthday, today),
            daysAway = BirthdayEngine.daysUntil(birthday, today),
            ageTurning = BirthdayEngine.ageTurning(birthday, birthYear, today),
        )
    }

    companion object {
        const val DEFAULT_WINDOW_DAYS = 30
    }
}
