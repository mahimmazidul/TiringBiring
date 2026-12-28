package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingAnniversaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingBirthdaysUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * The two dates the day is counting down to: whose birthday is next, and which marriage comes
 * round soonest. Both are people reads, so they are read together.
 */
class CelebrationsReader @Inject constructor(
    observeUpcomingBirthdays: ObserveUpcomingBirthdaysUseCase,
    observeUpcomingAnniversary: ObserveUpcomingAnniversaryUseCase,
) {
    val celebrations: Flow<Celebrations> = combine(
        observeUpcomingBirthdays(),
        observeUpcomingAnniversary(),
    ) { birthdays, anniversary -> Celebrations(birthdays.firstOrNull(), anniversary) }

    data class Celebrations(
        val nextBirthday: UpcomingBirthday? = null,
        val nextAnniversary: UpcomingAnniversary? = null,
    )
}
