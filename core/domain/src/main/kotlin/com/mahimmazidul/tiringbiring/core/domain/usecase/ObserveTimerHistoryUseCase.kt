package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.repository.TimerRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveTimerHistoryUseCase @Inject constructor(
    private val timerRepository: TimerRepository,
) {
    fun recent(limit: Int): Flow<List<TimerSession>> = timerRepository.observeRecentSessions(limit)

    fun focusSessionsToday(): Flow<List<TimerSession>> = timerRepository.observeFocusSessionsToday()
        .map { sessions -> sessions.filter { it.phase == PomodoroPhase.FOCUS } }
}
