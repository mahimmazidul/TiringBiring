package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.CareEngine
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The "haven't talked in a while" list: people whose contact cadence has lapsed, most overdue
 * first. Nothing is due today when every person is either archived or has no cadence set.
 */
class ObservePeopleToReachUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<List<Person>> = personRepository.observePeople().map { people ->
        CareEngine.rankForAttention(
            people = people,
            today = clockProvider.today(),
            zone = clockProvider.zone(),
        )
    }
}
