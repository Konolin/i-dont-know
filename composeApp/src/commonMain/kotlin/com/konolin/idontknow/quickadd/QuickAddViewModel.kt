package com.konolin.idontknow.quickadd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.QuickAction
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.Rooms
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface QuickAddUiState {
    /** Only until the stored list is read. */
    data object Loading : QuickAddUiState

    /** The list of added addons can't be read now (AC-65). */
    data object Failed : QuickAddUiState

    data class Loaded(
        /** In room order. Empty if no added addon has a quick action (AC-64). */
        val actions: List<QuickAdd>,
    ) : QuickAddUiState
}

data class QuickAdd(
    val addon: Addon,
    val action: QuickAction,
)

class QuickAddViewModel(
    private val house: House,
) : ViewModel() {
    val state: StateFlow<QuickAddUiState> =
        house.rooms
            .map { it.toUiState() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), QuickAddUiState.Loading)

    fun loadAgain() = house.loadAgain()

    private fun Rooms.toUiState(): QuickAddUiState =
        when (this) {
            is Rooms.Loaded -> {
                QuickAddUiState.Loaded(
                    addons.mapNotNull { addon -> addon.quickAction?.let { QuickAdd(addon, it) } },
                )
            }

            Rooms.Unavailable -> {
                QuickAddUiState.Failed
            }
        }
}
