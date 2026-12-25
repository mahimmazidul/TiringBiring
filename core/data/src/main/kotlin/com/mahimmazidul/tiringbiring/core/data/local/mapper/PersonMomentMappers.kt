package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import java.time.Instant

fun PersonMomentEntity.toDomain(): PersonMoment = PersonMoment(
    id = id,
    personId = personId,
    kind = MomentKind.valueOf(kind),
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
