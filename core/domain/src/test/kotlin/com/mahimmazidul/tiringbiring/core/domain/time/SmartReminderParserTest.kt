@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.jupiter.api.Test

class SmartReminderParserTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val now = LocalDateTime.of(2026, 12, 25, 10, 0).atZone(zone)

    @Test
    fun `a duration counts from now`() {
        val parsed = checkNotNull(SmartReminderParser.parse("stretch in 20 minutes", now))

        assertThat(parsed.title).isEqualTo("Stretch")
        assertThat(parsed.remindAt).isEqualTo(now.plusMinutes(20).toInstant())
        assertThat(parsed.matchedTime).isTrue()
    }

    @Test
    fun `tomorrow with a clock time keeps both`() {
        val parsed = checkNotNull(SmartReminderParser.parse("call mum tomorrow at 6pm", now))

        assertThat(parsed.title).isEqualTo("Call mum")
        assertThat(parsed.remindAt).isEqualTo(LocalDateTime.of(2026, 12, 26, 18, 0).atZone(zone).toInstant())
    }

    @Test
    fun `a time already gone today moves to tomorrow`() {
        val parsed = checkNotNull(SmartReminderParser.parse("water the plants at 7am", now))

        assertThat(parsed.remindAt).isEqualTo(LocalDateTime.of(2026, 12, 26, 7, 0).atZone(zone).toInstant())
    }

    @Test
    fun `no time falls back to nine in the morning`() {
        val parsed = checkNotNull(SmartReminderParser.parse("renew the library books tomorrow", now))

        assertThat(parsed.matchedTime).isFalse()
        assertThat(parsed.remindAt).isEqualTo(LocalDateTime.of(2026, 12, 26, 9, 0).atZone(zone).toInstant())
    }

    @Test
    fun `a weekday resolves to the next occurrence`() {
        val parsed = checkNotNull(SmartReminderParser.parse("dentist Monday 9:30am", now))

        assertThat(parsed.remindAt).isEqualTo(LocalDateTime.of(2026, 12, 28, 9, 30).atZone(zone).toInstant())
    }

    @Test
    fun `daily keeps the repeat and strips the word`() {
        val parsed = checkNotNull(SmartReminderParser.parse("every day at 8pm take the tablet", now))

        assertThat(parsed.repeat).isEqualTo(ReminderRepeat.DAILY)
        assertThat(parsed.title).isEqualTo("Take the tablet")
        assertThat(parsed.remindAt).isEqualTo(LocalDateTime.of(2026, 12, 25, 20, 0).atZone(zone).toInstant())
    }

    @Test
    fun `noon is midday`() {
        val parsed = checkNotNull(SmartReminderParser.parse("lunch with Rafi at noon", now))

        assertThat(parsed.remindAt).isEqualTo(LocalDateTime.of(2026, 12, 25, 12, 0).atZone(zone).toInstant())
    }

    @Test
    fun `a blank line is not a reminder`() {
        assertThat(SmartReminderParser.parse("   ", now)).isNull()
    }

    @Test
    fun `an empty title gets a fallback`() {
        val parsed = checkNotNull(SmartReminderParser.parse("tomorrow", now))

        assertThat(parsed.title).isEqualTo("Reminder")
    }
}
