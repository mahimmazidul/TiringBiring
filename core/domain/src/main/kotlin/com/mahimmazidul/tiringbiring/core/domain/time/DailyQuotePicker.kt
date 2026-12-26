package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import java.time.LocalDate

/**
 * The daily quote is a stable function of the calendar date, not of the clock or of how many
 * times the app was opened: everyone on the same day sees the same line, and the line only
 * changes when the date does. `floorMod` keeps the index positive for dates before 1970.
 */
object DailyQuotePicker {

    fun indexFor(date: LocalDate, poolSize: Int): Int {
        if (poolSize <= 0) return NO_INDEX
        return Math.floorMod(date.toEpochDay(), poolSize.toLong()).toInt()
    }

    fun pick(quotes: List<Quote>, date: LocalDate): Quote? =
        quotes.getOrNull(indexFor(date, quotes.size))

    /** The curated pool when there is one, otherwise the whole library. */
    fun pool(quotes: List<Quote>): List<Quote> {
        val curated = quotes.filter(Quote::isDailyRotation)
        return curated.ifEmpty { quotes }
    }

    private const val NO_INDEX = 0
}
