package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import java.time.LocalDate

/**
 * The chips the repeat picker offers. They are not the rules themselves: "Every day" is a count of
 * one, and a weekday set that has been emptied is no rule at all, so the picker needs to remember
 * which chip is lit even when two chips would produce the same rule.
 */
internal enum class RepeatKind {
    ONCE,
    DAILY,
    WEEKDAYS,
    EVERY,
    CYCLE,
}

/** Which chip a rule lights. */
internal fun kindOf(rule: RepeatRule): RepeatKind = when (rule) {
    RepeatRule.Once -> RepeatKind.ONCE
    is RepeatRule.Weekdays -> RepeatKind.WEEKDAYS
    is RepeatRule.Every -> if (rule.days == DAILY_STEP) RepeatKind.DAILY else RepeatKind.EVERY
    is RepeatRule.Cycle -> RepeatKind.CYCLE
}

/**
 * The rule a chip means when it is tapped, keeping whatever numbers the task already had so that
 * tapping away and back does not silently rewrite "every fourth day" as "every second day".
 * A weekday set starts on the day you are standing on, which is the day people mean.
 */
internal fun ruleFor(kind: RepeatKind, current: RepeatRule): RepeatRule = when (kind) {
    RepeatKind.ONCE -> RepeatRule.Once
    RepeatKind.DAILY -> RepeatRule.Every(DAILY_STEP)
    RepeatKind.WEEKDAYS -> current as? RepeatRule.Weekdays
        ?: RepeatRule.Weekdays(setOf(LocalDate.now().dayOfWeek))
    RepeatKind.EVERY -> RepeatRule.Every(
        (current as? RepeatRule.Every)?.days?.coerceAtLeast(DAILY_STEP + 1) ?: FIRST_STEP,
    )
    RepeatKind.CYCLE -> current as? RepeatRule.Cycle ?: RepeatRule.Cycle(RUN_DAYS, REST_DAYS)
}

private const val DAILY_STEP = 1
private const val FIRST_STEP = 2
private const val RUN_DAYS = 3
private const val REST_DAYS = 2
