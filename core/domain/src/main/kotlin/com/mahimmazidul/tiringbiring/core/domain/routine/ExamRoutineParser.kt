package com.mahimmazidul.tiringbiring.core.domain.routine

import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import javax.inject.Inject

/**
 * One line of a routine that understood itself: a subject, a day, and sometimes a time.
 *
 * [raw] is the line it came from, because the one thing a parser owes a person is the ability to see
 * what it read when it gets something wrong.
 */
data class RoutineRow(
    val subject: String,
    val day: LocalDate,
    val time: LocalTime?,
    val raw: String,
)

/**
 * Turns an exam routine — pasted out of a PDF, a message, or a photograph that has already been read
 * — into rows. Deliberately not a general date parser: it reads what routines actually look like.
 *
 * What it accepts, from the routines this was written against:
 *
 * | on the line                          | read as            |
 * |--------------------------------------|--------------------|
 * | `12/01/2027`, `20-01-2027`, `12.1.27` | day first, 2027   |
 * | `18 Jan 2027`, `22 January 2027`      | named month        |
 * | `১২/০১/২০২৭`, `১৮ জানুয়ারি ২০২৭`       | Bengali numerals   |
 * | `10:00 AM`, `2:00pm`, `10.30`         | a clock            |
 * | `সকাল ১০টা`, `দুপুর ২টা`                | a Bengali clock    |
 *
 * Anything without a date is not a row: headers, page numbers, the board's own name and the word
 * "break" all fall out on their own rather than needing a list of exceptions.
 *
 * Two decisions worth knowing:
 *
 * - **Day first.** `03/04/2027` is 3 April, because that is how the region writes a date. This is
 *   not guessed from the numbers; ambiguity is resolved the way every routine in front of it is.
 * - **A bare early hour is the afternoon.** A school routine that says `2:00` means 14:00; one that
 *   says `10:00` means ten in the morning. Hours up to 7 with no am/pm are read as afternoon.
 *
 * The magic numbers in here are the regular expressions' own group numbers and the arithmetic of a
 * calendar (twelve months, thirty-one days at most, noon at twelve) — they are named where a name
 * helps and left as the grammar's numbering where it does not, which is why the rule is switched off
 * for this class rather than for the module.
 */
@Suppress("MagicNumber")
class ExamRoutineParser @Inject constructor() {

    fun parse(text: String, today: LocalDate = LocalDate.now()): List<RoutineRow> {
        val lines = text.lines()
        // A routine that writes "12 Jan" without a year is about the year it is in, or the one it
        // is about to be in: a routine read in December is almost always January's.
        val yearHint = if (today.monthValue == Month.DECEMBER.value) today.year + 1 else today.year
        return lines.mapNotNull { line -> rowOf(line, yearHint) }
            .sortedWith(compareBy({ it.day }, { it.time ?: LocalTime.MAX }))
    }

    private fun rowOf(line: String, yearHint: Int): RoutineRow? {
        if (line.isBlank()) return null
        val normalised = line.withLatinDigits()
        val day = numericDate(normalised, yearHint) ?: namedDate(normalised, yearHint) ?: return null
        val subject = subjectOf(line, normalised)
        if (subject.isBlank()) return null
        return RoutineRow(subject = subject, day = day, time = timeOf(normalised), raw = line.trim())
    }

    // ── dates ────────────────────────────────────────────────────────────────────────────────────

    private fun numericDate(text: String, yearHint: Int): LocalDate? {
        val match = NUMERIC_DATE.find(text) ?: return null
        val day = match.groupValues[1].toIntOrNull()
        val month = match.groupValues[2].toIntOrNull()
        if (day == null || month == null) return null
        if (month !in 1..MONTHS_IN_YEAR || day !in 1..MAX_DAY_OF_MONTH) return null
        return dateOrNull(yearOf(match.groupValues[3], yearHint), month, day)
    }

    /** A date written as a bare `27` is this century's, not the year 27. */
    private fun yearOf(written: String, yearHint: Int): Int = when {
        written.isEmpty() -> yearHint
        written.length == SHORT_YEAR_LENGTH -> CENTURY + written.toInt()
        else -> written.toInt()
    }

    private fun dateOrNull(year: Int, month: Int, day: Int): LocalDate? =
        runCatching { LocalDate.of(year, month, day) }.getOrNull()

    private fun namedDate(text: String, yearHint: Int): LocalDate? {
        val match = NAME_DATE.find(text) ?: return null
        val month = monthOf(match.groupValues[2]) ?: return null
        val day = dayOf(match)?.takeIf { it in 1..MAX_DAY_OF_MONTH } ?: return null
        val written = match.groupValues[4]
        val year = if (written.isEmpty()) yearHint else written.toInt()
        return dateOrNull(year, month, day)
    }

    /** "12 January" carries the day before the month, "January 12" after it. Either will do. */
    private fun dayOf(match: MatchResult): Int? {
        val before = match.groupValues[1].toIntOrNull()
        val after = match.groupValues[3].toIntOrNull()
        return listOfNotNull(before, after).firstOrNull { it in 1..MAX_DAY_OF_MONTH }
    }

    private fun monthOf(name: String): Int? = ENGLISH_MONTHS[name.lowercase().take(3)]
        ?: BENGALI_MONTHS[name]

    // ── times ───────────────────────────────────────────────────────────────────────────────────

    private fun timeOf(text: String): LocalTime? {
        val bengali = BENGALI_CLOCK.find(text)
        if (bengali != null) return bengaliTimeOf(bengali)

        val match = CLOCK.find(text) ?: return null
        val hour = match.groupValues[1].toIntOrNull()
        val minute = match.groupValues[2].toIntOrNull()
        if (hour == null || minute == null) return null
        val meridiem = match.groupValues[3].replace(".", "").lowercase()
        val resolved = when {
            meridiem.startsWith("p") && hour < MIDDAY -> hour + AFTERNOON_SHIFT
            meridiem.isEmpty() && hour <= MORNING_LIMIT -> hour + AFTERNOON_SHIFT
            else -> hour
        }
        return timeOrNull(resolved, minute)
    }

    /** `দুপুর ২টা` says the part of the day in a word, and the hour as a bare number. */
    private fun bengaliTimeOf(match: MatchResult): LocalTime? {
        val hour = match.groupValues[2].toIntOrNull() ?: return null
        val afternoon = match.groupValues[1] in AFTERNOON_WORDS && hour < MIDDAY
        return timeOrNull(if (afternoon) hour + AFTERNOON_SHIFT else hour, 0)
    }

    private fun timeOrNull(hour: Int, minute: Int): LocalTime? =
        runCatching { LocalTime.of(hour, minute) }.getOrNull()

    // ── the subject is whatever is left ─────────────────────────────────────────────────────────

    /**
     * Everything that is not a date, a weekday or a clock, cut out of the *original* line.
     *
     * The spans come from the digit-normalised copy and are applied to the line as written, so a
     * Bengali subject keeps its own numerals: "পদার্থবিজ্ঞান ১ম পত্র" does not become "1ম পত্র".
     */
    private fun subjectOf(line: String, normalised: String): String {
        val spans = ArrayList<IntRange>()
        listOf(NUMERIC_DATE, NAME_DATE, BENGALI_CLOCK, CLOCK, BENGALI_WEEKDAY, ENGLISH_WEEKDAY)
            .forEach { pattern -> pattern.findAll(normalised).forEach { spans += it.range } }

        val kept = StringBuilder(line)
        spans.forEach { range -> range.forEach { index -> kept.setCharAt(index, ' ') } }
        return kept.toString().replace(WHITESPACE, " ").trim(' ', '-', '–', '—', '.', ',', '\t', '|')
    }

    private fun String.withLatinDigits(): String = buildString(length) {
        for (character in this@withLatinDigits) {
            val index = BENGALI_DIGITS.indexOf(character)
            append(if (index >= 0) LATIN_DIGITS[index] else character)
        }
    }

    private companion object {
        const val BENGALI_DIGITS = "০১২৩৪৫৬৭৮৯"
        const val LATIN_DIGITS = "0123456789"

        /** A two-digit year is this century's: `12.1.27` is 2027, not the year 27. */
        const val CENTURY = 2000
        const val SHORT_YEAR_LENGTH = 2
        const val MONTHS_IN_YEAR = 12
        const val MAX_DAY_OF_MONTH = 31
        const val MIDDAY = 12
        const val AFTERNOON_SHIFT = 12

        /** A bare hour of seven or less, with no am/pm, is the afternoon: `2` is two o'clock. */
        const val MORNING_LIMIT = 7
        val AFTERNOON_WORDS = setOf("দুপুর", "বিকাল", "বিকেল", "সন্ধ্যা", "রাত")
        val WHITESPACE = Regex("\\s{2,}")

        val NUMBERS = Regex("\\d{1,4}")
        val YEAR = Regex("\\b\\d{4}\\b")
        val NUMERIC_DATE = Regex("\\b(\\d{1,2})[/.\\-](\\d{1,2})(?:[/.\\-](\\d{2,4}))?\\b")
        val NAME_DATE = Regex(
            "(?<![\\d\\u0980-\\u09FF])(\\d{1,2})?\\s*" +
                "(?<![\\u0980-\\u09FF])(" +
                "জানুয়ারি|ফেব্রুয়ারি|মার্চ|এপ্রিল|মে|জুন|জুলাই|আগস্ট|সেপ্টেম্বর|অক্টোবর|নভেম্বর|ডিসেম্বর" +
                "|jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?" +
                "|aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)" +
                "(?![\\u0980-\\u09FF])" +
                "\\s*(?:(\\d{1,2})(?!\\d))?(?:,?\\s*(\\d{4})(?!\\d))?",
            RegexOption.IGNORE_CASE,
        )
        val CLOCK = Regex("\\b(\\d{1,2})\\s*[:.](\\d{2})(?:\\s*([ap]\\.?\\s?m\\.?))?", RegexOption.IGNORE_CASE)
        val BENGALI_CLOCK = Regex("(সকাল|দুপুর|বিকাল|বিকেল|সন্ধ্যা|রাত)\\s*(\\d{1,2})\\s*(?:টা|টায়|টার)?")
        val BENGALI_WEEKDAY = Regex("(সোম|মঙ্গল|বুধ|বৃহস্পতি|শুক্র|শনি|রবি)বার")
        val ENGLISH_WEEKDAY = Regex("\\b(mon|tue|wed|thu|fri|sat|sun)[a-z]*\\b", RegexOption.IGNORE_CASE)

        val ENGLISH_MONTHS = mapOf(
            "jan" to 1, "feb" to 2, "mar" to 3, "apr" to 4, "may" to 5, "jun" to 6,
            "jul" to 7, "aug" to 8, "sep" to 9, "oct" to 10, "nov" to 11, "dec" to 12,
        )
        val BENGALI_MONTHS = mapOf(
            "জানুয়ারি" to 1, "ফেব্রুয়ারি" to 2, "মার্চ" to 3, "এপ্রিল" to 4, "মে" to 5, "জুন" to 6,
            "জুলাই" to 7, "আগস্ট" to 8, "সেপ্টেম্বর" to 9, "অক্টোবর" to 10, "নভেম্বর" to 11,
            "ডিসেম্বর" to 12,
        )
    }
}
