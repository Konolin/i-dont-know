package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.Cabinet
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

sealed interface TrophiesUiState {
    /** Only until the entries are read. */
    data object Loading : TrophiesUiState

    /** The entries can't be read now (AC-50). */
    data object Failed : TrophiesUiState

    data class Loaded(
        val cabinet: Cabinet,
        /** The one on the card: the one tapped, or the first found one. Null only while there is neither. */
        val shown: Trophy?,
        /** This year is left out of the date on the card. */
        val year: Int,
    ) : TrophiesUiState
}

/** The trophy cabinet. */
class TrophiesViewModel(
    repository: BowelEntryRepository,
    clock: Clock,
    currentTimeZone: () -> TimeZone,
    worker: CoroutineDispatcher,
) : ViewModel() {
    private val tapped = MutableStateFlow<Trophy?>(null)

    private val cabinet =
        repository.entries
            .map { entries ->
                when (entries) {
                    is Outcome.Failure -> null
                    is Outcome.Success -> Cabinet.of(entries.value, currentTimeZone())
                }
            }.flowOn(worker)

    val state: StateFlow<TrophiesUiState> =
        combine(cabinet, tapped) { cabinet, tapped ->
            if (cabinet == null) {
                TrophiesUiState.Failed
            } else {
                TrophiesUiState.Loaded(
                    cabinet = cabinet,
                    shown = tapped ?: Trophy.entries.firstOrNull { cabinet.completion(it) != null },
                    year = clock.now().toLocalDateTime(currentTimeZone()).year,
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), TrophiesUiState.Loading)

    fun show(trophy: Trophy) {
        tapped.value = trophy
    }
}
