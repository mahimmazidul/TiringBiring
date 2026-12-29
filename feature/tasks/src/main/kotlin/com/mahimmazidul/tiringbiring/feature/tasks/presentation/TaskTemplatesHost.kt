package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTaskTemplateUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskTemplatesUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.SaveTaskTemplateUseCase
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * The shapes worth writing twice. A template fills the add sheet with words and a priority; it is
 * not a repeating task, because the repeats already have rules of their own.
 */
class TaskTemplatesHost @Inject constructor(
    observeTemplates: ObserveTaskTemplatesUseCase,
    private val saveTemplate: SaveTaskTemplateUseCase,
    private val deleteTemplate: DeleteTaskTemplateUseCase,
) {

    private val templates = observeTemplates()

    fun templates(): Flow<List<TaskTemplate>> = templates

    fun save(scope: CoroutineScope, title: String, priority: Priority) {
        scope.launch { saveTemplate(title = title, priority = priority) }
    }

    fun remove(scope: CoroutineScope, template: TaskTemplate) {
        scope.launch { deleteTemplate(template.id) }
    }
}
