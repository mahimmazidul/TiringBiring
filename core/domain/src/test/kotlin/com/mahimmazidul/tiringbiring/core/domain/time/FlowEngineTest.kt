package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.FlowState
import java.time.Duration
import org.junit.jupiter.api.Test

class FlowEngineTest {

    private val running = FlowState.Idle.copy(isRunning = true)

    @Test
    fun `a paused flow timer accrues nothing`() {
        val ticked = FlowEngine.tick(FlowState.Idle, Duration.ofMinutes(FLOW_MINUTES.toLong()))

        assertThat(ticked).isEqualTo(FlowState.Idle)
    }

    @Test
    fun `five minutes of flow earns one minute of break`() {
        val ticked = FlowEngine.tick(running, Duration.ofMinutes(FLOW_MINUTES.toLong()))

        assertThat(ticked.elapsed).isEqualTo(Duration.ofMinutes(FLOW_MINUTES.toLong()))
        assertThat(ticked.breakBudget).isEqualTo(Duration.ofMinutes(EXPECTED_BUDGET_MINUTES.toLong()))
    }

    @Test
    fun `the budget stops growing at the ceiling`() {
        val rich = FlowState(
            elapsed = Duration.ZERO,
            breakBudget = Duration.ofMinutes(CEILING_MINUTES.toLong()),
            isRunning = true,
        )

        val ticked = FlowEngine.tick(rich, Duration.ofHours(HOURS.toLong()))

        assertThat(ticked.breakBudget).isEqualTo(FlowEngine.MAXIMUM_BUDGET)
    }

    @Test
    fun `a break larger than the budget spends only what exists`() {
        val earned = FlowState(
            elapsed = Duration.ofMinutes(FLOW_MINUTES.toLong()),
            breakBudget = Duration.ofMinutes(EXPECTED_BUDGET_MINUTES.toLong()),
            isRunning = true,
        )

        val spent = FlowEngine.spendBreak(earned, Duration.ofMinutes(OVERSPEND_MINUTES.toLong()))

        assertThat(spent.breakBudget).isEqualTo(Duration.ZERO)
    }

    @Test
    fun `no break can be taken before the minimum is earned`() {
        val barelyStarted = FlowState(
            elapsed = Duration.ofMinutes(FLOW_MINUTES.toLong()),
            breakBudget = Duration.ofSeconds(NEAR_ZERO_SECONDS.toLong()),
            isRunning = true,
        )

        assertThat(FlowEngine.spendBreak(barelyStarted, FlowEngine.MINIMUM_BREAK))
            .isEqualTo(barelyStarted)
    }

    @Test
    fun `a full break is deducted from the budget`() {
        val earned = FlowState(
            elapsed = Duration.ofMinutes(FLOW_MINUTES.toLong()),
            breakBudget = Duration.ofMinutes(EXPECTED_BUDGET_MINUTES.toLong()),
            isRunning = true,
        )

        val spent = FlowEngine.spendBreak(earned, FlowEngine.MINIMUM_BREAK)

        assertThat(spent.breakBudget).isEqualTo(Duration.ZERO)
    }

    private companion object {
        const val FLOW_MINUTES = 5
        const val EXPECTED_BUDGET_MINUTES = 1
        const val CEILING_MINUTES = 15
        const val OVERSPEND_MINUTES = 9
        const val NEAR_ZERO_SECONDS = 30
        const val HOURS = 2
    }
}
