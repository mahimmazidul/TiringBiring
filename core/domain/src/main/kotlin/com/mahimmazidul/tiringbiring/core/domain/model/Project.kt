package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

/**
 * A box a few tasks live in, so "Q1 planning" can say 3 of 7 without becoming a project manager.
 * The tint is an index into the app's five chip tints, not a colour: a project wears sage, sand,
 * clay, slate or moss and nothing else.
 */
data class Project(
    val id: String,
    val name: String,
    val tint: Int = 0,
    val sortIndex: Double = 0.0,
    val createdAt: Instant,
    val updatedAt: Instant,
)
