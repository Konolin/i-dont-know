package com.konolin.idontknow.domain

import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.storage.AddedAddons
import com.konolin.idontknow.core.storage.AddedAddonsRepository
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

/** The addons the user has added, for every screen of the shell. There is one per app, so a retry reaches them all. */
class House(
    /** Every addon of this version of the app, in catalog order. */
    val registered: List<Addon>,
    added: AddedAddonsRepository,
) {
    private val attempts = MutableStateFlow(0)

    /** The rooms now and after every change. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val rooms: Flow<Rooms> = attempts.flatMapLatest { added.addons }.map { it.toRooms() }

    /** Reads the list again after [Rooms.Unavailable]. */
    fun loadAgain() = attempts.update { it + 1 }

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
