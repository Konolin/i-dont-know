package com.konolin.idontknow.rearrange

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.storage.MoveDirection
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.HouseChange
import com.konolin.idontknow.domain.Rooms
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface RearrangeUiState {
    /** Only until the stored list is read. */
    data object Loading : RearrangeUiState

    /** The list of added addons can't be read now (AC-65). */
    data object Failed : RearrangeUiState

    data class Loaded(
        /** In room order. */
        val addons: List<Addon>,
        /** What went wrong with the last change, until the user has been told. */
        val failure: HouseChange.Failure?,
    ) : RearrangeUiState
}

class RearrangeViewModel(
    private val house: House,
) : ViewModel() {
    val state: StateFlow<RearrangeUiState> =
        combine(house.rooms, house.change) { rooms, change -> rooms.toUiState(change) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), RearrangeUiState.Loading)

    fun loadAgain() = house.loadAgain()

    /** Stores the new order at once. The list on the screen changes when that is done. */
    fun move(
        addon: Addon,
        direction: MoveDirection,
    ) {
        viewModelScope.launch { house.move(addon, direction) }
    }

    fun failureShown() = house.failureShown()

    private fun Rooms.toUiState(change: HouseChange): RearrangeUiState =
        when (this) {
            is Rooms.Loaded -> RearrangeUiState.Loaded(addons, failure = change as? HouseChange.Failure)
            Rooms.Unavailable -> RearrangeUiState.Failed
        }
}
