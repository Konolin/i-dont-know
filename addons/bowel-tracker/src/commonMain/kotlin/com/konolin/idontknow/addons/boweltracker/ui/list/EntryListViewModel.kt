package com.konolin.idontknow.addons.boweltracker.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.domain.localDateTime
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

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

/** What a list shows of an entry: neither its description nor its location (AC-4). */
data class EntrySummary(
    val id: Uuid,
    val date: DateLabel,
    val timeOfDay: TimeOfDay,
    val place: Place?,
    /** In the order of [EntryKind]. */
    val kinds: List<EntryKind>,
    val rating: Rating,
)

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

private fun BowelEntry.summary(
    now: Instant,
    deviceTimeZone: TimeZone,
): EntrySummary {
    val time = localDateTime(deviceTimeZone)
    return EntrySummary(
        id = id,
        date = DateLabel.of(time.date, today = now.toLocalDateTime(deviceTimeZone).date),
        timeOfDay = TimeOfDay.of(time.time),
        place = place,
        kinds = kinds.sorted(),
        rating = rating,
    )
}
