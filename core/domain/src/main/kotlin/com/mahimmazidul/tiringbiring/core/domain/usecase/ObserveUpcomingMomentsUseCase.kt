package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * The moments dated ahead — the ones somebody wrote down precisely because they are coming.
 *
 * Only the near future is a "coming up": a date beyond [HORIZON_DAYS] is a plan, not a countdown,
 * and a screen that lists plans it cannot act on is a screen that teaches you to ignore it. The
 * list is capped at [LIMIT] for the same reason Today shows a few tasks and not forty.
 *
 * Moments whose person has been forgotten, or archived, are left out; so are moments in the past,
 * because those are the person's history rather than the day's business.
 */
class ObserveUpcomingMomentsUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val momentRepository: PersonMomentRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<List<UpcomingMoment>> = combine(
        personRepository.observePeople(),
        momentRepository.observeAllMoments(),
    ) { people, moments ->
        val today = clockProvider.today()
        val zone = ZoneId.systemDefault()
        val byId = people.associateBy(Person::id)

        moments.asSequence()
            .mapNotNull { moment ->
                val person = byId[moment.personId]?.takeUnless(Person::isArchived) ?: return@mapNotNull null
                val date = moment.occurredAt.atZone(zone).toLocalDate()
                val daysAway = ChronoUnit.DAYS.between(today, date)
                if (daysAway < 0L || daysAway > HORIZON_DAYS) return@mapNotNull null

                UpcomingMoment(person = person, moment = moment, date = date, daysAway = daysAway)
            }
            .sortedBy(UpcomingMoment::daysAway)
            .take(LIMIT)
            .toList()
    }

    companion object {
        /** A month is as far ahead as a countdown means anything on a daily screen. */
        const val HORIZON_DAYS = 30L

        const val LIMIT = 3
    }
}
