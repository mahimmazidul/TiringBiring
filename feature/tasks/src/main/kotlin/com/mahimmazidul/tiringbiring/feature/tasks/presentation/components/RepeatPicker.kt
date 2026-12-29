package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.DayOfWeekChips
import com.mahimmazidul.tiringbiring.core.ui.components.StepperPair
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/**
 * How a task comes back, as five chips and the numbers behind whichever chip is lit: once, every
 * day, certain days of the week, every n-th day, or a run followed by a rest. The last two are the
 * ones a weekday picker cannot say — "every third day" and "three days on, two off" are not days
 * of the week, they are counts, and a life full of gyms and prescriptions is made of them.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepeatPicker(
    rule: RepeatRule,
    onChange: (RepeatRule) -> Unit,
    modifier: Modifier = Modifier,
) {
    val kind = kindOf(rule)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
            verticalArrangement = Arrangement.spacedBy(CHIP_GAP),
        ) {
            RepeatKind.entries.forEach { option ->
                ChoicePill(
                    text = kindLabel(option),
                    active = option == kind,
                    onClick = { onChange(ruleFor(option, rule)) },
                )
            }
        }

        when (kind) {
            RepeatKind.WEEKDAYS -> DayOfWeekChips(
                selected = (rule as? RepeatRule.Weekdays)?.days ?: emptySet(),
                onToggle = { day -> onChange(withDayToggled(rule, day)) },
            )

            RepeatKind.EVERY -> EveryDaysStepper(
                days = (rule as? RepeatRule.Every)?.days ?: FIRST_STEP,
                onChange = onChange,
            )

            RepeatKind.CYCLE -> CycleSteppers(
                cycle = rule as? RepeatRule.Cycle ?: RepeatRule.Cycle(RUN_DAYS, REST_DAYS),
                onChange = onChange,
            )

            RepeatKind.ONCE, RepeatKind.DAILY -> Text(
                text = stringResource(R.string.tasks_repeat_counted_hint),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.faint,
            )
        }
    }
}

/** The words a rule wears on a row, a chip and a calendar cell: short, and in the phone's own tongue. */
@Composable
fun repeatWords(rule: RepeatRule): String = when (rule) {
    RepeatRule.Once -> stringResource(R.string.tasks_repeat_never)
    is RepeatRule.Weekdays -> weekdayWords(rule.days)
    is RepeatRule.Every ->
        if (rule.days == DAILY_STEP) {
            stringResource(R.string.tasks_repeat_daily)
        } else {
            stringResource(R.string.tasks_repeat_every_days, rule.days)
        }

    is RepeatRule.Cycle -> stringResource(R.string.tasks_repeat_cycle, rule.on, rule.off)
}

/** "Mon, Fri" — the days are the phone's own words, not the app's. */
fun weekdayWords(days: Set<DayOfWeek>): String = days
    .sortedBy { day -> day.value }
    .joinToString(separator = ", ") { day ->
        day.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    }

@Composable
private fun kindLabel(kind: RepeatKind): String = when (kind) {
    RepeatKind.ONCE -> stringResource(R.string.tasks_repeat_kind_once)
    RepeatKind.DAILY -> stringResource(R.string.tasks_repeat_kind_daily)
    RepeatKind.WEEKDAYS -> stringResource(R.string.tasks_repeat_kind_weekdays)
    RepeatKind.EVERY -> stringResource(R.string.tasks_repeat_kind_every)
    RepeatKind.CYCLE -> stringResource(R.string.tasks_repeat_kind_cycle)
}

/** Ticking the day a rule already has takes it off; emptying the set is the same as choosing once. */
private fun withDayToggled(rule: RepeatRule, day: DayOfWeek): RepeatRule {
    val current = (rule as? RepeatRule.Weekdays)?.days ?: emptySet()
    val next = if (day in current) current - day else current + day
    return if (next.isEmpty()) RepeatRule.Once else RepeatRule.Weekdays(next)
}

@Composable
private fun EveryDaysStepper(days: Int, onChange: (RepeatRule) -> Unit) {
    StepperPair(
        title = stringResource(R.string.tasks_repeat_every_days, days),
        hint = stringResource(R.string.tasks_repeat_every_hint),
        onDecrease = { onChange(RepeatRule.Every((days - 1).coerceAtLeast(DAILY_STEP + 1))) },
        onIncrease = { onChange(RepeatRule.Every((days + 1).coerceAtMost(RepeatRule.MAX_STEP_DAYS))) },
        decreaseLabel = STEP_BACK_LABEL,
        increaseLabel = STEP_FORWARD_LABEL,
    )
}

/** Two counters, one run and one rest, because a cycle is the pair of them and never one alone. */
@Composable
private fun CycleSteppers(cycle: RepeatRule.Cycle, onChange: (RepeatRule) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CHIP_GAP)) {
        StepperPair(
            title = stringResource(R.string.tasks_repeat_cycle_on, cycle.on),
            hint = stringResource(R.string.tasks_repeat_cycle_hint),
            onDecrease = { onChange(cycle.copy(on = (cycle.on - 1).coerceAtLeast(DAILY_STEP))) },
            onIncrease = {
                onChange(cycle.copy(on = (cycle.on + 1).coerceAtMost(RepeatRule.MAX_STEP_DAYS - cycle.off)))
            },
            decreaseLabel = STEP_BACK_LABEL,
            increaseLabel = STEP_FORWARD_LABEL,
        )
        StepperPair(
            title = stringResource(R.string.tasks_repeat_cycle_off, cycle.off),
            onDecrease = { onChange(cycle.copy(off = (cycle.off - 1).coerceAtLeast(DAILY_STEP))) },
            onIncrease = {
                onChange(cycle.copy(off = (cycle.off + 1).coerceAtMost(RepeatRule.MAX_STEP_DAYS - cycle.on)))
            },
            decreaseLabel = STEP_BACK_LABEL,
            increaseLabel = STEP_FORWARD_LABEL,
        )
    }
}

private const val DAILY_STEP = 1
private const val FIRST_STEP = 2
private const val RUN_DAYS = 3
private const val REST_DAYS = 2
private const val STEP_BACK_LABEL = "−1d"
private const val STEP_FORWARD_LABEL = "+1d"
private val CHIP_GAP = 8.dp
