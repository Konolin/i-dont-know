package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.TimeZone
import kotlin.uuid.Uuid

interface BowelEntryRepository {
    /**
     * All entries now and after every change, newest first (AC-1). After an [Outcome.Failure] it ends: collect it again
     * to try again.
     */
    val entries: Flow<Outcome<List<BowelEntry>>>

    /** Stores a new entry logged in [timeZone], and answers its id. */
    suspend fun add(
        draft: EntryDraft,
        timeZone: TimeZone,
    ): Outcome<Uuid>

    /** Replaces what the user filled in. The entry keeps its time zone (AC-25). Answers null when it is stored. */
    suspend fun update(
        id: Uuid,
        draft: EntryDraft,
    ): BowelTrackerError?

    /** Answers null when the entry is gone. */
    suspend fun delete(id: Uuid): BowelTrackerError?
}
