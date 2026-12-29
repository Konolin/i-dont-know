package com.konolin.idontknow.domain

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.storage.AddedAddons
import com.konolin.idontknow.core.storage.AddedAddonsRepository
import com.konolin.idontknow.core.storage.MoveDirection
import com.konolin.idontknow.core.storage.SaveResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/** What the shell knows about the user's house. */
sealed interface Rooms {
    /** The stored list was read. */
    data class Loaded(
        /** The added addons in room order: two to a floor, from the ground floor up. */
        val addons: List<Addon>,
        /** Whether an addon of this version of the app isn't added yet. */
        val canAddMore: Boolean,
        /** Whether the stored list was damaged, so the user has to add the addons again (AC-44). */
        val wasReset: Boolean = false,
    ) : Rooms

    /** The list can't be read now. It isn't empty: say so, and offer [House.loadAgain]. */
    data object Unavailable : Rooms
}

/** What is known about the last change of the house. */
sealed interface HouseChange {
    /** Nothing is being changed, and nothing went wrong that the user hasn't been told. */
    data object None : HouseChange

    /** It is being stored. Until then nothing else can be changed. */
    data object Running : HouseChange

    sealed interface Failure : HouseChange

    /** The list couldn't be stored. The house is as it was (AC-45). */
    data object NotSaved : Failure

    /** The addon couldn't delete everything, so it is still added (AC-21). Deleting again finishes the job. */
    data object DataNotDeleted : Failure
}

/** Finds what an addon registered in Koin for its data. */
fun interface AddonDataSource {
    fun of(addon: Addon): AddonData
}

/** The addons the user has added, for every screen of the shell. There is one per app, so a retry reaches them all. */
class House(
    /** Every addon of this version of the app, in catalog order. */
    val registered: List<Addon>,
    private val added: AddedAddonsRepository,
    private val data: AddonDataSource,
    private val log: Logger,
) {
    private val attempts = MutableStateFlow(0)

    private val changes = MutableStateFlow<HouseChange>(HouseChange.None)

    /** Kept here and not in a screen, so a failure is still told after the user left the screen and came back. */
    val change: StateFlow<HouseChange> = changes.asStateFlow()

    /** The rooms now and after every change. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val rooms: Flow<Rooms> = attempts.flatMapLatest { added.addons }.map { it.toRooms() }

    /** Reads the list again after [Rooms.Unavailable]. */
    fun loadAgain() = attempts.update { it + 1 }

    /** Gives [addon] the last room (AC-14). Data it kept from before is there again (AC-18). */
    suspend fun add(addon: Addon) = change { added.add(addon.id).toChange() }

    /** Takes the room of [addon] away and leaves its data alone (AC-17). */
    suspend fun removeAndKeepData(addon: Addon) = change { added.remove(addon.id).toChange() }

    /** Deletes the data of [addon], and only then takes its room away (AC-19). */
    suspend fun removeAndDeleteData(addon: Addon) =
        change {
            when (val result = data.of(addon).deleteAllData()) {
                DeleteResult.Deleted -> {
                    added.remove(addon.id).toChange()
                }

                is DeleteResult.Failure -> {
                    log.e { "${addon.id}: delete failed: ${result.reason}" }
                    HouseChange.DataNotDeleted
                }
            }
        }

    /** Swaps the room of [addon] with the next one in that [direction] (AC-59). */
    suspend fun move(
        addon: Addon,
        direction: MoveDirection,
    ) = change { added.move(addon.id, direction, shown = registered.map { it.id }).toChange() }

    /** The user has been told about the [HouseChange.Failure]. */
    fun failureShown() = changes.update { if (it is HouseChange.Failure) HouseChange.None else it }

    /**
     * One change at a time; a second one is ignored. It also finishes when the caller is gone: leaving the screen must
     * not stop it halfway, with the data deleted and the addon still added.
     */
    private suspend fun change(store: suspend () -> HouseChange) {
        if (changes.getAndUpdate { HouseChange.Running } == HouseChange.Running) return
        withContext(NonCancellable) { changes.value = store() }
    }

    private fun SaveResult.toChange(): HouseChange =
        when (this) {
            SaveResult.SAVED -> HouseChange.None
            SaveResult.FAILED -> HouseChange.NotSaved
        }

    private fun AddedAddons.toRooms(): Rooms =
        when (this) {
            is AddedAddons.Loaded -> {
                // AC-24: an id that this version doesn't know stays in the stored list, but gets no room.
                val addons = ids.mapNotNull { id -> registered.find { it.id.value == id } }
                Rooms.Loaded(addons, canAddMore = addons.size < registered.size)
            }

            AddedAddons.Corrupt -> {
                Rooms.Loaded(addons = emptyList(), canAddMore = registered.isNotEmpty(), wasReset = true)
            }

            AddedAddons.Unavailable -> {
                Rooms.Unavailable
            }
        }
}
