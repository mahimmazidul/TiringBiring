package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

/**
 * A file that belongs to a task: the scan of a receipt, a PDF someone sent, a photo of the
 * whiteboard. The copy lives in the app's own files directory, so clearing the Downloads folder or
 * uninstalling another app cannot take it away.
 */
data class TaskAttachment(
    val id: String,
    val taskId: String,
    /** What the row says: usually the file's own name. */
    val label: String,
    /** Path inside the app's files directory. */
    val path: String,
    val sizeBytes: Long,
    val createdAt: Instant,
)
