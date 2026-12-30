package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import kotlinx.coroutines.flow.Flow

interface TagRepository {
    fun observeTags(): Flow<List<Tag>>

    /** Which tags are on which task, keyed by task id. */
    fun observeTaskTags(): Flow<Map<String, List<Tag>>>

    suspend fun upsert(tag: Tag)

    suspend fun delete(tagId: String)

    /** Replaces the tags on one task with exactly [tagIds]. */
    suspend fun setTaskTags(taskId: String, tagIds: List<String>)

    /** Which tags one task carries, so a delete can put them back if it is undone. */
    suspend fun tagIdsForTask(taskId: String): List<String>
}
