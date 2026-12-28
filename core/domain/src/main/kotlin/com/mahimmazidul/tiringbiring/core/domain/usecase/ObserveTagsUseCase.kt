package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** The tag library and, alongside it, which tags each task wears. */
class ObserveTagsUseCase @Inject constructor(
    private val tagRepository: TagRepository,
) {
    operator fun invoke(): Flow<TagsSnapshot> = combine(
        tagRepository.observeTags(),
        tagRepository.observeTaskTags(),
    ) { tags, byTask -> TagsSnapshot(tags = tags, byTask = byTask) }
}

data class TagsSnapshot(
    val tags: List<Tag> = emptyList(),
    val byTask: Map<String, List<Tag>> = emptyMap(),
)
