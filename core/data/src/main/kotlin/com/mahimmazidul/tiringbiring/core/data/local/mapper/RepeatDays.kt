package com.mahimmazidul.tiringbiring.core.data.local.mapper

import java.time.DayOfWeek

/**
 * Repeat days travel as "1,5" — ISO day numbers, so Monday is 1 in every language and every
 * calendar. Anything unparseable is dropped rather than guessed at.
 */
fun encodeRepeatDays(days: Set<DayOfWeek>): String =
    days.sortedBy { it.value }.joinToString(separator = ",") { it.value.toString() }

fun decodeRepeatDays(raw: String): Set<DayOfWeek> = raw
    .split(',')
    .mapNotNull { part -> part.trim().toIntOrNull() }
    .mapNotNull { value -> DayOfWeek.entries.firstOrNull { it.value == value } }
    .toSet()
