package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule

/**
 * A task's rule travels in two columns because one of them is older than the other. Weekdays stay
 * where they have always been — "1,5" in `repeat_days` — and the two shapes that came later go in
 * `repeat_rule` as "every:3" and "cycle:3,2".
 *
 * A row that cannot be read is no rule at all, which is the honest reading of a database written
 * by an app that knew less than this one: nothing is guessed at, and nothing is thrown away.
 */
fun decodeRepeatRule(days: String, rule: String): RepeatRule {
    val weekdays = decodeRepeatDays(days)
    if (weekdays.isNotEmpty()) return RepeatRule.Weekdays(weekdays)

    val halves = rule.split(':')
    if (halves.size != HALVES) return RepeatRule.Once
    val numbers = halves[SECOND_HALF].split(',').mapNotNull { part -> part.trim().toIntOrNull() }

    return when (halves[KIND]) {
        KIND_EVERY -> RepeatRule.of(every = numbers.getOrElse(FIRST) { 0 })
        KIND_CYCLE -> RepeatRule.of(
            on = numbers.getOrElse(FIRST) { 0 },
            off = numbers.getOrElse(SECOND) { 0 },
        )

        else -> RepeatRule.Once
    }
}

/** The weekday half of a rule. A count and a cycle store no days, so they write an empty one. */
fun encodeWeekdays(rule: RepeatRule): String =
    if (rule is RepeatRule.Weekdays) encodeRepeatDays(rule.days) else ""

/** The counting half of a rule, as "every:3" or "cycle:3,2". Weekdays and one-offs write nothing. */
fun encodeRepeatRule(rule: RepeatRule): String = when (rule) {
    is RepeatRule.Every -> "$KIND_EVERY:${rule.days}"
    is RepeatRule.Cycle -> "$KIND_CYCLE:${rule.on},${rule.off}"
    RepeatRule.Once -> ""
    is RepeatRule.Weekdays -> ""
}

private const val KIND_EVERY = "every"
private const val KIND_CYCLE = "cycle"
private const val HALVES = 2
private const val KIND = 0
private const val SECOND_HALF = 1
private const val FIRST = 0
private const val SECOND = 1
