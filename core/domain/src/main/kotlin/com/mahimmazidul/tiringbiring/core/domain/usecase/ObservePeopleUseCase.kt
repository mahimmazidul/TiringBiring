package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObservePeopleUseCase @Inject constructor(
    private val personRepository: PersonRepository,
) {
    operator fun invoke(): Flow<List<Person>> = personRepository.observePeople()
        .map { people -> people.filterNot(Person::isArchived).sortedBy { it.name.lowercase() } }
}
