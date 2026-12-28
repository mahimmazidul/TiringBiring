package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

/** A word you put on tasks to find them again — Home, Work, Health, Errand. */
data class Tag(
    val id: String,
    val name: String,
    val tint: Int = 0,
    val sortIndex: Double = 0.0,
    val createdAt: Instant,
    val updatedAt: Instant,
)
