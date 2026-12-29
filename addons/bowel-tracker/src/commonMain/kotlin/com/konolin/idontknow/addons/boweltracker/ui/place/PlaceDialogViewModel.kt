package com.konolin.idontknow.addons.boweltracker.ui.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** How storing the name in the open dialog is going. */
data class PlaceDialogState(
    val saving: Boolean = false,
    /** Why it wasn't stored, until the name changes. */
    val problem: BowelTrackerError? = null,
    /** The place as it is stored now: the dialog has nothing left to do. */
    val stored: Place.Own? = null,
)

/** The dialog that names a place, for a new one or for one that is renamed (AC-94, AC-107). */
class PlaceDialogViewModel(
    private val repository: PlaceRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(PlaceDialogState())
    val state: StateFlow<PlaceDialogState> = mutableState.asStateFlow()

    /** Counts the dialogs, so that the result of a write never lands in a later one. */
    private var dialog = 0

    /**
     * Stores [name] for [renamed], or for one more place. [builtInNames] are what the screen calls the built-in places,
     * which no other place can be called (AC-95).
     */
    fun save(
        name: PlaceName,
        builtInNames: List<String>,
        renamed: Place.Own?,
    ) {
        if (state.value.saving) return
        mutableState.value = PlaceDialogState(saving = true)
        val asked = dialog
        viewModelScope.launch {
            // Leaving the screen doesn't stop the write.
            val result =
                withContext(NonCancellable) {
                    if (renamed == null) add(name, builtInNames) else rename(renamed, name, builtInNames)
                }
            if (asked == dialog) mutableState.value = result
        }
    }

    fun forgetProblem() = mutableState.update { it.copy(problem = null) }

    /** For the next time the dialog opens. */
    fun clear() {
        dialog++
        mutableState.value = PlaceDialogState()
    }

    private suspend fun add(
        name: PlaceName,
        builtInNames: List<String>,
    ) = when (val added = repository.add(name, builtInNames)) {
        is Outcome.Success -> PlaceDialogState(stored = added.value)
        is Outcome.Failure -> PlaceDialogState(problem = added.error)
    }

    private suspend fun rename(
        place: Place.Own,
        name: PlaceName,
        builtInNames: List<String>,
    ): PlaceDialogState {
        val problem = repository.rename(place.id, name, builtInNames)
        return if (problem == null) {
            PlaceDialogState(stored = place.copy(name = name))
        } else {
            PlaceDialogState(problem = problem)
        }
    }
}
