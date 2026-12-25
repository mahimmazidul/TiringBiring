package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import kotlinx.coroutines.flow.Flow

interface TimerRepository {

    fun observeRecentSessions(limit: Int): Flow<List<TimerSession>>

    fun observeFocusSessionsToday(): Flow<List<TimerSession>>

    suspend fun record(session: TimerSession)
}
