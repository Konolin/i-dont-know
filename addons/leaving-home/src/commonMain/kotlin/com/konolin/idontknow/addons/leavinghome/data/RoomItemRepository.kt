package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.MAX_ITEMS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Removal
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.shouldBe
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RoomItemRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : ItemRepository {
    override suspend fun addThing(
        listId: Uuid,
        thing: ReadyThing,
        onlyToday: Boolean,
    ): LeavingHomeError? =
        database.change(log, "items: add") { rows ->
            val now = clock.now()
            rows.addCopy(listId, rows.items().remembered(thing.code), now, onlyToday) { thing.asNew(now) }
        }

    override suspend fun change(
        itemId: Uuid,
        draft: ItemDraft,
    ): LeavingHomeError? =
        database.change(log, "items: change") { rows ->
            val item = rows.items().findItem(itemId)
            if (item?.listId == null) return@change LeavingHomeError.NotFound
            val changed = item.with(draft)
            // Saved as it was, nothing is written: a starter thing stays untouched (AC-119), and Yours as it is.
            if (changed != item) {
                val now = clock.now()
                rows.items().updateItem(changed.copy(updatedAt = later(now, item.updatedAt)))
                if (changed.toDomain().shouldBe != item.toDomain().shouldBe) rows.dropTick(changed, now)
                item.ownId?.let { rows.takeOver(it, item, changed, now) }
            }
            null
        }

    override suspend fun remove(itemId: Uuid): Outcome<Removal> {
        var removal: RoomRemoval? = null
        val error =
            database.change(log, "items: remove") { rows ->
                val item = rows.items().findItem(itemId)
                if (item?.listId == null) return@change LeavingHomeError.NotFound
                val now = clock.now()
                val replaced = rows.rememberedLike(item)
                replaced.forEach { rows.forget(it, now) }
                rows.forget(item, now)
                // How it was set up stays, but not whether it was only today (AC-13).
                val setUp =
                    item.copy(
                        id = Uuid.random(),
                        listId = null,
                        onlyToday = false,
                        position = 0,
                        createdAt = now,
                        updatedAt = now,
                    )
                rows.items().insertItem(setUp)
                removal = RoomRemoval(item, setUp.id, replaced)
                null
            }
        val removed = removal
        return if (error == null && removed != null) {
            Outcome.Success(removed)
        } else {
            Outcome.Failure(error ?: LeavingHomeError.StorageFailed)
        }
    }

    override suspend fun putBack(removal: Removal): LeavingHomeError? =
        database.change(log, "items: put back") { rows ->
            val removed = removal as RoomRemoval
            val listId = checkNotNull(removed.entity.listId)
            if (rows.lists().findList(listId) == null) return@change LeavingHomeError.NotFound
            val items = rows.items().itemsOf(listId)
            when {
                // It is back already.
                items.any { it.id == removed.entity.id } -> {
                    null
                }

                items.size >= MAX_ITEMS -> {
                    LeavingHomeError.ListFull
                }

                else -> {
                    rows.takeBack(removed)
                    rows.insertAt(removed.entity, items, clock.now())
                    null
                }
            }
        }

    override suspend fun reorder(
        listId: Uuid,
        itemIds: List<Uuid>,
    ): LeavingHomeError? =
        database.change(log, "items: reorder") { rows ->
            val checks = rows.items().itemsOf(listId).filterNot { it.isTake }
            val places = itemIds.withIndex().associate { it.value to it.index }
            val now = clock.now()
            // One that was added since stays at the end.
            checks.sortedBy { places[it.id] ?: itemIds.size }.forEachIndexed { position, item ->
                if (item.position != position) {
                    rows.items().updateItem(item.copy(position = position, updatedAt = later(now, item.updatedAt)))
                }
            }
            null
        }
}

private class RoomRemoval(
    val entity: ItemEntity,
    /** The remembered setup that the removal made. */
    val setUpId: Uuid,
    /** The remembered setups that it took the place of. */
    val replaced: List<ItemEntity>,
) : Removal {
    override val item: Item = entity.toDomain()
}

/**
 * Forgets the setup that the removal made, without a trace, and remembers the ones before it again: as if the thing had
 * never been removed (AC-12). A setup that is gone was used to add the thing again, so nothing is left to take back.
 */
private suspend fun LeavingHomeDatabase.takeBack(removed: RoomRemoval) {
    if (items().findItem(removed.setUpId) == null) return
    items().deleteItem(removed.setUpId)
    removed.replaced.forEach {
        items().insertItem(it)
        deletedRecords().remove(it.id)
    }
}

/** Puts [item] back where it was. The things that moved into its place make room. */
private suspend fun LeavingHomeDatabase.insertAt(
    item: ItemEntity,
    items: List<ItemEntity>,
    now: Instant,
) {
    val beside = items.filter { it.isTake == item.isTake }
    if (beside.any { it.position == item.position }) shiftFrom(item.position, beside, now)
    items().insertItem(item)
    deletedRecords().remove(item.id)
}

private suspend fun LeavingHomeDatabase.shiftFrom(
    position: Int,
    items: List<ItemEntity>,
    now: Instant,
) {
    items.filter { it.position >= position }.forEach {
        items().updateItem(it.copy(position = it.position + 1, updatedAt = later(now, it.updatedAt)))
    }
}

/** Changes a thing under Yours, and nothing on a list. Saved as it was, nothing is written. */
internal suspend fun LeavingHomeDatabase.changeOwn(
    ownId: Uuid,
    draft: ItemDraft,
    now: Instant,
): LeavingHomeError? {
    val own = ownThings().find(ownId) ?: return LeavingHomeError.NotFound
    val changed = own.with(draft)
    if (changed != own) storeOwn(changed, now)
    return null
}

/** Yours takes over what was changed from [before] to [after] on a list, and nothing else of that copy (AC-32). */
private suspend fun LeavingHomeDatabase.takeOver(
    ownId: Uuid,
    before: ItemEntity,
    after: ItemEntity,
    now: Instant,
) {
    ownThings().find(ownId)?.let { storeOwn(it.takingOver(before, after), now) }
}

/**
 * Stores a thing under Yours. How it was set up when it was last removed is forgotten, so that the next copy has the
 * change (AC-32).
 */
private suspend fun LeavingHomeDatabase.storeOwn(
    own: OwnThingEntity,
    now: Instant,
) {
    ownThings().update(own.copy(updatedAt = later(now, own.updatedAt)))
    items().rememberedOwn(own.id).forEach { forget(it, now) }
}

/**
 * Puts a copy of a thing onto a list: as it was set up when last removed, which is then forgotten (AC-13), or as
 * [fresh] has it. A thing to take can be [onlyToday] (AC-20).
 */
internal suspend fun LeavingHomeDatabase.addCopy(
    listId: Uuid,
    remembered: List<ItemEntity>,
    now: Instant,
    onlyToday: Boolean,
    fresh: () -> ItemEntity,
): LeavingHomeError? {
    val items = items().itemsOf(listId)
    val refusal =
        when {
            lists().findList(listId) == null -> LeavingHomeError.NotFound
            items.size >= MAX_ITEMS -> LeavingHomeError.ListFull
            else -> null
        }
    if (refusal == null) {
        val setUp = remembered.maxByOrNull { it.updatedAt } ?: fresh()
        val item =
            setUp.copy(
                id = Uuid.random(),
                listId = listId,
                onlyToday = onlyToday && setUp.isTake,
                createdAt = now,
                updatedAt = now,
            )
        remembered.forEach { forget(it, now) }
        insertInItsPlace(item, items.filter { it.isTake == item.isTake }, now)
    }
    return refusal
}

/** How this item's thing was set up when it was last removed. */
private suspend fun LeavingHomeDatabase.rememberedLike(item: ItemEntity): List<ItemEntity> =
    (item.catalogCode?.let { items().remembered(it) } ?: item.ownId?.let { items().rememberedOwn(it) })
        .orEmpty()

/** Deletes an item or a remembered setup, and remembers its id (AC-121). */
internal suspend fun LeavingHomeDatabase.forget(
    item: ItemEntity,
    now: Instant,
) {
    items().deleteItem(item.id)
    deletedRecords().insert(DeletedRecordEntity(item.id, later(now, item.updatedAt)))
}

/** At the end of the things of its room, or at the end if none has that room (AC-20). */
private suspend fun LeavingHomeDatabase.insertInItsPlace(
    item: ItemEntity,
    section: List<ItemEntity>,
    now: Instant,
) {
    val hasRoom = !item.isTake && (item.roomCode != null || item.roomText != null)
    val lastOfRoom =
        section
            .lastOrNull { hasRoom && it.roomCode == item.roomCode && it.roomText == item.roomText }
    val position = lastOfRoom?.let { it.position + 1 } ?: ((section.maxOfOrNull { it.position } ?: -1) + 1)
    shiftFrom(position, section, now)
    items().insertItem(item.copy(position = position))
}

/** A ready-made thing as the collection has it, before the user changed anything. */
private fun ReadyThing.asNew(now: Instant): ItemEntity {
    val defaults = check
    return ItemEntity(
        id = Uuid.random(),
        listId = null,
        catalogCode = code,
        ownId = null,
        isTake = defaults == null,
        name = null,
        picture = code,
        kind = defaults?.kind?.name,
        wordReady = null,
        wordOther = null,
        temperature = defaults?.temperature,
        state = defaults?.state?.name,
        roomCode = defaults?.room?.let(Room::name),
        roomText = null,
        alwaysPhoto = false,
        onlyWhenEmpty = defaults?.onlyWhenEmpty == true,
        onlyToday = false,
        position = 0,
        createdAt = now,
        updatedAt = now,
    )
}
