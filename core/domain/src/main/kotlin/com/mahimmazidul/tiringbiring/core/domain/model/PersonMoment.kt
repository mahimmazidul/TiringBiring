package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

data class PersonMoment(
    val id: String,
    val personId: String,
    val kind: MomentKind,
    val occurredAt: Instant,
    val note: String? = null,
)
