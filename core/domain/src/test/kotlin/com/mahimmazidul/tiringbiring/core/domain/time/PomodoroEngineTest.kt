package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroState
import java.time.Duration
import org.junit.jupiter.api.Test

class PomodoroEngineTest {

    private val config = PomodoroConfig.Default

    @Test
    fun `every phase has the configured length`() {
        assertThat(PomodoroEngine.durationOf(PomodoroPhase.FOCUS, config))
            .isEqualTo(Duration.ofMinutes(FOCUS_MINUTES.toLong()))
        assertThat(PomodoroEngine.durationOf(PomodoroPhase.SHORT_BREAK, config))
            .isEqualTo(Duration.ofMinutes(SHORT_BREAK_MINUTES.toLong()))
        assertThat(PomodoroEngine.durationOf(PomodoroPhase.LONG_BREAK, config))
            .isEqualTo(Duration.ofMinutes(LONG_BREAK_MINUTES.toLong()))
    }

    @Test
    fun `a focus block takes a long break only on the configured interval`() {
        assertThat(PomodoroEngine.nextPhase(PomodoroPhase.FOCUS, completedFocusSessions = 1, config = config))
            .isEqualTo(PomodoroPhase.SHORT_BREAK)
        assertThat(PomodoroEngine.nextPhase(PomodoroPhase.FOCUS, completedFocusSessions = 3, config = config))
            .isEqualTo(PomodoroPhase.SHORT_BREAK)
        assertThat(PomodoroEngine.nextPhase(PomodoroPhase.FOCUS, completedFocusSessions = INTERVAL, config = config))
            .isEqualTo(PomodoroPhase.LONG_BREAK)
    }

    @Test
    fun `both break kinds lead back to focus`() {
        assertThat(PomodoroEngine.nextPhase(PomodoroPhase.SHORT_BREAK, completedFocusSessions = 1, config = config))
            .isEqualTo(PomodoroPhase.FOCUS)
        assertThat(PomodoroEngine.nextPhase(PomodoroPhase.LONG_BREAK, completedFocusSessions = INTERVAL, config = config))
            .isEqualTo(PomodoroPhase.FOCUS)
    }

    @Test
    fun `ticking a paused timer changes nothing`() {
        val paused = PomodoroState.start(config)

        val ticked = PomodoroEngine.tick(paused, Duration.ofMinutes(1))

        assertThat(ticked).isEqualTo(paused)
    }

    @Test
    fun `ticking a running timer reduces the remainder and stops at zero`() {
        val running = PomodoroState.start(config).copy(isRunning = true)

        val almostDone = PomodoroEngine.tick(running, Duration.ofMinutes(FOCUS_MINUTES - 1L))
        assertThat(almostDone.remaining).isEqualTo(Duration.ofMinutes(1))

        val finished = PomodoroEngine.tick(almostDone, Duration.ofMinutes(OVERDUE_MINUTES))
        assertThat(finished.remaining).isEqualTo(Duration.ZERO)
        assertThat(finished.isFinished).isTrue()
    }

    @Test
    fun `advancing counts completed focus blocks and resets the clock`() {
        val finishedFocus = PomodoroState.start(config)
            .copy(remaining = Duration.ZERO, isRunning = true)

        val next = PomodoroEngine.advance(finishedFocus, config)

        assertThat(next.phase).isEqualTo(PomodoroPhase.SHORT_BREAK)
        assertThat(next.completedFocusSessions).isEqualTo(1)
        assertThat(next.remaining).isEqualTo(Duration.ofMinutes(SHORT_BREAK_MINUTES.toLong()))
        assertThat(next.isRunning).isFalse()
    }

    @Test
    fun `advancing a break does not count another focus block`() {
        val finishedBreak = PomodoroState(
            phase = PomodoroPhase.SHORT_BREAK,
            remaining = Duration.ZERO,
            completedFocusSessions = 2,
            isRunning = true,
        )

        val next = PomodoroEngine.advance(finishedBreak, config)

        assertThat(next.phase).isEqualTo(PomodoroPhase.FOCUS)
        assertThat(next.completedFocusSessions).isEqualTo(2)
    }

    private companion object {
        const val FOCUS_MINUTES = 25
        const val SHORT_BREAK_MINUTES = 5
        const val LONG_BREAK_MINUTES = 15
        const val INTERVAL = 4
        const val OVERDUE_MINUTES = 30L
    }
}
