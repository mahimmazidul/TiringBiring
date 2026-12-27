package com.mahimmazidul.tiringbiring.feature.timers.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import androidx.compose.ui.text.style.TextOverflow
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.SegmentedPills
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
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
    val scroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(scroll)
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Spacer(modifier = Modifier.height(spacing.sm))

        PageIntro(
            kicker = stringResource(R.string.timers_kicker),
            title = stringResource(R.string.timers_heading),
            accent = stringResource(R.string.timers_heading_accent),
            description = stringResource(R.string.timers_subtitle),
        )

        val modeLabels = TimerMode.entries.map { mode -> mode to stringResource(modeLabel(mode)) }.toMap()

        SegmentedPills(
            options = TimerMode.entries,
            selected = uiState.mode,
            onSelect = { mode -> onIntent(TimersIntent.SwitchMode(mode)) },
            label = { mode -> modeLabels.getValue(mode) },
        )

        ProfilePicker(config = uiState.config, isFlow = uiState.isFlow, onIntent = onIntent)

        FocusTargetCard(uiState = uiState, onIntent = onIntent)

        DialCard(uiState = uiState, onIntent = onIntent)

        Text(
            text = pluralStringResource(
                R.plurals.timers_completed_blocks,
                uiState.completedFocusSessions,
                uiState.completedFocusSessions,
            ),
            style = TiringTheme.type.meta,
            color = colors.soft,
        )

        HistorySection(history = uiState.history)

        Spacer(modifier = Modifier.height(BOTTOM_SPACE))
    }
}

/**
 * What the block is for. A focus session is only useful if the time lands on the thing you were
 * avoiding, so the chosen task is booked with the minutes when the phase ends — the timer does
 * the bookkeeping, as Super Productivity does.
 */
@Composable
private fun FocusTargetCard(uiState: TimersUiState, onIntent: (TimersIntent) -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val chosen = uiState.focusTaskTitle

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(
            text = stringResource(R.string.timers_focus_kicker),
            dotColor = colors.accent,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = chosen ?: stringResource(R.string.timers_focus_none),
            style = type.title,
            color = if (chosen == null) colors.faint else colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (uiState.openTasks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.openTasks.forEach { task ->
                    ChoicePill(
                        text = task.title,
                        active = task.id == uiState.focusTaskId,
                        onClick = { onIntent(TimersIntent.FocusOn(task.id)) },
                    )
                }
            }

            if (uiState.focusTaskId != null) {
                Spacer(modifier = Modifier.height(6.dp))
                PillButton(
                    onClick = { onIntent(TimersIntent.FocusOn(null)) },
                    style = PillStyle.Ghost,
                    size = PillSize.Small,
                ) {
                    Text(
                        text = stringResource(R.string.timers_focus_clear),
                        color = colors.soft,
                    )
                }
            }
        }
    }
}

@Composable
private fun DialCard(uiState: TimersUiState, onIntent: (TimersIntent) -> Unit) {
    val colors = TiringTheme.colors
    val clock = formatClock(uiState.flowBreakRemaining ?: uiState.clock)

    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Kicker(text = dialLabel(uiState), color = colors.accent)
                PillChip(text = stringResource(modeLabel(uiState.mode)))
            }

            TimerDial(
                clock = clock,
                phaseLabel = phaseCaption(uiState),
                progress = uiState.progress,
                isRunning = uiState.isRunning,
                roundsDone = uiState.completedFocusSessions,
            )

            BudgetLine(uiState = uiState)

            DialControls(uiState = uiState, onIntent = onIntent)
        }
    }
}

/** Start or pause is the loud one; everything else stays a small pill underneath. */
@Composable
private fun DialControls(uiState: TimersUiState, onIntent: (TimersIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillButton(
            onClick = { onIntent(if (uiState.isRunning) TimersIntent.Pause else TimersIntent.Start) },
            style = PillStyle.Accent,
            size = PillSize.Large,
            modifier = Modifier.weight(WEIGHT_FILL),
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
            PillButton(onClick = { onIntent(TimersIntent.TakeBreak) }, style = PillStyle.Primary) {
                Text(text = stringResource(R.string.timers_take_break))
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PillButton(
            onClick = { onIntent(TimersIntent.Skip) },
            style = PillStyle.Outline,
            size = PillSize.Small,
        ) {
            Text(text = stringResource(R.string.timers_skip))
        }
        PillButton(
            onClick = { onIntent(TimersIntent.Reset) },
            style = PillStyle.Outline,
            size = PillSize.Small,
        ) {
            Text(text = stringResource(R.string.timers_reset))
        }
    }
}

/**
 * Three shapes cover most days. Anything else is dialled in on the settings screen, and the
 * saved profile comes back here as the selected chip. Flow has no profile to pick.
 */
@Composable
private fun ProfilePicker(config: PomodoroConfig, isFlow: Boolean, onIntent: (TimersIntent) -> Unit) {
    val profiles = listOf(
        PomodoroConfig(focusMinutes = 25, shortBreakMinutes = 5),
        PomodoroConfig(focusMinutes = 50, shortBreakMinutes = 10),
        PomodoroConfig(focusMinutes = 90, shortBreakMinutes = 20),
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        profiles.forEach { profile ->
            ChoicePill(
                text = stringResource(
                    R.string.timers_profile_chip,
                    profile.focusMinutes,
                    profile.shortBreakMinutes,
                ),
                active = !isFlow &&
                    config.focusMinutes == profile.focusMinutes &&
                    config.shortBreakMinutes == profile.shortBreakMinutes,
                onClick = { onIntent(TimersIntent.ApplyProfile(profile)) },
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
        style = TiringTheme.type.meta,
        color = if (uiState.isFlow) colors.leaf else colors.faint,
    )
}

@Composable
private fun HistorySection(history: List<TimerSession>) {
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Kicker(text = stringResource(R.string.timers_history_title))

        if (history.isEmpty()) {
            Text(
                text = stringResource(R.string.timers_history_empty),
                style = TiringTheme.type.meta,
                color = colors.faint,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
                    .padding(18.dp),
            )
            return@Column
        }

        PaperCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
        ) {
            history.take(HISTORY_LIMIT).forEach { session ->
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
private fun phaseCaption(uiState: TimersUiState): String = when {
    uiState.isRunning -> stringResource(R.string.timers_running)
    uiState.progress > EMPTY_PROGRESS -> stringResource(R.string.timers_paused)
    else -> stringResource(R.string.timers_ready)
}

@Composable
private fun phaseLabel(phase: PomodoroPhase): String = stringResource(
    when (phase) {
        PomodoroPhase.FOCUS -> R.string.timers_phase_focus
        PomodoroPhase.SHORT_BREAK -> R.string.timers_phase_short_break
        PomodoroPhase.LONG_BREAK -> R.string.timers_phase_long_break
    },
)

private fun modeLabel(mode: TimerMode): Int = when (mode) {
    TimerMode.POMODORO -> R.string.timers_mode_pomodoro
    TimerMode.FLOW -> R.string.timers_mode_flow
}

private fun formatClock(duration: Duration): String {
    val totalSeconds = duration.seconds.coerceAtLeast(0)
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE

    return "%02d:%02d".format(minutes, seconds)
}

private fun formatMinutes(duration: Duration): String = "${duration.toMinutes()} min"

private const val SECONDS_PER_MINUTE = 60
private const val EMPTY_PROGRESS = 0f
private const val HISTORY_LIMIT = 6
private const val WEIGHT_FILL = 1f
private val BOTTOM_SPACE = 120.dp

@Preview(name = "Timers — pomodoro", showBackground = true)
@Composable
private fun TimersScreenPomodoroPreview() {
    TiringBiringTheme(themeMode = ThemeMode.LIGHT) {
        TimersScreen(
            uiState = TimersUiState(
                phase = PomodoroPhase.FOCUS,
                remaining = Duration.ofMinutes(18).plusSeconds(42),
                total = Duration.ofMinutes(25),
                isRunning = true,
                completedFocusSessions = 2,
            ),
            onIntent = {},
        )
    }
}

@Preview(name = "Timers — flow", showBackground = true)
@Composable
private fun TimersScreenFlowPreview() {
    val now = Instant.now()
    TiringBiringTheme(themeMode = ThemeMode.DARK) {
        TimersScreen(
            uiState = TimersUiState(
                mode = TimerMode.FLOW,
                isRunning = true,
                flowElapsed = Duration.ofMinutes(37),
                flowBudget = Duration.ofMinutes(7),
                completedFocusSessions = 1,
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
