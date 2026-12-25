package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.TimerSessionEntity
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import java.time.Duration
import java.time.Instant

fun TimerSessionEntity.toDomain(): TimerSession = TimerSession(
    id = id,
    phase = PomodoroPhase.valueOf(phase),
    startedAt = Instant.ofEpochMilli(startedAt),
    endedAt = Instant.ofEpochMilli(endedAt),
    planned = Duration.ofMillis(plannedMillis),
    actual = Duration.ofMillis(actualMillis),
    wasCompleted = wasCompleted,
)

fun TimerSession.toEntity(): TimerSessionEntity = TimerSessionEntity(
    id = id,
    phase = phase.name,
    startedAt = startedAt.toEpochMilli(),
    endedAt = endedAt.toEpochMilli(),
    plannedMillis = planned.toMillis(),
    actualMillis = actual.toMillis(),
    wasCompleted = wasCompleted,
)
