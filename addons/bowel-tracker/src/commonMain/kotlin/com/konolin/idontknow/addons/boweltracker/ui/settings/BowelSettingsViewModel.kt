package com.konolin.idontknow.addons.boweltracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.MAX_OWN_PLACES
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.isSameAs
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A place in the list, with the number of entries at it (AC-107). */
data class PlaceRow(
    val place: Place,
    val entries: Int,
)

/** What is asked on top of the settings. */
sealed interface SettingsDialog {
    data object NewPlace : SettingsDialog

    data class EditPlace(
        val place: Place.Own,
    ) : SettingsDialog

    data class DeletePlace(
        val place: Place.Own,
        val entries: Int,
        val deleting: Boolean = false,
        val failed: Boolean = false,
    ) : SettingsDialog
}

sealed interface BowelSettingsUiState {
    /** Only until what is shown is read. */
    data object Loading : BowelSettingsUiState

    /** It can't be read now (AC-50). */
    data object Failed : BowelSettingsUiState

    data class Loaded(
        val guessMinutes: Boolean,
        val places: List<PlaceRow>,
        /** The last change of a setting wasn't stored (AC-96). */
        val saveFailed: Boolean,
        val dialog: SettingsDialog?,
    ) : BowelSettingsUiState {
        val placesFull: Boolean get() = places.count { it.place is Place.Own } >= MAX_OWN_PLACES
    }
}

/** What the screen adds to what is stored. */
private data class Asking(
    val saveFailed: Boolean = false,
    val dialog: SettingsDialog? = null,
)

class BowelSettingsViewModel(
    private val settings: BowelSettingsRepository,
    private val places: PlaceRepository,
    entries: BowelEntryRepository,
) : ViewModel() {
    private val asking = MutableStateFlow(Asking())

    val state: StateFlow<BowelSettingsUiState> =
        combine(settings.settings, places.places, entries.entries, asking) { stored, own, all, asking ->
            if (stored is Outcome.Success && own is Outcome.Success && all is Outcome.Success) {
                BowelSettingsUiState.Loaded(
                    guessMinutes = stored.value.guessMinutes,
                    places = rows(own.value, all.value),
                    saveFailed = asking.saveFailed,
                    dialog = asking.dialog,
                )
            } else {
                BowelSettingsUiState.Failed
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), BowelSettingsUiState.Loading)

    /** The switch shows what is stored, so after a failure it shows the old value again. */
    fun setGuess(on: Boolean) {
        viewModelScope.launch {
            val failed = withContext(NonCancellable) { settings.change { it.copy(guessMinutes = on) } != null }
            asking.value = asking.value.copy(saveFailed = failed)
        }
    }

    fun ask(dialog: SettingsDialog?) {
        asking.value = asking.value.copy(dialog = dialog)
    }

    fun delete() {
        val dialog = asking.value.dialog as? SettingsDialog.DeletePlace ?: return
        if (dialog.deleting) return
        ask(dialog.copy(deleting = true, failed = false))
        viewModelScope.launch {
            // Leaving the screen doesn't stop it.
            val failed = withContext(NonCancellable) { places.delete(dialog.place.id) != null }
            ask(if (failed) dialog.copy(failed = true) else null)
        }
    }

    private fun rows(
        own: List<Place.Own>,
        entries: List<BowelEntry>,
    ): List<PlaceRow> {
        val builtIn = PlaceTag.entries.map { Place.BuiltIn(it) }
        return (builtIn + own).map { place ->
            PlaceRow(place, entries = entries.count { it.place?.isSameAs(place) == true })
        }
    }
}
