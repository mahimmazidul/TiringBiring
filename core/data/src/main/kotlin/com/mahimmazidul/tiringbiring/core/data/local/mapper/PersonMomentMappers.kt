package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import java.time.Instant

fun PersonMomentEntity.toDomain(): PersonMoment = PersonMoment(
    id = id,
    personId = personId,
    // A backup written by a newer build can carry a kind this build has never heard of; reading it
    // as the general event is better than crashing on somebody's file during an import.
    kind = MomentKind.entries.firstOrNull { entry -> entry.name == kind } ?: MomentKind.EVENT,
    occurredAt = Instant.ofEpochMilli(occurredAt),
    note = note,
)

fun PersonMoment.toEntity(): PersonMomentEntity = PersonMomentEntity(
    id = id,
    personId = personId,
    kind = kind.name,
    occurredAt = occurredAt.toEpochMilli(),
    note = note,
)
