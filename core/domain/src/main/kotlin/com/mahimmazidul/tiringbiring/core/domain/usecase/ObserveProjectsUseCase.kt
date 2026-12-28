package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveProjectsUseCase @Inject constructor(
    private val projectRepository: ProjectRepository,
) {
    operator fun invoke(): Flow<List<Project>> = projectRepository.observeProjects()
}
