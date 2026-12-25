package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class PersonRepositoryImpl @Inject constructor(
    private val personDao: PersonDao,
    private val personMomentDao: PersonMomentDao,
    private val clockProvider: ClockProvider,
) : PersonRepository {

    override fun observePeople(): Flow<List<Person>> =
        personDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observePerson(personId: String): Flow<Person?> =
        personDao.observeById(personId).map { entity -> entity?.toDomain() }

    override suspend fun findPerson(personId: String): Person? = personDao.findById(personId)?.toDomain()

    override suspend fun upsert(person: Person) = personDao.upsert(person.toEntity())

    override suspend fun delete(personId: String) = personDao.deleteById(personId)

    override suspend fun setArchived(personId: String, archived: Boolean) {
        personDao.setArchived(
            personId = personId,
            archived = archived,
            updatedAt = clockProvider.now().toEpochMilli(),
        )
    }

    override suspend fun markContacted(personId: String, contactedAt: Instant) {
        personDao.setLastContacted(
            personId = personId,
            contactedAt = contactedAt.toEpochMilli(),
            updatedAt = clockProvider.now().toEpochMilli(),
        )
    }

    override fun observeMoments(personId: String): Flow<List<PersonMoment>> =
        personMomentDao.observeForPerson(personId)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun addMoment(moment: PersonMoment) = personMomentDao.upsert(moment.toEntity())

    override suspend fun deleteMoment(momentId: String) = personMomentDao.deleteById(momentId)

    override suspend fun countPeople(): Int = personDao.count()
}
