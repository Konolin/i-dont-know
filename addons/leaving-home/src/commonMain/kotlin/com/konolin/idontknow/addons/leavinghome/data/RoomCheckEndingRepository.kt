package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.CLOSES_AFTER
import com.konolin.idontknow.addons.leavinghome.domain.CheckBoard
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.domain.stampOfTheDay
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RoomCheckEndingRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val currentTimeZone: () -> TimeZone,
    private val log: Logger,
    private val random: Random = Random.Default,
) : CheckEndingRepository {
    override val openList: Flow<Outcome<Uuid?>> =
        database
            .observe(empty = null) { rows -> rows.openChecks().observeOpen().map(::stillOpen) }
            .map<_, Outcome<Uuid?>> { Outcome.Success(it) }
            .answerStorageFailure(log, "check: read open", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    /** The list of the check that is open. One of 12 hours ago is about to be closed, and isn't asked about. */
    private fun stillOpen(open: List<CheckEntity>): Uuid? {
        val now = clock.now()
        return open.firstOrNull { now - it.startedAt < CLOSES_AFTER }?.listId
    }

    override suspend fun finish(listId: Uuid): Outcome<Uuid?> {
        var stamped: Uuid? = null
        val error = finishing(listId) { stamped = it }
        return if (error == null) Outcome.Success(stamped) else Outcome.Failure(error)
    }

    private suspend fun finishing(
        listId: Uuid,
        onStamped: (Uuid) -> Unit,
    ): LeavingHomeError? =
        database.change(log, "check: finish") { rows ->
            val list = rows.lists().findList(listId) ?: return@change LeavingHomeError.NotFound
            val now = clock.now()
            val stored = rows.checks().openOf(listId).firstOrNull()
            if (rows.board(list, stored).total == 0) return@change null
            // With nothing ticked there may be nothing stored yet.
            val check = stored ?: rows.startCheck(list, currentTimeZone(), now)
            val stamp = rows.nextStamp(random)
            rows.end(check.copy(stamp = stamp?.code), list, endedAt = now, isClosed = false, now = now)
            if (stamp != null) onStamped(check.id)
            rows
                .items()
                .itemsOf(listId)
                .filter { it.onlyToday }
                .forEach { rows.takeOff(it, now) }
            null
        }

    override suspend fun close(listId: Uuid): LeavingHomeError? =
        database.change(log, "check: close") { rows ->
            val now = clock.now()
            rows.checks().openOf(listId).forEach { rows.closeCheck(it, now) }
            null
        }

    override suspend fun closeOld(): LeavingHomeError? =
        database.change(log, "check: close old") { rows ->
            val now = clock.now()
            rows
                .openChecks()
                .open()
                .filter { now - it.startedAt >= CLOSES_AFTER }
                .forEach { rows.closeCheck(it, now) }
            null
        }
}

/** The stamp for the check that is being finished, or null while stamps are off (AC-58). */
private suspend fun LeavingHomeDatabase.nextStamp(random: Random): Stamp? {
    // Until the settings are changed there is no row, and stamps are on.
    if (reminders().settings()?.stamps == false) return null
    return stampOfTheDay(endedChecks().lastStamps().mapNotNull(::stampOf), random)
}

/**
 * Ends [check] as not finished, at the latest 12 hours after its start (AC-59). One that nothing was done in is removed
 * instead.
 */
internal suspend fun LeavingHomeDatabase.closeCheck(
    check: CheckEntity,
    now: Instant,
) {
    val list = lists().findList(check.listId)
    if (list != null && (board(list, check).hasRecords || openChecks().hasProof(check.id))) {
        end(check, list, endedAt = minOf(now, check.startedAt + CLOSES_AFTER), isClosed = true, now = now)
    } else {
        checks().itemsOf(check.id).forEach { drop(it) }
        checks().delete(check.id)
    }
}

/** What counts in [check] of [list] as the list is now. */
private suspend fun LeavingHomeDatabase.board(
    list: ListEntity,
    check: CheckEntity?,
): CheckBoard {
    val rows = check?.let { checks().itemsOf(it.id) }.orEmpty()
    return CheckBoard.of(
        toLists(listOf(list), items().itemsOf(list.id)).single(),
        openCheck(listOfNotNull(check), rows),
    )
}

/**
 * Stores the end of [check] with a copy of everything counted. Of things that are off the list or hidden nothing is
 * kept, their notes included.
 */
private suspend fun LeavingHomeDatabase.end(
    check: CheckEntity,
    list: ListEntity,
    endedAt: Instant,
    isClosed: Boolean,
    now: Instant,
) {
    val board = board(list, check)
    val counted = (board.checks + board.takes).associateBy { it.item.id }
    val rows = checks().itemsOf(check.id).associateBy { it.itemId }
    rows.values.filterNot { it.itemId in counted }.forEach { drop(it) }
    items().itemsOf(list.id).forEach { thing ->
        val checked = counted[thing.id] ?: return@forEach
        val row = rows[thing.id]
        if (row == null) {
            checks().insertItem(blankRow(thing, now).copy(checkId = check.id).keeping(thing, checked))
        } else {
            openChecks().updateItem(row.keeping(thing, checked).copy(updatedAt = later(now, row.updatedAt)))
        }
    }
    openChecks().updateCheck(
        check.copy(
            listName = list.name,
            listCode = list.starterCode,
            endedAt = endedAt,
            isClosed = isClosed,
            updatedAt = later(now, check.updatedAt),
        ),
    )
}

/** The row with the copy of the thing as it is now, and with the tick only if it still counts (AC-57). */
private fun CheckItemEntity.keeping(
    thing: ItemEntity,
    checked: Checked,
) = copy(
    catalogCode = thing.catalogCode,
    ownId = thing.ownId,
    isTake = thing.isTake,
    position = thing.position,
    tickedAt = checked.tickedAt,
    tickedState = null,
    skipped = checked.isSkipped,
    name = thing.name,
    picture = thing.picture,
    kind = thing.kind,
    wordReady = thing.wordReady,
    wordOther = thing.wordOther,
    temperature = thing.temperature,
    state = thing.state,
    roomCode = thing.roomCode,
    roomText = thing.roomText,
)
