package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingMoment
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingAnniversaryUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingBirthdaysUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveUpcomingMomentsUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * The dates the day is counting down to: whose birthday is next, which marriage comes round
 * soonest, and which of the moments somebody wrote down is about to happen. All three are people
 * reads, so they are read together.
 */
class CelebrationsReader @Inject constructor(
    observeUpcomingBirthdays: ObserveUpcomingBirthdaysUseCase,
    observeUpcomingAnniversary: ObserveUpcomingAnniversaryUseCase,
    observeUpcomingMoments: ObserveUpcomingMomentsUseCase,
) {
    val celebrations: Flow<Celebrations> = combine(
        observeUpcomingBirthdays(),
        observeUpcomingAnniversary(),
        observeUpcomingMoments(),
    ) { birthdays, anniversary, moments ->
        Celebrations(birthdays.firstOrNull(), anniversary, moments)
    }

    data class Celebrations(
        val nextBirthday: UpcomingBirthday? = null,
        val nextAnniversary: UpcomingAnniversary? = null,
        val upcomingMoments: List<UpcomingMoment> = emptyList(),
    )
}
