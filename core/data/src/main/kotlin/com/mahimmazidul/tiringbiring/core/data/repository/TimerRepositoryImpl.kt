package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.TimerSessionDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.repository.TimerRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TimerRepositoryImpl @Inject constructor(
    private val timerSessionDao: TimerSessionDao,
    private val clockProvider: ClockProvider,
) : TimerRepository {

    override fun observeRecentSessions(limit: Int): Flow<List<TimerSession>> =
        timerSessionDao.observeRecent(limit).map { entities -> entities.map { it.toDomain() } }

    override fun observeFocusSessionsToday(): Flow<List<TimerSession>> {
        val startOfDay = clockProvider.today()
            .atStartOfDay(clockProvider.zone())
            .toInstant()
            .toEpochMilli()

        return timerSessionDao.observeSince(startOfDay).map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun record(session: TimerSession) = timerSessionDao.upsert(session.toEntity())
}
