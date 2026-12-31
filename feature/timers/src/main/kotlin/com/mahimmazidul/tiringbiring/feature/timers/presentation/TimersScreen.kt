package com.mahimmazidul.tiringbiring.feature.timers.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import androidx.compose.ui.text.style.TextAlign
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.SegmentedPills
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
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
        Spacer(modifier = Modifier.height(spacing.md + LocalChromeTopInset.current))

        PageIntro(
            kicker = focusKicker(uiState),
            title = stringResource(R.string.timers_heading),
            accent = stringResource(R.string.timers_heading_accent),
            breakBeforeAccent = true,
        )

        val modeLabels = TimerMode.entries.map { mode -> mode to stringResource(modeLabel(mode)) }.toMap()

        SegmentedPills(
            options = TimerMode.entries,
            selected = uiState.mode,
            onSelect = { mode -> onIntent(TimersIntent.SwitchMode(mode)) },
            label = { mode -> modeLabels.getValue(mode) },
        )

        DialBlock(uiState = uiState)

        BookedTask(uiState = uiState, onIntent = onIntent)

        DialControls(uiState = uiState, onIntent = onIntent)

        ProfilePicker(config = uiState.config, isFlow = uiState.isFlow, onIntent = onIntent)

        BudgetLine(uiState = uiState)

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
 * avoiding, so the chosen task is booked with the minutes when the phase ends. One pill says
 * which task; the row underneath changes it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookedTask(uiState: TimersUiState, onIntent: (TimersIntent) -> Unit) {
    val colors = TiringTheme.colors
    val chosen = uiState.focusTaskTitle

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (chosen == null) {
            Text(
                text = stringResource(R.string.timers_focus_none),
                style = TiringTheme.type.meta,
                color = colors.faint,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                BookedPill(title = chosen, suffix = bookedSuffix(uiState))
            }
        }

        if (uiState.openTasks.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PILL_GAP, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(PILL_GAP),
            ) {
                ChoicePill(
                    text = stringResource(R.string.timers_focus_clear),
                    active = uiState.focusTaskId == null,
                    onClick = { onIntent(TimersIntent.FocusOn(null)) },
                )
                uiState.openTasks
                    .filterNot { task -> task.id == uiState.focusTaskId }
                    .take(WORK_PILL_LIMIT)
                    .forEach { task ->
                        ChoicePill(
                            text = task.title,
                            active = task.id == uiState.focusTaskId,
                            onClick = { onIntent(TimersIntent.FocusOn(task.id)) },
                        )
                    }
            }
        }
    }
}

/** The dial sits on the paper itself, with nothing around it to compete with the clock. */
@Composable
private fun DialBlock(uiState: TimersUiState) {
    val clock = formatClock(uiState.flowBreakRemaining ?: uiState.clock)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TimerDial(
            clock = clock,
            phaseLabel = dialLabel(uiState),
            stateLabel = dialPhase(uiState),
            progress = uiState.progress,
            isRunning = uiState.isRunning,
            isBreak = uiState.phase != PomodoroPhase.FOCUS || uiState.flowBreakRemaining != null,
        )
    }
}

/**
 * Start or pause is the loud one; ending the session sits beside it, and the two moves that only
 * matter mid-block — skip a phase, take the break flow has earned — stay small underneath.
 */
@Composable
private fun DialControls(uiState: TimersUiState, onIntent: (TimersIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CONTROL_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillButton(
            onClick = { onIntent(if (uiState.isRunning) TimersIntent.Pause else TimersIntent.Start) },
            style = PillStyle.Accent,
            size = PillSize.Large,
            modifier = Modifier.weight(WEIGHT_FILL),
        ) {
            Icon(
                imageVector = if (uiState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(CONTROL_ICON),
            )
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

        PillButton(onClick = { onIntent(TimersIntent.Reset) }, style = PillStyle.Outline) {
            Text(text = stringResource(R.string.timers_reset))
        }
    }

    if (uiState.canTakeBreak || uiState.phase != PomodoroPhase.FOCUS) {
        Row(horizontalArrangement = Arrangement.spacedBy(CONTROL_GAP)) {
            if (uiState.canTakeBreak) {
                PillButton(
                    onClick = { onIntent(TimersIntent.TakeBreak) },
                    style = PillStyle.Outline,
                    size = PillSize.Small,
                ) {
                    Text(text = stringResource(R.string.timers_take_break))
                }
            }
            PillButton(
                onClick = { onIntent(TimersIntent.Skip) },
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.timers_skip))
            }
        }
    }
}

/** The booked task, drawn as the mock draws it: a lifted surface pill with a priority dot. */
@Composable
private fun BookedPill(title: String, suffix: String) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .shadow(elevation = BOOKED_LIFT, shape = PillShape, clip = false)
            .background(colors.card, PillShape)
            .border(Edges.hairline, colors.lineStrong, PillShape)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(BOOKED_DOT)
                .background(colors.ember, CircleShape),
        )
        Text(text = title, style = type.meta.copy(fontSize = BOOKED_TEXT), color = colors.ink)
        if (suffix.isNotEmpty()) {
            Text(text = suffix, style = type.meta.copy(fontSize = BOOKED_SUFFIX_TEXT), color = colors.faint)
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
                text = stringResource(R.string.timers_profile_chip, profile.focusMinutes),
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

        uiState.isFlow && uiState.isRunning ->
            stringResource(R.string.timers_flow_budget, formatMinutes(uiState.flowBudget))

        uiState.isFlow -> stringResource(R.string.timers_flow_hint)
        else -> stringResource(R.string.timers_note)
    }

    Text(
        text = text,
        style = TiringTheme.type.serifSmall,
        color = if (uiState.isFlow) colors.leaf else colors.faint,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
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

/** The word above the clock: what is being timed when it is fresh, what it is doing once it moved. */
/** "· booked 25 min" — how long the block you are about to sit in will be, on the pill itself. */
@Composable
private fun bookedSuffix(uiState: TimersUiState): String =
    if (uiState.total.isZero) "" else stringResource(R.string.timers_booked, uiState.total.toMinutes())

@Composable
private fun dialPhase(uiState: TimersUiState): String = when {
    uiState.isRunning -> stringResource(R.string.timers_running)
    uiState.progress > EMPTY_PROGRESS -> stringResource(R.string.timers_paused)
    else -> stringResource(R.string.timers_ready)
}

/** "Focus · pomodoro 25" — the section, the mode, and the length of the block you are in. */
@Composable
private fun focusKicker(uiState: TimersUiState): String =
    if (uiState.isFlow) {
        stringResource(R.string.timers_kicker_flow)
    } else {
        stringResource(R.string.timers_kicker_pomodoro, uiState.config.focusMinutes)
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
private val PILL_GAP = 8.dp
private const val WORK_PILL_LIMIT = 6
private val BOOKED_DOT = 7.dp
private val BOOKED_LIFT = 2.dp
private val BOOKED_TEXT = 12.5.sp
private val BOOKED_SUFFIX_TEXT = 11.5.sp
private val CONTROL_GAP = 9.dp
private val CONTROL_ICON = 16.dp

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
