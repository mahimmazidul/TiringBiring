package com.mahimmazidul.tiringbiring.core.domain.time

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

interface ClockProvider {
    fun now(): Instant
    fun zone(): ZoneId

    fun zonedNow(): ZonedDateTime = now().atZone(zone())

    fun today(): LocalDate = zonedNow().toLocalDate()

    fun localTime(): LocalTime = zonedNow().toLocalTime()
}

class SystemClockProvider(
    private val clock: Clock = Clock.systemDefaultZone(),
) : ClockProvider {

    override fun now(): Instant = clock.instant()

    override fun zone(): ZoneId = clock.zone
}
