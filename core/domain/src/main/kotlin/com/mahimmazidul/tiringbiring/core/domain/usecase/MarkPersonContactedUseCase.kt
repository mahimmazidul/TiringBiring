package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject

/**
 * Records that you talked to [personId] just now, which resets the care cadence. A no-op when
 * the person has since been deleted.
 */
class MarkPersonContactedUseCase @Inject constructor(
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(personId: String) {
        if (personRepository.findPerson(personId) == null) return
        personRepository.markContacted(personId = personId, contactedAt = clockProvider.now())
    }
}
