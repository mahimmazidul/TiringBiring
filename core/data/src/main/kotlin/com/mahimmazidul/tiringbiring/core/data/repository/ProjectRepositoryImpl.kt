package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.ProjectDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
) : ProjectRepository {

    override fun observeProjects(): Flow<List<Project>> =
        projectDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun upsert(project: Project) = projectDao.upsert(project.toEntity())

    override suspend fun delete(projectId: String) = projectDao.deleteById(projectId)
}
