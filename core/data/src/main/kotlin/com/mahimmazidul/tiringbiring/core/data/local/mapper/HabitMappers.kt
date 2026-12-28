package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import java.time.Instant

fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    name = name,
    sortIndex = sortIndex,
    isArchived = isArchived,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name,
    sortIndex = sortIndex,
    isArchived = isArchived,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)
