package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The people who were put away. Archiving is meant to be a drawer rather than a bin, so this is what
 * the grid shows at the bottom of itself: everything still there, and one tap from coming back.
 */
class ObserveArchivedPeopleUseCase @Inject constructor(
    private val personRepository: PersonRepository,
) {
    operator fun invoke(): Flow<List<Person>> = personRepository.observePeople()
        .map { people -> people.filter(Person::isArchived).sortedBy { it.name.lowercase() } }
}
