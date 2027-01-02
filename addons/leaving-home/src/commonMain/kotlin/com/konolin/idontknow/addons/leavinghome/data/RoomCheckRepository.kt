package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.CheckNote
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Mark
import com.konolin.idontknow.addons.leavinghome.domain.OpenCheck
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.shouldBe
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An open check keeps only what the user did. The things themselves are read from the list, so the check follows its
 * changes (AC-51).
 */
class RoomCheckRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val currentTimeZone: () -> TimeZone,
    private val log: Logger,
) : CheckRepository {
    override fun open(listId: Uuid): Flow<Outcome<OpenCheck?>> =
        database
            .observe(empty = null) { rows ->
                combine(rows.openChecks().observeChecks(listId), rows.openChecks().observeItems(listId), ::openCheck)
            }.map<_, Outcome<OpenCheck?>> { Outcome.Success(it) }
            .answerStorageFailure(log, "check: read", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override suspend fun tick(
        listId: Uuid,
        itemId: Uuid,
    ): LeavingHomeError? =
        mark(listId, itemId, "check: tick") { row, item, now ->
            row.copy(tickedAt = now, tickedState = item.shouldBe, skipped = false)
        }

    override suspend fun untick(
        listId: Uuid,
        itemId: Uuid,
    ): LeavingHomeError? =
        mark(listId, itemId, "check: untick") { row, _, _ -> row.copy(tickedAt = null, tickedState = null) }

    override suspend fun setSkipped(
        listId: Uuid,
        itemId: Uuid,
        isSkipped: Boolean,
    ): LeavingHomeError? =
        mark(listId, itemId, "check: skip") { row, _, _ ->
            if (isSkipped) {
                row.copy(skipped = true, tickedAt = null, tickedState = null)
            } else {
                row.copy(skipped = false)
            }
        }

    override suspend fun setNote(
        listId: Uuid,
        itemId: Uuid,
        note: CheckNote?,
    ): LeavingHomeError? = mark(listId, itemId, "check: note") { row, _, _ -> row.copy(note = note?.value) }

    override suspend fun setStayHome(
        listId: Uuid,
        stayHome: Boolean,
    ): LeavingHomeError? =
        database.change(log, "check: stay") { rows ->
            val check = rows.checks().openOf(listId).firstOrNull()
            // A check that isn't stored yet has nobody staying: nothing to change, and nothing to store (AC-38).
            if ((check?.stayHome == true) == stayHome) return@change null
            val list = rows.lists().findList(listId) ?: return@change LeavingHomeError.NotFound
            val now = clock.now()
            val open = check ?: rows.startCheck(list, currentTimeZone(), now)
            rows.openChecks().updateCheck(open.copy(stayHome = stayHome).changed(now))
            null
        }

    override suspend fun tidy(listId: Uuid): LeavingHomeError? =
        database.change(log, "check: tidy") { rows ->
            val check = rows.checks().openOf(listId).firstOrNull() ?: return@change null
            val onList = rows.items().itemsOf(listId).mapTo(mutableSetOf()) { it.id }
            rows
                .checks()
                .itemsOf(check.id)
                .filterNot { it.itemId in onList }
                .forEach { rows.drop(it) }
            null
        }

    /**
     * Stores what [change] makes of what the check holds about a thing. A change that changes nothing stores nothing,
     * and the check is stored with its first change (AC-38).
     */
    private suspend fun mark(
        listId: Uuid,
        itemId: Uuid,
        task: String,
        change: (CheckItemEntity, Item, Instant) -> CheckItemEntity,
    ): LeavingHomeError? =
        database.change(log, task) { rows ->
            val entity = rows.items().findItem(itemId)?.takeIf { it.listId == listId }
            val list = rows.lists().findList(listId)
            if (entity == null || list == null) return@change LeavingHomeError.NotFound
            val now = clock.now()
            val check = rows.checks().openOf(listId).firstOrNull()
            val stored = check?.let { open -> rows.checks().itemsOf(open.id).find { it.itemId == itemId } }
            val before = stored ?: blankRow(entity, now)
            val after = change(before, entity.toDomain(), now)
            if (after == before) return@change null
            val open = check ?: rows.startCheck(list, currentTimeZone(), now)
            if (stored == null) {
                rows.checks().insertItem(after.copy(checkId = open.id))
            } else {
                rows.openChecks().updateItem(after.copy(updatedAt = later(now, stored.updatedAt)))
            }
            rows.openChecks().updateCheck(open.changed(now))
            null
        }
}

/**
 * A tick says that a thing was as it should be. When that is changed the tick goes for good, also if it is changed back
 * (AC-51).
 */
internal suspend fun LeavingHomeDatabase.dropTick(
    item: ItemEntity,
    now: Instant,
) {
    val listId = item.listId ?: return
    val check = checks().openOf(listId).firstOrNull() ?: return
    checks()
        .itemsOf(check.id)
        .filter { it.itemId == item.id && it.tickedAt != null }
        .forEach {
            openChecks().updateItem(it.copy(tickedAt = null, tickedState = null, updatedAt = later(now, it.updatedAt)))
        }
}

/**
 * Stores a new check of [list]. There is at most one open check, so any other that there is gets closed first (AC-40).
 */
internal suspend fun LeavingHomeDatabase.startCheck(
    list: ListEntity,
    timeZone: TimeZone,
    now: Instant,
): CheckEntity {
    openChecks().open().filter { it.listId != list.id }.forEach { closeCheck(it, now) }
    // With another check started the last summary has been seen (AC-60).
    putSummariesAway(now)
    val check =
        CheckEntity(
            id = Uuid.random(),
            listId = list.id,
            listName = list.name,
            listCode = list.starterCode,
            timeZoneId = timeZone.id,
            startedAt = now,
            endedAt = null,
            isClosed = false,
            stamp = null,
            summaryDismissed = false,
            stayHome = false,
            changedAt = now,
            nudged = false,
            createdAt = now,
            updatedAt = now,
        )
    checks().insertCheck(check)
    return check
}

/** Deletes what an open check holds about a thing. It was never exported, so nothing has to be remembered. */
internal suspend fun LeavingHomeDatabase.drop(row: CheckItemEntity) {
    openChecks().deleteProofOfItem(row.id)
    openChecks().deleteItem(row.id)
}

private fun CheckEntity.changed(now: Instant) = copy(changedAt = now, updatedAt = later(now, updatedAt))

/** A row for a thing about which the check holds nothing yet. It gets its check when it is stored. */
internal fun blankRow(
    item: ItemEntity,
    now: Instant,
) = CheckItemEntity(
    id = Uuid.random(),
    checkId = Uuid.NIL,
    itemId = item.id,
    catalogCode = item.catalogCode,
    ownId = item.ownId,
    isTake = item.isTake,
    position = item.position,
    tickedAt = null,
    tickedState = null,
    skipped = false,
    note = null,
    name = null,
    picture = null,
    kind = null,
    wordReady = null,
    wordOther = null,
    temperature = null,
    state = null,
    roomCode = null,
    roomText = null,
    createdAt = now,
    updatedAt = now,
)

internal fun openCheck(
    checks: List<CheckEntity>,
    items: List<CheckItemEntity>,
): OpenCheck? {
    val check = checks.firstOrNull() ?: return null
    val marks =
        items
            .filter { it.checkId == check.id }
            .associate { it.itemId to Mark(it.tickedAt, it.tickedState, it.skipped, it.note) }
    return OpenCheck(check.timeZoneId, check.stayHome, marks)
}
