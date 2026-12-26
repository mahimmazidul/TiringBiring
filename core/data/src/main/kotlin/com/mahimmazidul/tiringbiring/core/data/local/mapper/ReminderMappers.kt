package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import java.time.Instant

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    title = title,
    remindAt = Instant.ofEpochMilli(remindAt),
    repeat = runCatching { ReminderRepeat.valueOf(repeatRule) }.getOrDefault(ReminderRepeat.NONE),
    taskId = taskId,
    isCompleted = isCompleted,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    title = title,
    remindAt = remindAt.toEpochMilli(),
    repeatRule = repeat.name,
    taskId = taskId,
    isCompleted = isCompleted,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)
