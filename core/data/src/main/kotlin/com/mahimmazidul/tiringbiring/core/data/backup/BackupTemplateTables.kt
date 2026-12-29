package com.mahimmazidul.tiringbiring.core.data.backup

import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskExtrasDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTemplateEntity
import javax.inject.Inject

/**
 * The saved task shapes, kept in their own small reader so neither this class nor the table group
 * beside it has to hold every data source in the app.
 */
class BackupTemplateTables @Inject constructor(
    private val taskExtrasDao: TaskExtrasDao,
) {

    suspend fun read(): List<TaskTemplateEntity> = taskExtrasDao.listTemplates()

    suspend fun write(templates: List<TaskTemplateEntity>) = taskExtrasDao.upsertAllTemplates(templates)
}
