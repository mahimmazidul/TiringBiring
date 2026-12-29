package com.mahimmazidul.tiringbiring.core.data.backup

import com.mahimmazidul.tiringbiring.core.data.local.dao.HabitDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ProjectDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ReminderDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TagDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskExtrasDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TimerSessionDao
import javax.inject.Inject

/**
 * Every table a backup writes, grouped so the file format stays one readable object and no single
 * constructor has to hold eleven data sources. Reading and writing lives here; the repository only
 * decides when to call it.
 */
class BackupTables @Inject constructor(
    private val taskDao: TaskDao,
    private val projectDao: ProjectDao,
    private val tagDao: TagDao,
    private val habitDao: HabitDao,
    private val personDao: PersonDao,
    private val personMomentDao: PersonMomentDao,
    private val reminderDao: ReminderDao,
    private val timerSessionDao: TimerSessionDao,
    private val quoteDao: QuoteDao,
    private val taskExtrasDao: TaskExtrasDao,
) {

    suspend fun read(exportedAt: String): BackupFile = BackupFile(
        exportedAt = exportedAt,
        tasks = taskDao.listAll(),
        projects = projectDao.listAll(),
        tags = tagDao.listAll(),
        taskTags = tagDao.listAllLinks(),
        habits = habitDao.listAll(),
        habitChecks = habitDao.listAllChecks(),
        people = personDao.listAll(),
        moments = personMomentDao.listAll(),
        reminders = reminderDao.listAll(),
        timerSessions = timerSessionDao.listAll(),
        quotes = quoteDao.listAll(),
        taskTemplates = taskExtrasDao.listTemplates(),
    )

    /** Upsert by id, so importing twice is harmless and a merge never duplicates a row. */
    suspend fun write(file: BackupFile) {
        taskDao.upsertAll(file.tasks)
        projectDao.upsertAll(file.projects)
        tagDao.upsertAll(file.tags)
        tagDao.upsertLinks(file.taskTags)
        habitDao.upsertAll(file.habits)
        habitDao.upsertAllChecks(file.habitChecks)
        personDao.upsertAll(file.people)
        personMomentDao.upsertAll(file.moments)
        reminderDao.upsertAll(file.reminders)
        timerSessionDao.upsertAll(file.timerSessions)
        quoteDao.upsertAll(file.quotes)
        taskExtrasDao.upsertAllTemplates(file.taskTemplates)
    }
}
