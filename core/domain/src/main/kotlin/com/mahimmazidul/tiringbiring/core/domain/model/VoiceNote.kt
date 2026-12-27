package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

/**
 * A recording kept with a task — the thought you had while walking, attached to the thing it was
 * about. The audio is a file in the app's own directory; this is the row that points at it.
 */
data class VoiceNote(
    val id: String,
    val taskId: String,
    val filePath: String,
    val durationMillis: Long,
    val createdAt: Instant,
)
