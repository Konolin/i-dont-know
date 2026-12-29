package com.konolin.idontknow.core.storage

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.okio.OkioStorage
import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.AddonId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.job
import okio.FileSystem
import okio.IOException
import okio.SYSTEM

/** What is known about the addons the user has added. */
public sealed interface AddedAddons {
    /** The stored list. */
    public data class Loaded(
        /** Addon ids as stored, in room order. One may belong to an addon that this version no longer has (AC-24). */
        val ids: List<String>,
    ) : AddedAddons

    /** The stored list is damaged. Treat it as empty and say so; the next [AddedAddonsRepository.add] replaces it. */
    public data object Corrupt : AddedAddons

    /** The list can't be read now, for example because the phone is locked. Never treat this as empty. */
    public data object Unavailable : AddedAddons
}

/** Whether a change of the list was stored. */
public enum class SaveResult {
    /** It is on disk. */
    SAVED,

    /** Nothing changed; the stored list is as it was. */
    FAILED,
}

/** Which way an addon goes in the room order. */
public enum class MoveDirection {
    /** Towards the first room, on the ground floor. */
    EARLIER,

    /** Towards the last room, on the highest floor. */
    LATER,
}

/**
 * Remembers which addons the user added, in room order, across restarts (spec 000 AC-23). It keeps ids as they are and
 * knows nothing about which addons exist; the shell compares them with `registeredAddons`.
 */
public class AddedAddonsRepository(
    files: ProtectedFiles,
    private val log: Logger,
) {
    private val scope = CoroutineScope(SupervisorJob() + files.io)
    private val store =
        DataStoreFactory.create(
            storage = OkioStorage(FileSystem.SYSTEM, StoredListSerializer, producePath = { files.addedAddons }),
            scope = scope,
        )

    init {
        files.onClose { scope.coroutineContext.job.cancelAndJoin() }
    }

    /**
     * The list now and after every change. After [AddedAddons.Unavailable] it ends: collect it again to try again.
     */
    public val addons: Flow<AddedAddons> =
        store.data
            .map { stored ->
                when (stored) {
                    is StoredList.Ids -> AddedAddons.Loaded(stored.ids)
                    StoredList.Damaged -> AddedAddons.Corrupt
                }
            }.catch { error ->
                if (error !is IOException) throw error
                log.e(error) { "added addons: read failed" }
                emit(AddedAddons.Unavailable)
            }

    /** Puts [addon] last in the room order. Changes nothing if it is already added. Replaces a damaged list. */
    public suspend fun add(addon: AddonId): SaveResult =
        change { stored ->
            val ids = (stored as? StoredList.Ids)?.ids.orEmpty()
            if (addon.value in ids) stored else StoredList.Ids(ids + addon.value)
        }

    /** Takes [addon] off the list. Its data is not touched. A damaged list stays, so the user still hears of it. */
    public suspend fun remove(addon: AddonId): SaveResult =
        change { stored -> if (stored is StoredList.Ids) StoredList.Ids(stored.ids - addon.value) else stored }

    /**
     * Swaps [addon] with the next one of [shown] in that [direction], and changes nothing if there is none. The ids
     * that aren't in [shown] keep their place, so an addon that this version doesn't have doesn't move (AC-59).
     */
    public suspend fun move(
        addon: AddonId,
        direction: MoveDirection,
        shown: Collection<AddonId>,
    ): SaveResult =
        change { stored ->
            if (stored is StoredList.Ids) {
                StoredList.Ids(stored.ids.withMoved(addon.value, direction, shown.map { it.value }))
            } else {
                stored
            }
        }

    private suspend fun change(edit: (StoredList) -> StoredList): SaveResult =
        try {
            store.updateData(edit)
            SaveResult.SAVED
        } catch (error: IOException) {
            log.e(error) { "added addons: save failed" }
            SaveResult.FAILED
        }
}

private fun List<String>.withMoved(
    id: String,
    direction: MoveDirection,
    shown: Collection<String>,
): List<String> {
    val from = indexOf(id)
    val places =
        when (direction) {
            MoveDirection.EARLIER -> from - 1 downTo 0
            MoveDirection.LATER -> from + 1..lastIndex
        }
    val to = places.firstOrNull { this[it] in shown }
    if (from < 0 || to == null) return this
    return mapIndexed { place, other ->
        when (place) {
            from -> this[to]
            to -> id
            else -> other
        }
    }
}
