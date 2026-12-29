package com.konolin.idontknow.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.HouseChange
import com.konolin.idontknow.domain.Rooms
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface AddonsUiState {
    /** Only until the stored list is read. */
    data object Loading : AddonsUiState

    /** The stored list can't be read now, so nobody knows what is added (AC-44). */
    data object Failed : AddonsUiState

    data class Loaded(
        /** Every addon of this version of the app, in catalog order. */
        val addons: List<CatalogAddon>,
        /** The addon the user is asked about, while the dialog is open (AC-16). */
        val removing: Addon?,
        /** Whether a change is being stored. Until then nothing else can be changed. */
        val isChanging: Boolean,
        /** What went wrong with the last change, until the user has been told. */
        val failure: HouseChange.Failure?,
    ) : AddonsUiState
}

data class CatalogAddon(
    val addon: Addon,
    val isAdded: Boolean,
)

class AddonsViewModel(
    private val house: House,
) : ViewModel() {
    private val removing = MutableStateFlow<Addon?>(null)

    val state: StateFlow<AddonsUiState> =
        combine(house.rooms, house.change, removing) { rooms, change, removing -> rooms.toUiState(change, removing) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), AddonsUiState.Loading)

    fun loadAgain() = house.loadAgain()

    fun add(addon: Addon) {
        viewModelScope.launch { house.add(addon) }
    }

    /** Asks what to do with the data of [addon] first (AC-16). */
    fun askToRemove(addon: Addon) {
        removing.value = addon
    }

    fun cancelRemoving() {
        removing.value = null
    }

    fun removeAndKeepData() = remove(house::removeAndKeepData)

    fun removeAndDeleteData() = remove(house::removeAndDeleteData)

    fun failureShown() = house.failureShown()

    private fun remove(change: suspend (Addon) -> Unit) {
        val addon = removing.getAndUpdate { null } ?: return
        viewModelScope.launch { change(addon) }
    }

    private fun Rooms.toUiState(
        change: HouseChange,
        removing: Addon?,
    ): AddonsUiState =
        when (this) {
            is Rooms.Loaded -> {
                AddonsUiState.Loaded(
                    addons = house.registered.map { CatalogAddon(it, isAdded = it in addons) },
                    removing = removing,
                    isChanging = change == HouseChange.Running,
                    failure = change as? HouseChange.Failure,
                )
            }

            Rooms.Unavailable -> {
                AddonsUiState.Failed
            }
        }
}
