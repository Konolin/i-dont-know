package com.konolin.idontknow.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.Rooms
import com.konolin.idontknow.home.ROOMS_PER_FLOOR
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface MenuUiState {
    /** Only until the stored list is read. */
    data object Loading : MenuUiState

    /** The list of added addons can't be read now, so nobody knows the floors (AC-65). */
    data object Failed : MenuUiState

    data class Loaded(
        /** The addons on each floor in room order, the ground floor first. There is always a ground floor. */
        val floors: List<List<Addon>>,
        /** Whether there are two rooms to swap (AC-57). */
        val canRearrange: Boolean,
    ) : MenuUiState
}

class MenuViewModel(
    private val house: House,
) : ViewModel() {
    val state: StateFlow<MenuUiState> =
        house.rooms
            .map { it.toUiState() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), MenuUiState.Loading)

    fun loadAgain() = house.loadAgain()

    private fun Rooms.toUiState(): MenuUiState =
        when (this) {
            is Rooms.Loaded -> {
                MenuUiState.Loaded(
                    floors = addons.chunked(ROOMS_PER_FLOOR).ifEmpty { listOf(emptyList()) },
                    canRearrange = addons.size > 1,
                )
            }

            Rooms.Unavailable -> {
                MenuUiState.Failed
            }
        }
}
