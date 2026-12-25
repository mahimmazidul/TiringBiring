package com.mahimmazidul.tiringbiring.core.domain.model

import com.mahimmazidul.tiringbiring.core.domain.time.FlowEngine
import java.time.Duration

data class FlowState(
    val elapsed: Duration,
    val breakBudget: Duration,
    val isRunning: Boolean,
) {
    val canTakeBreak: Boolean get() = breakBudget >= FlowEngine.MINIMUM_BREAK

    companion object {
        val Idle = FlowState(
            elapsed = Duration.ZERO,
            breakBudget = Duration.ZERO,
            isRunning = false,
        )
    }
}
