package com.mahimmazidul.tiringbiring.core.data.repository

import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toDomain
import com.mahimmazidul.tiringbiring.core.data.local.mapper.toEntity
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class PersonMomentRepositoryImpl @Inject constructor(
    private val personMomentDao: PersonMomentDao,
) : PersonMomentRepository {

    override fun observeMoments(personId: String): Flow<List<PersonMoment>> =
        personMomentDao.observeForPerson(personId)
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeAllMoments(): Flow<List<PersonMoment>> =
        personMomentDao.observeAll()
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun addMoment(moment: PersonMoment) = personMomentDao.upsert(moment.toEntity())

    override suspend fun deleteMoment(momentId: String) = personMomentDao.deleteById(momentId)
}
