@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.ParsedReminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

/**
 * Turns "call mum tomorrow at 6pm" into a title and an instant. Nothing here touches the
 * system clock: the caller passes [now], which is also where the timezone comes from.
 *
 * The order matters. Repeat words are stripped first, then explicit durations ("in 20
 * minutes"), then day words, then a clock time — so "in 20 minutes" is never read as a date.
 */
object SmartReminderParser {

    private val repeatRegex = Regex(
        """\b(every\s+day|daily|every\s+week|weekly|every\s+month|monthly)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val relativeRegex = Regex(
        """\bin\s+(\d{1,3})\s*(minutes?|mins?|m|hours?|hrs?|h|days?|d)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val dayWordRegex = Regex("""\b(today|tomorrow)\b""", RegexOption.IGNORE_CASE)
    private val weekdayRegex = Regex(
        """\b(?:next\s+)?(monday|mon|tuesday|tue|wednesday|wed|thursday|thu|friday|fri|saturday|sat|sunday|sun)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val noonRegex = Regex("""\b(noon|midday|midnight)\b""", RegexOption.IGNORE_CASE)
    private val clockRegex = Regex(
        """\b(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm)\b|\b(?:at\s+)(\d{1,2})(?::(\d{2}))?\b""",
        RegexOption.IGNORE_CASE,
    )
    private val whitespaceRegex = Regex("""\s+""")

    fun parse(input: String, now: ZonedDateTime): ParsedReminder? {
        if (input.isBlank()) return null

        val draft = Draft(input)
        val repeat = draft.takeRepeat()

        val relative = draft.takeRelative(now)
        val target = relative?.atZone(now.zone)
        val date = target?.toLocalDate() ?: draft.takeDate(now.toLocalDate()) ?: now.toLocalDate()
        val time = target?.toLocalTime() ?: draft.takeTime()

        val remindAt = resolveInstant(
            date = date,
            time = time,
            repeat = repeat,
            now = now,
            skipRollover = target != null,
        )

        return ParsedReminder(
            title = draft.title(),
            remindAt = remindAt,
            repeat = repeat,
            matchedTime = time != null,
        )
    }

    private fun resolveInstant(
        date: LocalDate,
        time: LocalTime?,
        repeat: ReminderRepeat,
        now: ZonedDateTime,
        skipRollover: Boolean,
    ): java.time.Instant {
        val resolvedTime = time ?: DEFAULT_TIME
        var candidate = ZonedDateTime.of(date, resolvedTime, now.zone)

        if (!skipRollover && time == null && !candidate.isAfter(now)) {
            candidate = candidate.plusDays(1)
        }
        if (!skipRollover && time != null && !candidate.isAfter(now)) {
            candidate = candidate.plusDays(1)
        }

        return candidate.toInstant()
    }

    private fun Draft.takeRepeat(): ReminderRepeat {
        val match = repeatRegex.find(text) ?: return ReminderRepeat.NONE
        consume(match)

        return when (match.value.lowercase().replace(whitespaceRegex, " ").trim()) {
            "daily", "every day" -> ReminderRepeat.DAILY
            "weekly", "every week" -> ReminderRepeat.WEEKLY
            "monthly", "every month" -> ReminderRepeat.MONTHLY
            else -> ReminderRepeat.NONE
        }
    }

    private fun Draft.takeRelative(now: ZonedDateTime): java.time.Instant? {
        val match = relativeRegex.find(text) ?: return null
        consume(match)

        val amount = match.groupValues[1].toLongOrNull() ?: return null
        val unit = match.groupValues[2].lowercase()

        return when {
            unit.startsWith("h") -> now.plusHours(amount).toInstant()
            unit.startsWith("d") -> now.plusDays(amount).toInstant()
            else -> now.plusMinutes(amount).toInstant()
        }
    }

    private fun Draft.takeDate(today: LocalDate): LocalDate? {
        dayWordRegex.find(text)?.let { match ->
            consume(match)
            return when (match.value.lowercase()) {
                "tomorrow" -> today.plusDays(1)
                else -> today
            }
        }

        weekdayRegex.find(text)?.let { match ->
            consume(match)
            val day = dayOf(match.value.lowercase().replace("next ", ""))
            return today.with(TemporalAdjusters.nextOrSame(day))
        }

        return null
    }

    private fun Draft.takeTime(): LocalTime? {
        noonRegex.find(text)?.let { match ->
            consume(match)
            return when (match.value.lowercase()) {
                "midnight" -> LocalTime.MIDNIGHT
                else -> LocalTime.NOON
            }
        }

        val match = clockRegex.find(text) ?: return null
        consume(match)

        val hourText = match.groupValues[1].ifEmpty { match.groupValues[4] }
        val minuteText = match.groupValues[2].ifEmpty { match.groupValues[5] }
        val meridiem = match.groupValues[3].lowercase()

        val hour = hourText.toIntOrNull() ?: return null
        val minute = minuteText.toIntOrNull() ?: 0

        return runCatching { LocalTime.of(applyMeridiem(hour, meridiem), minute) }.getOrNull()
    }

    private fun applyMeridiem(hour: Int, meridiem: String): Int = when {
        meridiem == "pm" && hour < NOON_HOUR -> hour + NOON_HOUR
        meridiem == "am" && hour == NOON_HOUR -> 0
        else -> hour
    }

    private fun dayOf(word: String): DayOfWeek = when (word.take(3)) {
        "mon" -> DayOfWeek.MONDAY
        "tue" -> DayOfWeek.TUESDAY
        "wed" -> DayOfWeek.WEDNESDAY
        "thu" -> DayOfWeek.THURSDAY
        "fri" -> DayOfWeek.FRIDAY
        "sat" -> DayOfWeek.SATURDAY
        else -> DayOfWeek.SUNDAY
    }

    /** A string being eaten from the front as each phrase is recognised. */
    private class Draft(original: String) {
        var text: String = original.trim()

        fun consume(match: MatchResult) {
            text = text.removeRange(match.range).replace(whitespaceRegex, " ").trim()
        }

        fun title(): String = text
            .replace(whitespaceRegex, " ")
            .trim()
            .trim(',', '.', '-', ':', ';')
            .trim()
            .replaceFirstChar { it.uppercase() }
            .ifEmpty { DEFAULT_TITLE }
    }

    private val DEFAULT_TIME: LocalTime = LocalTime.of(DEFAULT_HOUR, 0)
    private const val NOON_HOUR = 12
    private const val DEFAULT_HOUR = 9
    private const val DEFAULT_TITLE = "Reminder"
}
