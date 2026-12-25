package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObservePersonMomentsUseCase @Inject constructor(
    private val momentRepository: PersonMomentRepository,
) {
    operator fun invoke(personId: String): Flow<List<PersonMoment>> =
        momentRepository.observeMoments(personId)
}
