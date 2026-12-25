package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface PersonRepository {

    fun observePeople(): Flow<List<Person>>

    fun observePerson(personId: String): Flow<Person?>

    suspend fun findPerson(personId: String): Person?

    suspend fun upsert(person: Person)

    suspend fun delete(personId: String)

    suspend fun setArchived(personId: String, archived: Boolean)

    suspend fun markContacted(personId: String, contactedAt: Instant)

    fun observeMoments(personId: String): Flow<List<PersonMoment>>

    suspend fun addMoment(moment: PersonMoment)

    suspend fun deleteMoment(momentId: String)

    suspend fun countPeople(): Int
}
