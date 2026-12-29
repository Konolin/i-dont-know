package com.konolin.idontknow.addons.boweltracker.ui.bathroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.ObserveShownDuckUseCase
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.kindLine
import com.konolin.idontknow.addons.boweltracker.ui.EntrySummary
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import com.konolin.idontknow.addons.boweltracker.ui.summary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.uuid.Uuid

sealed interface BathroomUiState {
    /** Only until the entries are read. */
    data object Loading : BathroomUiState

    /** The entries can't be read now (AC-50). */
    data object Failed : BathroomUiState

    data class Loaded(
        /** The entry with the latest entry time, or none while there is no entry. */
        val latest: EntrySummary?,
        val duck: Duck,
        val line: DuckLine,
    ) : BathroomUiState
}

/** The room of one visit: it lives until the room is left, also while a screen is open on top of it. */
class BathroomViewModel(
    repository: BowelEntryRepository,
    observeShownDuck: ObserveShownDuckUseCase,
    private val clock: Clock,
    private val currentTimeZone: () -> TimeZone,
) : ViewModel() {
    /** The entries already seen in this visit, to tell which one was saved since. */
    private var seen: Set<Uuid>? = null
    private var saved: Uuid? = null

    val state: StateFlow<BathroomUiState> =
        combine(repository.entries, observeShownDuck()) { entries, duck ->
            when (entries) {
                is Outcome.Failure -> BathroomUiState.Failed
                is Outcome.Success -> loaded(entries.value, duck)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), BathroomUiState.Loading)

    /** [entries] are newest first. */
    private fun loaded(
        entries: List<BowelEntry>,
        duck: Duck,
    ): BathroomUiState.Loaded {
        seen?.let { known ->
            entries.filterNot { it.id in known }.maxByOrNull { it.createdAt }?.let { saved = it.id }
        }
        seen = seen.orEmpty() + entries.map { it.id }
        // The duck talks about the entry just saved until that entry is deleted (AC-59).
        val justSaved = entries.find { it.id == saved }
        return BathroomUiState.Loaded(
            latest = entries.firstOrNull()?.summary(clock.now(), currentTimeZone()),
            duck = duck,
            line = justSaved?.let { kindLine(it.kinds.sorted()) } ?: DuckLine.Hello,
        )
    }
}
