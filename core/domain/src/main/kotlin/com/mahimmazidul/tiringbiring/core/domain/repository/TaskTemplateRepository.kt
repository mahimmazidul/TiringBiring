package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import kotlinx.coroutines.flow.Flow

interface TaskTemplateRepository {
    fun observeTemplates(): Flow<List<TaskTemplate>>

    suspend fun upsert(template: TaskTemplate)

    suspend fun delete(templateId: String)
}
