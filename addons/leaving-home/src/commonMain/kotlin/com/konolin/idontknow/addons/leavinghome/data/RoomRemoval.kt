package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.Removal
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Taking a thing off a list, by its minus or because it was only today, and putting it back.

internal class RoomRemoval(
    val entity: ItemEntity,
    /** The remembered setup that the removal made. */
    val setUpId: Uuid,
    /** The remembered setups that it took the place of. */
    val replaced: List<ItemEntity>,
) : Removal {
    override val item: Item = entity.toDomain()
}

/**
 * Takes a thing off its list. How it was set up stays, but not whether it was only today (AC-13). The answer is what
 * it takes to put it back.
 */
internal suspend fun LeavingHomeDatabase.takeOff(
    item: ItemEntity,
    now: Instant,
): Removal {
    val replaced = rememberedLike(item)
    replaced.forEach { forget(it, now) }
    forget(item, now)
    val setUp =
        item.copy(
            id = Uuid.random(),
            listId = null,
            onlyToday = false,
            position = 0,
            createdAt = now,
            updatedAt = now,
        )
    items().insertItem(setUp)
    return RoomRemoval(item, setUp.id, replaced)
}

/**
 * Forgets the setup that the removal made, without a trace, and remembers the ones before it again: as if the thing had
 * never been removed (AC-12). A setup that is gone was used to add the thing again, so nothing is left to take back.
 */
internal suspend fun LeavingHomeDatabase.takeBack(removed: RoomRemoval) {
    if (items().findItem(removed.setUpId) == null) return
    items().deleteItem(removed.setUpId)
    removed.replaced.forEach {
        items().insertItem(it)
        deletedRecords().remove(it.id)
    }
}

/** How this item's thing was set up when it was last removed. */
private suspend fun LeavingHomeDatabase.rememberedLike(item: ItemEntity): List<ItemEntity> =
    (item.catalogCode?.let { items().remembered(it) } ?: item.ownId?.let { items().rememberedOwn(it) })
        .orEmpty()
