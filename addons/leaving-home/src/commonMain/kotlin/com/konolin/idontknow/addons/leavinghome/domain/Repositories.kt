package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.uuid.Uuid

/** The user's lists. */
interface ListRepository {
    /** Creates the two starter lists if there is no list at all, which is so on the first entry (AC-8). */
    suspend fun ensureStarterLists(): LeavingHomeError?
}

/** The checks that have ended. */
interface CheckHistoryRepository {
    /** Deletes a check with its items and proof records, and remembers its id (AC-121). */
    suspend fun delete(id: Uuid): LeavingHomeError?
}
