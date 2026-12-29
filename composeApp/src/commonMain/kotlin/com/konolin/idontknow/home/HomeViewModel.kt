package com.konolin.idontknow.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.Rooms
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface HomeUiState {
    /** Only until the stored list is read, so the screen stays blank instead of flashing something. */
    data object Loading : HomeUiState

    /** The stored list can't be read now (AC-44). */
    data object Failed : HomeUiState

    data class Loaded(
        /** In room order. */
        val addons: List<Addon>,
        /** Whether there is a free room that leads to the catalog (AC-51). */
        val hasFreeRoom: Boolean,
        /** Whether the user has to add the addons again (AC-44). */
        val wasReset: Boolean,
    ) : HomeUiState
}

class HomeViewModel(
    private val house: House,
) : ViewModel() {
    val state: StateFlow<HomeUiState> =
        house.rooms
            .map { it.toUiState() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), HomeUiState.Loading)

    fun loadAgain() = house.loadAgain()

    private fun Rooms.toUiState(): HomeUiState =
        when (this) {
            is Rooms.Loaded -> {
                HomeUiState.Loaded(addons, hasFreeRoom = canAddMore && addons.isNotEmpty(), wasReset = wasReset)
            }

            Rooms.Unavailable -> {
                HomeUiState.Failed
            }
        }
}
