@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import java.time.LocalDate
import org.junit.jupiter.api.Test

class DailyQuotePickerTest {

    private val pool = (1..POOL_SIZE).map { id ->
        Quote(id = id, text = "Quote $id", author = "Author $id", category = "Stoicism")
    }

    @Test
    fun `the same date always picks the same index`() {
        val date = LocalDate.of(2026, 12, 25)

        assertThat(DailyQuotePicker.indexFor(date, POOL_SIZE))
            .isEqualTo(DailyQuotePicker.indexFor(date, POOL_SIZE))
    }

    @Test
    fun `the next day moves to the next index`() {
        val today = LocalDate.of(2026, 12, 25)
        val tomorrow = today.plusDays(1)

        assertThat(DailyQuotePicker.indexFor(tomorrow, POOL_SIZE))
            .isEqualTo((DailyQuotePicker.indexFor(today, POOL_SIZE) + 1) % POOL_SIZE)
    }

    @Test
    fun `the index wraps inside the pool`() {
        val date = LocalDate.of(2026, 12, 25)

        assertThat(DailyQuotePicker.indexFor(date, POOL_SIZE)).isAtLeast(0)
        assertThat(DailyQuotePicker.indexFor(date, POOL_SIZE)).isLessThan(POOL_SIZE)
    }

    @Test
    fun `dates before the epoch stay positive`() {
        val index = DailyQuotePicker.indexFor(LocalDate.of(1960, 1, 1), POOL_SIZE)

        assertThat(index).isAtLeast(0)
        assertThat(index).isLessThan(POOL_SIZE)
    }

    @Test
    fun `an empty pool picks nothing`() {
        assertThat(DailyQuotePicker.pick(emptyList(), LocalDate.of(2026, 12, 25))).isNull()
    }

    @Test
    fun `the curated rotation wins over the full library`() {
        val curated = pool.take(CURATED_SIZE).map { it.copy(isDailyRotation = true) }

        val chosenPool = DailyQuotePicker.pool(curated + pool)

        assertThat(chosenPool).hasSize(CURATED_SIZE)
    }

    @Test
    fun `without a curated rotation the library is used`() {
        assertThat(DailyQuotePicker.pool(pool)).hasSize(POOL_SIZE)
    }

    @Test
    fun `the picked quote matches the index`() {
        val date = LocalDate.of(2026, 12, 25)
        val expected = pool[DailyQuotePicker.indexFor(date, POOL_SIZE)]

        assertThat(DailyQuotePicker.pick(pool, date)).isEqualTo(expected)
    }

    private companion object {
        const val POOL_SIZE = 7
        const val CURATED_SIZE = 3
    }
}
