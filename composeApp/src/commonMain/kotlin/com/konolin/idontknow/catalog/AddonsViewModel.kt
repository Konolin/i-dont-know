package com.konolin.idontknow.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.HouseChange
import com.konolin.idontknow.domain.Rooms
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    private data class Dialog(
        val removing: Addon? = null,
        val isChanging: Boolean = false,
        val failure: HouseChange.Failure? = null,
    )

    private val dialog = MutableStateFlow(Dialog())

    val state: StateFlow<AddonsUiState> =
        combine(house.rooms, dialog) { rooms, dialog -> rooms.toUiState(dialog) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), AddonsUiState.Loading)

    fun loadAgain() = house.loadAgain()

    fun add(addon: Addon) = change { house.add(addon) }

    /** Asks what to do with the data of [addon] first (AC-16). */
    fun askToRemove(addon: Addon) = dialog.update { it.copy(removing = addon) }

    fun cancelRemoving() = dialog.update { it.copy(removing = null) }

    fun removeAndKeepData() = dialog.value.removing?.let { addon -> change { house.removeAndKeepData(addon) } }

    fun removeAndDeleteData() = dialog.value.removing?.let { addon -> change { house.removeAndDeleteData(addon) } }

    fun failureShown() = dialog.update { it.copy(failure = null) }

    /**
     * Leaving the screen doesn't stop a change halfway, with the data deleted and the addon still added.
     */
    private fun change(store: suspend () -> HouseChange) {
        dialog.value = Dialog(isChanging = true)
        viewModelScope.launch {
            val result = withContext(NonCancellable) { store() }
            dialog.value = Dialog(failure = result as? HouseChange.Failure)
        }
    }

    private fun Rooms.toUiState(dialog: Dialog): AddonsUiState =
        when (this) {
            is Rooms.Loaded -> {
                AddonsUiState.Loaded(
                    addons = house.registered.map { CatalogAddon(it, isAdded = it in addons) },
                    removing = dialog.removing,
                    isChanging = dialog.isChanging,
                    failure = dialog.failure,
                )
            }

            Rooms.Unavailable -> {
                AddonsUiState.Failed
            }
        }
}
