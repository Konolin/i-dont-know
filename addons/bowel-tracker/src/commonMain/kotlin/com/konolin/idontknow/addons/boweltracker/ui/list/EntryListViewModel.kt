package com.konolin.idontknow.addons.boweltracker.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.ui.EntrySummary
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import com.konolin.idontknow.addons.boweltracker.ui.summary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlin.time.Clock

sealed interface EntryListUiState {
    /** Only until the entries are read. */
    data object Loading : EntryListUiState

    /** The entries can't be read now. */
    data object Failed : EntryListUiState

    data class Loaded(
        /** Newest first. */
        val entries: List<EntrySummary>,
    ) : EntryListUiState
}

class EntryListViewModel(
    repository: BowelEntryRepository,
    clock: Clock,
    currentTimeZone: () -> TimeZone,
) : ViewModel() {
    val state: StateFlow<EntryListUiState> =
        repository.entries
            .map { entries ->
                when (entries) {
                    is Outcome.Success -> {
                        val now = clock.now()
                        EntryListUiState.Loaded(entries.value.map { it.summary(now, currentTimeZone()) })
                    }

                    is Outcome.Failure -> {
                        EntryListUiState.Failed
                    }
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), EntryListUiState.Loading)
}
