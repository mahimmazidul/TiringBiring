package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonMomentDao {

    @Query("SELECT * FROM person_moments WHERE person_id = :personId ORDER BY occurred_at DESC")
    fun observeForPerson(personId: String): Flow<List<PersonMomentEntity>>

    @Query("SELECT * FROM person_moments ORDER BY occurred_at ASC")
    fun observeAll(): Flow<List<PersonMomentEntity>>

    @Query("SELECT * FROM person_moments")
    suspend fun listAll(): List<PersonMomentEntity>

    @Upsert
    suspend fun upsertAll(entities: List<PersonMomentEntity>)

    @Upsert
    suspend fun upsert(entity: PersonMomentEntity)

    @Query("DELETE FROM person_moments WHERE id = :momentId")
    suspend fun deleteById(momentId: String)
}
