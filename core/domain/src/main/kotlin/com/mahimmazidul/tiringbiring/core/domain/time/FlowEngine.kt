package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.FlowState
import java.time.Duration

object FlowEngine {

    val MINIMUM_BREAK: Duration = Duration.ofMinutes(MINIMUM_BREAK_MINUTES)
    val MAXIMUM_BUDGET: Duration = Duration.ofMinutes(MAXIMUM_BUDGET_MINUTES)

    fun tick(state: FlowState, delta: Duration): FlowState {
        if (!state.isRunning || delta.isNegative || delta.isZero) return state

        val accrued = delta.dividedBy(FOCUS_TO_BREAK_RATIO)
        val budget = state.breakBudget.plus(accrued)

        return state.copy(
            elapsed = state.elapsed.plus(delta),
            breakBudget = if (budget > MAXIMUM_BUDGET) MAXIMUM_BUDGET else budget,
        )
    }

    fun spendBreak(state: FlowState, requested: Duration): FlowState {
        if (!state.canTakeBreak) return state

        val spent = if (requested > state.breakBudget) state.breakBudget else requested
        return state.copy(breakBudget = state.breakBudget.minus(spent))
    }

    fun reset(): FlowState = FlowState.Idle

    private const val FOCUS_TO_BREAK_RATIO = 5L
    private const val MINIMUM_BREAK_MINUTES = 1L
    private const val MAXIMUM_BUDGET_MINUTES = 15L
}
