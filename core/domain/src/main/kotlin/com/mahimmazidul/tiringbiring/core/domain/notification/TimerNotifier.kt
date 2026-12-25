package com.mahimmazidul.tiringbiring.core.domain.notification

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase

interface TimerNotifier {
    fun onPhaseFinished(phase: PomodoroPhase, completedFocusSessions: Int)
}
