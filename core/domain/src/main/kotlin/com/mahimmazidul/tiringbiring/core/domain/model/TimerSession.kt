package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Duration
import java.time.Instant

data class TimerSession(
    val id: String,
    val phase: PomodoroPhase,
    val startedAt: Instant,
    val endedAt: Instant,
    val planned: Duration,
    val actual: Duration,
    val wasCompleted: Boolean,
)
