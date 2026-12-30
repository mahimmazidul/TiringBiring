package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.TagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM tags ORDER BY sort_index ASC, created_at ASC")
    fun observeAll(): Flow<List<TagEntity>>

    @Query("SELECT * FROM task_tags")
    fun observeLinks(): Flow<List<TaskTagEntity>>

    @Query("SELECT * FROM tags")
    suspend fun listAll(): List<TagEntity>

    @Query("SELECT * FROM task_tags")
    suspend fun listAllLinks(): List<TaskTagEntity>

    @Query("SELECT tag_id FROM task_tags WHERE task_id = :taskId")
    suspend fun tagIdsForTask(taskId: String): List<String>

    @Upsert
    suspend fun upsert(entity: TagEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TagEntity>)

    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteById(tagId: String)

    @Query("DELETE FROM task_tags WHERE task_id = :taskId")
    suspend fun clearTaskTags(taskId: String)

    @Upsert
    suspend fun upsertLinks(links: List<TaskTagEntity>)
}
