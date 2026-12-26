package com.mahimmazidul.tiringbiring.core.data.backup

import android.content.Context
import android.net.Uri
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ReminderDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TimerSessionDao
import com.mahimmazidul.tiringbiring.core.data.local.seed.QuoteSeeder
import com.mahimmazidul.tiringbiring.core.domain.backup.BackupRepository
import com.mahimmazidul.tiringbiring.core.domain.model.BackupSummary
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

@Singleton
class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskDao: TaskDao,
    private val personDao: PersonDao,
    private val personMomentDao: PersonMomentDao,
    private val reminderDao: ReminderDao,
    private val timerSessionDao: TimerSessionDao,
    private val quoteDao: QuoteDao,
    private val quoteSeeder: QuoteSeeder,
    private val clockProvider: ClockProvider,
) : BackupRepository {

    override suspend fun export(uri: String): Result<BackupSummary> = runCatching {
        withContext(Dispatchers.IO) {
            quoteSeeder.ensureSeeded()

            val file = BackupFile(
                exportedAt = clockProvider.now().toString(),
                tasks = taskDao.listAll(),
                people = personDao.listAll(),
                moments = personMomentDao.listAll(),
                reminders = reminderDao.listAll(),
                timerSessions = timerSessionDao.listAll(),
                quotes = quoteDao.listAll(),
            )

            val payload = json.encodeToString(BackupFile.serializer(), file)
            context.contentResolver.openOutputStream(Uri.parse(uri))?.use { stream ->
                stream.write(payload.toByteArray())
            } ?: error("Could not open $uri for writing")

            file.toSummary()
        }
    }

    override suspend fun import(uri: String): Result<BackupSummary> = runCatching {
        withContext(Dispatchers.IO) {
            val payload = context.contentResolver.openInputStream(Uri.parse(uri))
                ?.use { stream -> stream.readBytes().decodeToString() }
                ?: error("Could not open $uri for reading")

            val file = json.decodeFromString(BackupFile.serializer(), payload)
            require(file.version <= BackupFile.CURRENT_VERSION) {
                "This backup comes from a newer version of TiringBiring"
            }

            // Upsert by id, so importing twice is harmless and a merge never duplicates a row.
            taskDao.upsertAll(file.tasks)
            personDao.upsertAll(file.people)
            personMomentDao.upsertAll(file.moments)
            reminderDao.upsertAll(file.reminders)
            timerSessionDao.upsertAll(file.timerSessions)
            quoteDao.upsertAll(file.quotes)

            file.toSummary()
        }
    }

    private fun BackupFile.toSummary(): BackupSummary = BackupSummary(
        tasks = tasks.size,
        people = people.size,
        moments = moments.size,
        reminders = reminders.size,
        timerSessions = timerSessions.size,
        quotes = quotes.size,
    )

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            prettyPrint = false
        }
    }
}
