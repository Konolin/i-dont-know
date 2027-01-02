package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.LastLeft
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.isKeptLongEnough
import com.konolin.idontknow.addons.leavinghome.domain.listedAt
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RoomCheckHistoryRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : CheckHistoryRepository {
    override val lastLeft: Flow<Outcome<LastLeft?>> =
        database
            .observe(
                empty = null,
            ) { rows -> rows.endedChecks().observeLastLeft().map { it.firstOrNull()?.toLastLeft() } }
            .map<_, Outcome<LastLeft?>> { Outcome.Success(it) }
            .answerStorageFailure(log, "check: read last", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override val all: Flow<Outcome<List<EndedCheck>>> =
        database
            .observe(empty = emptyList()) { rows ->
                combine(rows.endedChecks().observeAll(), rows.endedChecks().observeAllItems()) { checks, items ->
                    val things = items.groupBy { it.checkId }
                    checks
                        .mapNotNull { it.toEnded(things[it.id].orEmpty()) }
                        .sortedWith(compareByDescending<EndedCheck> { it.listedAt }.thenBy { it.id.toString() })
                }
            }.map<_, Outcome<List<EndedCheck>>> { Outcome.Success(it) }
            .answerStorageFailure(log, "check: read all", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override fun ended(id: Uuid): Flow<Outcome<EndedCheck?>> =
        database
            .observe(empty = null) { rows ->
                combine(rows.endedChecks().observe(id), rows.endedChecks().observeItems(id)) { checks, items ->
                    checks.firstOrNull()?.toEnded(items)
                }
            }.map<_, Outcome<EndedCheck?>> { Outcome.Success(it) }
            .answerStorageFailure(log, "check: read ended", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override suspend fun putSummariesAway(): LeavingHomeError? =
        database.change(log, "check: put summaries away") { rows ->
            rows.putSummariesAway(clock.now())
            null
        }

    override suspend fun delete(id: Uuid): LeavingHomeError? =
        answerStorageFailure(log, "check: delete", failed = LeavingHomeError.StorageFailed) {
            database.write { rows ->
                rows.withWriteTransaction {
                    val check = rows.checks().find(id) ?: return@withWriteTransaction
                    rows.deleteCheck(check, clock.now())
                }
            }
            null
        }

    override suspend fun deleteOld(): LeavingHomeError? =
        database.change(log, "check: delete old") { rows ->
            rows.deleteOldChecks(clock.now())
            null
        }
}

/** Deletes the checks that have been kept as long as the settings say (AC-105). Only inside a transaction. */
internal suspend fun LeavingHomeDatabase.deleteOldChecks(now: Instant) {
    val days = storedSettings().historyDays
    checks()
        .ended()
        .filter { check -> check.endedAt?.let { isKeptLongEnough(it, days, now) } == true }
        .forEach { deleteCheck(it, now) }
}

/** Deletes [check] with its items and proof records and remembers their ids. Only inside a transaction. */
private suspend fun LeavingHomeDatabase.deleteCheck(
    check: CheckEntity,
    now: Instant,
) {
    // The export has each item with its own id, so each is remembered too (AC-121).
    val items = checks().itemsOf(check.id)
    proofs().deleteProofOf(check.id)
    checks().deleteItemsOf(check.id)
    checks().delete(check.id)
    items.forEach { deletedRecords().insert(deleted(it.id, it.updatedAt, now)) }
    deletedRecords().insert(deleted(check.id, check.updatedAt, now))
}

/** The summary of nothing that has ended shows by itself any more. */
internal suspend fun LeavingHomeDatabase.putSummariesAway(now: Instant) {
    endedChecks().notPutAway().forEach {
        openChecks().updateCheck(it.copy(summaryDismissed = true, updatedAt = later(now, it.updatedAt)))
    }
}
