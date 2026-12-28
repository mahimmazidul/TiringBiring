package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.ProjectEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TagEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import java.time.Instant

fun ProjectEntity.toDomain(): Project = Project(
    id = id,
    name = name,
    tint = tint,
    sortIndex = sortIndex,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

fun Project.toEntity(): ProjectEntity = ProjectEntity(
    id = id,
    name = name,
    tint = tint,
    sortIndex = sortIndex,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)

fun TagEntity.toDomain(): Tag = Tag(
    id = id,
    name = name,
    tint = tint,
    sortIndex = sortIndex,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

fun Tag.toEntity(): TagEntity = TagEntity(
    id = id,
    name = name,
    tint = tint,
    sortIndex = sortIndex,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)
