package com.mahimmazidul.tiringbiring.core.domain.backup

import com.mahimmazidul.tiringbiring.core.domain.model.BackupSummary

/**
 * Whole-database export and import through a document URI the user picked. The repository
 * deals in URI strings so the domain layer stays free of Android types.
 */
interface BackupRepository {

    suspend fun export(uri: String): Result<BackupSummary>

    suspend fun import(uri: String): Result<BackupSummary>
}
