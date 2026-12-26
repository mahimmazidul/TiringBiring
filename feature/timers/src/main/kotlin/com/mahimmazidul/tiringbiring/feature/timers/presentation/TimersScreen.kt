package com.mahimmazidul.tiringbiring.feature.timers.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.timers.R
import com.mahimmazidul.tiringbiring.feature.timers.presentation.components.SessionRow
import com.mahimmazidul.tiringbiring.feature.timers.presentation.components.TimerDial
import java.time.Duration
import java.time.Instant

@Composable
fun TimersScreen(
    uiState: TimersUiState,
    onIntent: (TimersIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        PageIntro(
            eyebrow = stringResource(R.string.timers_title),
            title = stringResource(R.string.timers_phase_focus),
            description = stringResource(R.string.timers_subtitle),
        )

        Spacer(modifier = Modifier.height(spacing.md))

        ModePicker(mode = uiState.mode, onIntent = onIntent)

        Spacer(modifier = Modifier.height(spacing.sm))

        ProfilePicker(config = uiState.config, onIntent = onIntent)

        Spacer(modifier = Modifier.height(spacing.lg))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TimerDial(
                clock = formatClock(uiState.flowBreakRemaining ?: uiState.clock),
                phaseLabel = dialLabel(uiState),
                progress = uiState.progress,
                isRunning = uiState.isRunning,
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        BudgetLine(uiState = uiState)

        Spacer(modifier = Modifier.height(spacing.md))

        DialControls(uiState = uiState, onIntent = onIntent)

        Spacer(modifier = Modifier.height(spacing.md))

        Text(
            text = pluralStringResource(
                R.plurals.timers_completed_blocks,
                uiState.completedFocusSessions,
                uiState.completedFocusSessions,
            ),
            style = TiringTheme.typography.labelMedium,
            color = colors.mist,
        )

        Spacer(modifier = Modifier.height(spacing.lg))

        HistorySection(history = uiState.history)
    }
}

@Composable
private fun ModePicker(
    mode: TimerMode,
    onIntent: (TimersIntent) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        FilterChip(
            selected = mode == TimerMode.POMODORO,
            onClick = { onIntent(TimersIntent.SwitchMode(TimerMode.POMODORO)) },
            label = { Text(text = stringResource(R.string.timers_mode_pomodoro)) },
        )

        FilterChip(
            selected = mode == TimerMode.FLOW,
            onClick = { onIntent(TimersIntent.SwitchMode(TimerMode.FLOW)) },
            label = { Text(text = stringResource(R.string.timers_mode_flow)) },
        )
    }
}

/**
 * Three shapes cover most days. Anything else is dialled in on the settings screen, and the
 * saved profile comes back here as the selected chip.
 */
@Composable
private fun ProfilePicker(config: PomodoroConfig, onIntent: (TimersIntent) -> Unit) {
    val profiles = listOf(
        PomodoroConfig(focusMinutes = 25, shortBreakMinutes = 5),
        PomodoroConfig(focusMinutes = 50, shortBreakMinutes = 10),
        PomodoroConfig(focusMinutes = 90, shortBreakMinutes = 20),
    )

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        profiles.forEach { profile ->
            FilterChip(
                selected = config.focusMinutes == profile.focusMinutes &&
                    config.shortBreakMinutes == profile.shortBreakMinutes,
                onClick = { onIntent(TimersIntent.ApplyProfile(profile)) },
                label = {
                    Text(
                        text = stringResource(
                            R.string.timers_profile_chip,
                            profile.focusMinutes,
                            profile.shortBreakMinutes,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun BudgetLine(uiState: TimersUiState) {
    val colors = TiringTheme.colors

    val text = when {
        uiState.flowBreakRemaining != null -> stringResource(
            R.string.timers_flow_break,
            formatMinutes(uiState.flowBreakRemaining),
        )

        uiState.isFlow -> stringResource(R.string.timers_flow_budget, formatMinutes(uiState.flowBudget))
        else -> stringResource(R.string.timers_flow_hint)
    }

    Text(
        text = text,
        style = TiringTheme.typography.labelMedium,
        color = if (uiState.isFlow) colors.sage else colors.mist,
    )
}

@Composable
private fun DialControls(
    uiState: TimersUiState,
    onIntent: (TimersIntent) -> Unit,
) {
    val spacing = TiringTheme.spacing

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiringButton(
            onClick = { onIntent(if (uiState.isRunning) TimersIntent.Pause else TimersIntent.Start) },
        ) {
            Text(
                text = stringResource(
                    when {
                        uiState.isRunning -> R.string.timers_pause
                        uiState.progress > EMPTY_PROGRESS -> R.string.timers_resume
                        else -> R.string.timers_start
                    },
                ),
            )
        }

        if (uiState.canTakeBreak) {
            TiringButton(onClick = { onIntent(TimersIntent.TakeBreak) }) {
                Text(text = stringResource(R.string.timers_take_break))
            }
        }

        TiringTextButton(onClick = { onIntent(TimersIntent.Skip) }) {
            Text(text = stringResource(R.string.timers_skip))
        }

        TiringTextButton(onClick = { onIntent(TimersIntent.Reset) }) {
            Text(text = stringResource(R.string.timers_reset))
        }
    }
}

@Composable
private fun HistorySection(history: List<TimerSession>) {
    val spacing = TiringTheme.spacing

    if (history.isEmpty()) {
        AnimatedEmptyState(
            title = stringResource(R.string.timers_history_title),
            body = stringResource(R.string.timers_history_empty),
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            text = stringResource(R.string.timers_history_title),
            style = TiringTheme.typography.titleSmall,
            color = TiringTheme.colors.ink,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            contentPadding = PaddingValues(bottom = spacing.xl),
        ) {
            items(items = history, key = TimerSession::id) { session ->
                SessionRow(session = session)
            }
        }
    }
}

@Composable
private fun dialLabel(uiState: TimersUiState): String = when {
    uiState.flowBreakRemaining != null -> stringResource(R.string.timers_phase_break)
    uiState.isFlow -> stringResource(R.string.timers_mode_flow)
    else -> phaseLabel(uiState.phase)
}

@Composable
private fun phaseLabel(phase: PomodoroPhase): String = stringResource(
    when (phase) {
        PomodoroPhase.FOCUS -> R.string.timers_phase_focus
        PomodoroPhase.SHORT_BREAK -> R.string.timers_phase_short_break
        PomodoroPhase.LONG_BREAK -> R.string.timers_phase_long_break
    },
)

private fun formatClock(duration: Duration): String {
    val totalSeconds = duration.seconds.coerceAtLeast(0)
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE

    return "%02d:%02d".format(minutes, seconds)
}

private fun formatMinutes(duration: Duration): String = "${duration.toMinutes()} min"

private const val SECONDS_PER_MINUTE = 60
private const val EMPTY_PROGRESS = 0f

@Preview(name = "Timers — flow", showBackground = true)
@Composable
private fun TimersScreenFlowPreview() {
    val now = Instant.now()
    TiringBiringTheme {
        TimersScreen(
            uiState = TimersUiState(
                mode = TimerMode.FLOW,
                isRunning = true,
                flowElapsed = Duration.ofMinutes(37),
                flowBudget = Duration.ofMinutes(7),
                completedFocusSessions = 2,
                config = PomodoroConfig.Default,
                history = listOf(
                    TimerSession(
                        id = "1",
                        phase = PomodoroPhase.FOCUS,
                        startedAt = now.minusSeconds(1500),
                        endedAt = now,
                        planned = Duration.ofMinutes(25),
                        actual = Duration.ofMinutes(25),
                        wasCompleted = true,
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}

@Preview(name = "Timers — pomodoro", showBackground = true)
@Composable
private fun TimersScreenPomodoroPreview() {
    TiringBiringTheme {
        TimersScreen(
            uiState = TimersUiState(
                phase = PomodoroPhase.FOCUS,
                remaining = Duration.ofMinutes(18).plusSeconds(42),
                total = Duration.ofMinutes(25),
                isRunning = true,
                completedFocusSessions = 1,
            ),
            onIntent = {},
        )
    }
}
