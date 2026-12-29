package com.konolin.idontknow.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.domain.DoneToday
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.PartOfWeek
import com.konolin.idontknow.domain.Rooms
import com.konolin.idontknow.domain.partOfWeek
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface HomeUiState {
    /** Whether there are two rooms to swap (AC-67). */
    val canRearrange: Boolean get() = false

    /** Only until the stored list is read, so the screen stays blank instead of flashing something. */
    data object Loading : HomeUiState

    /** The stored list can't be read now (AC-44). */
    data object Failed : HomeUiState

    data class Loaded(
        /** In room order. */
        val addons: List<Addon>,
        /** The addons used today, once they have answered (AC-53). */
        val doneToday: Set<AddonId>,
        /** Whether there is a free room that leads to the catalog (AC-51). */
        val hasFreeRoom: Boolean,
        /** Whether the user has to add the addons again (AC-44). */
        val wasReset: Boolean,
    ) : HomeUiState {
        override val canRearrange = addons.size > 1
    }
}

class HomeViewModel(
    private val house: House,
    private val doneToday: DoneToday,
    private val clock: Clock,
) : ViewModel() {
    private val now = MutableStateFlow(currentPartOfWeek())

    /** For the line under the title (AC-66). */
    val partOfWeek: StateFlow<PartOfWeek> = now.asStateFlow()

    // The rooms don't wait for the addons to answer: getting into one is what Home is for.
    // When the user comes back, the last answers stay until the new ones are there, so no tick goes off and on.
    private val addonsDoneToday: Flow<Set<AddonId>> =
        doneToday.answers
            .map { answers -> answers.statuses.filterValues { it is TodayStatus.Done }.keys }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), initialValue = emptySet())

    val state: StateFlow<HomeUiState> =
        combine(house.rooms, addonsDoneToday) { rooms, done -> rooms.toUiState(done) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), HomeUiState.Loading)

    fun loadAgain() = house.loadAgain()

    /** The user came to Home, perhaps hours after the last time. */
    fun askAgain() {
        now.value = currentPartOfWeek()
        doneToday.askAgain()
    }

    private fun currentPartOfWeek(): PartOfWeek =
        clock.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).partOfWeek()

    private fun Rooms.toUiState(done: Set<AddonId>): HomeUiState =
        when (this) {
            is Rooms.Loaded -> {
                HomeUiState.Loaded(
                    addons = addons,
                    doneToday = done,
                    hasFreeRoom = canAddMore && addons.isNotEmpty(),
                    wasReset = wasReset,
                )
            }

            Rooms.Unavailable -> {
                HomeUiState.Failed
            }
        }
}
