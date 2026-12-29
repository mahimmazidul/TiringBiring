package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import java.time.Instant

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    dueAt = dueAt?.let(Instant::ofEpochMilli),
    priority = priority.toPriority(),
    projectId = projectId,
    parentTaskId = parentTaskId,
    isCompleted = isCompleted,
    completedAt = completedAt?.let(Instant::ofEpochMilli),
    sortIndex = sortIndex,
    streakCount = streakCount,
    repeat = decodeRepeatRule(days = repeatDays, rule = repeatRule),
    spentMillis = spentMillis,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    dueAt = dueAt?.toEpochMilli(),
    priority = priority.rank,
    projectId = projectId,
    parentTaskId = parentTaskId,
    isCompleted = isCompleted,
    completedAt = completedAt?.toEpochMilli(),
    sortIndex = sortIndex,
    streakCount = streakCount,
    repeatDays = encodeWeekdays(repeat),
    repeatRule = encodeRepeatRule(repeat),
    spentMillis = spentMillis,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)

internal fun Int.toPriority(): Priority =
    Priority.entries.firstOrNull { it.rank == this } ?: Priority.P4
