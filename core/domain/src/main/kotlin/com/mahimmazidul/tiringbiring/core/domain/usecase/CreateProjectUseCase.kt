package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject

class CreateProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val now = clockProvider.now()
        val project = Project(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            createdAt = now,
            updatedAt = now,
        )
        projectRepository.upsert(project)
        return project.id
    }
}
