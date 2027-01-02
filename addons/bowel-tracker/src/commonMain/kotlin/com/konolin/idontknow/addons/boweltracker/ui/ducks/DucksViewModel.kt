package com.konolin.idontknow.addons.boweltracker.ui.ducks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Cabinet
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.shownDuck
import com.konolin.idontknow.addons.boweltracker.domain.unlockedDucks
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone

sealed interface DucksUiState {
    /** Only until the entries are read. */
    data object Loading : DucksUiState

    /** The entries can't be read now (AC-50). */
    data object Failed : DucksUiState

    data class Loaded(
        val unlocked: Set<Duck>,
        /** How many entries there are, which says how far a duck is that moves in by their number. */
        val entries: Int,
        /** The one on the toilet. */
        val shown: Duck,
        /** The one on the card: the one tapped, or the shown one (AC-79). */
        val picked: Duck,
        /** The last choice could not be stored (AC-82). */
        val changeFailed: Boolean,
    ) : DucksUiState
}

private data class Flock(
    val entries: Int,
    val unlocked: Set<Duck>,
)

/** The ducks that moved in, and the choice of the one on the toilet. */
class DucksViewModel(
    entries: BowelEntryRepository,
    private val settings: BowelSettingsRepository,
    currentTimeZone: () -> TimeZone,
    worker: CoroutineDispatcher,
) : ViewModel() {
    private val tapped = MutableStateFlow<Duck?>(null)
    private val changeFailed = MutableStateFlow(false)

    private val flock =
        entries.entries
            .map { read ->
                (read as? Outcome.Success)?.value?.let {
                    Flock(it.size, unlockedDucks(it.size, Cabinet.of(it, currentTimeZone())))
                }
            }.flowOn(worker)

    val state: StateFlow<DucksUiState> =
        combine(flock, settings.settings, tapped, changeFailed) { flock, settings, tapped, changeFailed ->
            if (flock == null) {
                DucksUiState.Failed
            } else {
                // While the choice can't be read the Classic one sits there.
                val shown = shownDuck((settings as? Outcome.Success)?.value?.duck, flock.unlocked)
                DucksUiState.Loaded(flock.unlocked, flock.entries, shown, tapped ?: shown, changeFailed)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), DucksUiState.Loading)

    fun show(duck: Duck) {
        tapped.value = duck
        changeFailed.value = false
    }

    fun use(duck: Duck) {
        tapped.value = duck
        changeFailed.value = false
        viewModelScope.launch {
            // Leaving the screen doesn't stop the write.
            val error = withContext(NonCancellable) { settings.change { it.copy(duck = duck) } }
            changeFailed.value = error != null
        }
    }
}
