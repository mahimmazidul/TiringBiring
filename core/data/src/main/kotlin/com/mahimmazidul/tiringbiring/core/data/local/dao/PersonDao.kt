package com.mahimmazidul.tiringbiring.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {

    @Query("SELECT * FROM people ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people WHERE id = :personId")
    fun observeById(personId: String): Flow<PersonEntity?>

    @Query("SELECT * FROM people WHERE id = :personId")
    suspend fun findById(personId: String): PersonEntity?

        @Query("SELECT * FROM people")
    suspend fun listAll(): List<PersonEntity>

    @Upsert
    suspend fun upsertAll(entities: List<PersonEntity>)

    @Upsert
    suspend fun upsert(entity: PersonEntity)

    @Query("DELETE FROM people WHERE id = :personId")
    suspend fun deleteById(personId: String)

    @Query("UPDATE people SET is_archived = :archived, updated_at = :updatedAt WHERE id = :personId")
    suspend fun setArchived(personId: String, archived: Boolean, updatedAt: Long)

    @Query("UPDATE people SET last_contacted_at = :contactedAt, updated_at = :updatedAt WHERE id = :personId")
    suspend fun setLastContacted(personId: String, contactedAt: Long, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM people")
    suspend fun count(): Int
}
