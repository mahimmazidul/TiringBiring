package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject

class CreateTagUseCase @Inject constructor(
    private val tagRepository: TagRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val now = clockProvider.now()
        val tag = Tag(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            createdAt = now,
            updatedAt = now,
        )
        tagRepository.upsert(tag)
        return tag.id
    }
}
