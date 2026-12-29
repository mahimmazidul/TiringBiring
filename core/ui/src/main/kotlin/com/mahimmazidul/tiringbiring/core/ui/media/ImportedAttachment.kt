package com.mahimmazidul.tiringbiring.core.ui.media

/** A file that has been copied into the app's own directory: what the row says, and where it is. */
data class ImportedAttachment(
    val label: String,
    val path: String,
    val sizeBytes: Long,
)
