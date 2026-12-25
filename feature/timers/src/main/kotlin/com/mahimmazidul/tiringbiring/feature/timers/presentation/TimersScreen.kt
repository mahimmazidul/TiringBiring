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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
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
            .background(Brush.verticalGradient(listOf(colors.gradientStart, colors.gradientEnd)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        Text(
            text = stringResource(R.string.timers_title),
            style = TiringTheme.typography.displaySmall,
            color = colors.ink,
        )

        Text(
            text = stringResource(R.string.timers_subtitle),
            style = TiringTheme.typography.bodyMedium,
            color = colors.mist,
        )

        Spacer(modifier = Modifier.height(spacing.xl))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TimerDial(
                clock = formatClock(uiState.remaining),
                phaseLabel = phaseLabel(uiState.phase),
                progress = uiState.progress,
                isRunning = uiState.isRunning,
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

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
            onClick = {
                onIntent(if (uiState.isRunning) TimersIntent.Pause else TimersIntent.Start)
            },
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
private fun phaseLabel(phase: PomodoroPhase): String = stringResource(
    when (phase) {
        PomodoroPhase.FOCUS -> R.string.timers_phase_focus
        PomodoroPhase.SHORT_BREAK -> R.string.timers_phase_short_break
        PomodoroPhase.LONG_BREAK -> R.string.timers_phase_long_break
    },
)

private fun formatClock(remaining: Duration): String {
    val totalSeconds = remaining.seconds.coerceAtLeast(0)
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return "%02d:%02d".format(minutes, seconds)
}

private const val SECONDS_PER_MINUTE = 60
private const val EMPTY_PROGRESS = 0f

@Preview(name = "Timers — running", showBackground = true)
@Composable
private fun TimersScreenPreview() {
    val now = Instant.now()
    TiringBiringTheme {
        TimersScreen(
            uiState = TimersUiState(
                phase = PomodoroPhase.FOCUS,
                remaining = Duration.ofMinutes(18).plusSeconds(42),
                total = Duration.ofMinutes(25),
                isRunning = true,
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
                    TimerSession(
                        id = "2",
                        phase = PomodoroPhase.SHORT_BREAK,
                        startedAt = now.minusSeconds(300),
                        endedAt = now,
                        planned = Duration.ofMinutes(5),
                        actual = Duration.ofMinutes(3),
                        wasCompleted = false,
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
