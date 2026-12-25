package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObservePersonMomentsUseCase @Inject constructor(
    private val personRepository: PersonRepository,
) {
    operator fun invoke(personId: String): Flow<List<PersonMoment>> =
        personRepository.observeMoments(personId)
}
