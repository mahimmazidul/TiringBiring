package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.TagDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.TagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTagEntity
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class TagRepositoryImpl @Inject constructor(
    private val tagDao: TagDao,
) : TagRepository {

    override fun observeTags(): Flow<List<Tag>> =
        tagDao.observeAll().map { entities -> entities.map(TagEntity::toDomain) }

    override fun observeTaskTags(): Flow<Map<String, List<Tag>>> = combine(
        tagDao.observeAll(),
        tagDao.observeLinks(),
    ) { tags, links ->
        val byId = tags.associate { tag -> tag.id to tag.toDomain() }
        links.groupBy({ link -> link.taskId }, { link -> link.tagId })
            .mapValues { (_, tagIds) -> tagIds.mapNotNull(byId::get) }
    }

    override suspend fun tagIdsForTask(taskId: String): List<String> = tagDao.tagIdsForTask(taskId)

    override suspend fun upsert(tag: Tag) = tagDao.upsert(tag.toEntity())

    override suspend fun delete(tagId: String) = tagDao.deleteById(tagId)

    override suspend fun setTaskTags(taskId: String, tagIds: List<String>) {
        tagDao.clearTaskTags(taskId)
        if (tagIds.isNotEmpty()) {
            tagDao.upsertLinks(tagIds.map { tagId -> TaskTagEntity(taskId = taskId, tagId = tagId) })
        }
    }
}
