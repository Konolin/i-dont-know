package com.konolin.idontknow.domain

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.storage.AddedAddons
import com.konolin.idontknow.core.storage.AddedAddonsRepository
import com.konolin.idontknow.core.storage.SaveResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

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

/** How a change of the house ended. */
sealed interface HouseChange {
    /** It is on disk. */
    data object Saved : HouseChange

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

    /** The rooms now and after every change. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val rooms: Flow<Rooms> = attempts.flatMapLatest { added.addons }.map { it.toRooms() }

    /** Reads the list again after [Rooms.Unavailable]. */
    fun loadAgain() = attempts.update { it + 1 }

    /** Gives [addon] the last room (AC-14). Data it kept from before is there again (AC-18). */
    suspend fun add(addon: Addon): HouseChange = added.add(addon.id).toChange()

    /** Takes the room of [addon] away and leaves its data alone (AC-17). */
    suspend fun removeAndKeepData(addon: Addon): HouseChange = added.remove(addon.id).toChange()

    /** Deletes the data of [addon], and only then takes its room away (AC-19). */
    suspend fun removeAndDeleteData(addon: Addon): HouseChange =
        when (val result = data.of(addon).deleteAllData()) {
            DeleteResult.Deleted -> {
                removeAndKeepData(addon)
            }

            is DeleteResult.Failure -> {
                log.e { "${addon.id}: delete failed: ${result.reason}" }
                HouseChange.DataNotDeleted
            }
        }

    private fun SaveResult.toChange(): HouseChange =
        when (this) {
            SaveResult.SAVED -> HouseChange.Saved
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
