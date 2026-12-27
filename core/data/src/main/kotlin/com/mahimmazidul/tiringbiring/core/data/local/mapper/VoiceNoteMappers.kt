package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.VoiceNoteEntity
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import java.time.Instant

fun VoiceNoteEntity.toDomain(): VoiceNote = VoiceNote(
    id = id,
    taskId = taskId,
    filePath = filePath,
    durationMillis = durationMillis,
    createdAt = Instant.ofEpochMilli(createdAt),
)

fun VoiceNote.toEntity(): VoiceNoteEntity = VoiceNoteEntity(
    id = id,
    taskId = taskId,
    filePath = filePath,
    durationMillis = durationMillis,
    createdAt = createdAt.toEpochMilli(),
)
