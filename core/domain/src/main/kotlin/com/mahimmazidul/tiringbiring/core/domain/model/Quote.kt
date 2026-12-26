package com.mahimmazidul.tiringbiring.core.domain.model

/**
 * One line worth keeping. [isDailyRotation] marks the curated pool the daily card draws from;
 * everything else is only reachable through the library.
 */
data class Quote(
    val id: Int,
    val text: String,
    val author: String,
    val category: String,
    val isDailyRotation: Boolean = false,
    val isFavourite: Boolean = false,
)
