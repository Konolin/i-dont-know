package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.payFor
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.uuid.Uuid

class RoomBowelEntryRepository(
    private val database: AddonDatabaseHolder<BowelTrackerDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : BowelEntryRepository {
    override val entries: Flow<Outcome<List<BowelEntry>>> =
        database
            .observe(empty = emptyList()) { it.entries().observeAll() }
            .map<_, Outcome<List<BowelEntry>>> { rows -> Outcome.Success(rows.map { it.toDomain() }) }
            .answerStorageFailure(log, "entries: read", failed = Outcome.Failure(BowelTrackerError.StorageFailed))

    override suspend fun add(
        draft: EntryDraft,
        timeZone: TimeZone,
    ): Outcome<Uuid> {
        val id = Uuid.random()
        val error =
            changeInTransaction("entries: add") { database ->
                if (database.isGone(draft.place)) return@changeInTransaction BowelTrackerError.NotFound
                val now = clock.now()
                val entry =
                    BowelEntry(
                        id = id,
                        occurredAt = draft.occurredAt,
                        timeZoneId = timeZone.id,
                        rating = draft.rating,
                        kinds = draft.kinds,
                        stoolType = draft.stoolType,
                        minutes = draft.minutes,
                        place = draft.place,
                        pay = payFor(previous = null, draft.place, database.readSettings()),
                        location = draft.location,
                        description = draft.description,
                        createdAt = now,
                        updatedAt = now,
                    )
                database.entries().insert(entry.toEntity())
                null
            }
        return if (error == null) Outcome.Success(id) else Outcome.Failure(error)
    }

    override suspend fun update(
        id: Uuid,
        draft: EntryDraft,
    ): BowelTrackerError? =
        changeInTransaction("entries: update") { database ->
            val previous = database.entries().find(id)?.toDomain()
            if (previous == null || database.isGone(draft.place)) return@changeInTransaction BowelTrackerError.NotFound
            val entry =
                previous.copy(
                    occurredAt = draft.occurredAt,
                    rating = draft.rating,
                    kinds = draft.kinds,
                    stoolType = draft.stoolType,
                    minutes = draft.minutes,
                    place = draft.place,
                    pay = payFor(previous, draft.place, database.readSettings()),
                    location = draft.location,
                    description = draft.description,
                    updatedAt = clock.nowAfter(previous.updatedAt),
                )
            database.entries().update(entry.toEntity())
            null
        }

    override suspend fun delete(id: Uuid): BowelTrackerError? =
        changeInTransaction("entries: delete") { database ->
            // Gone already is what the user wanted.
            val entry = database.entries().find(id)?.entry ?: return@changeInTransaction null
            database.entries().delete(id)
            database.deletedRecords().insert(DeletedRecordEntity(id, clock.nowAfter(entry.updatedAt)))
            null
        }

    /** An entry with a place that doesn't exist could never be read again. */
    private suspend fun BowelTrackerDatabase.isGone(place: Place?): Boolean =
        place is Place.Own && places().find(place.id) == null

    private suspend fun changeInTransaction(
        task: String,
        change: suspend (BowelTrackerDatabase) -> BowelTrackerError?,
    ): BowelTrackerError? =
        answerStorageFailure<BowelTrackerError?>(log, task, failed = BowelTrackerError.StorageFailed) {
            database.write { it.withWriteTransaction { change(it) } }
        }
}
