package com.mahimmazidul.tiringbiring.core.domain.repository

import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import kotlinx.coroutines.flow.Flow

interface PersonMomentRepository {

    fun observeMoments(personId: String): Flow<List<PersonMoment>>

    /** Every moment on the phone, oldest first, for the screens that look across all people. */
    fun observeAllMoments(): Flow<List<PersonMoment>>

    suspend fun addMoment(moment: PersonMoment)

    suspend fun deleteMoment(momentId: String)
}
