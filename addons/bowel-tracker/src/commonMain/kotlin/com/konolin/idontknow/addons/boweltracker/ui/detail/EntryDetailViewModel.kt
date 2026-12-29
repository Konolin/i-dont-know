package com.konolin.idontknow.addons.boweltracker.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Money
import com.konolin.idontknow.addons.boweltracker.domain.ObserveShownDuckUseCase
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.domain.earned
import com.konolin.idontknow.addons.boweltracker.domain.localDateTime
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.uuid.Uuid

sealed interface EntryDetailUiState {
    /** Only until the entry is read. */
    data object Loading : EntryDetailUiState

    /** The entry can't be read now. */
    data object Failed : EntryDetailUiState

    /** There is no such entry any more. */
    data object Gone : EntryDetailUiState

    data class Loaded(
        val date: DateLabel,
        val time: LocalTime,
        val rating: Rating,
        /** In the order of [EntryKind]. */
        val kinds: List<EntryKind>,
        val place: Place?,
        val minutes: Minutes?,
        /** Null for a sitting that isn't counted. */
        val earned: Money?,
        val stoolType: StoolType?,
        /** Null without a location. The coordinates are never shown (AC-10). */
        val accuracyMeters: Int?,
        val description: EntryDescription,
        val duck: Duck,
    ) : EntryDetailUiState
}

class EntryDetailViewModel(
    id: Uuid,
    repository: BowelEntryRepository,
    observeShownDuck: ObserveShownDuckUseCase,
    private val clock: Clock,
    private val currentTimeZone: () -> TimeZone,
) : ViewModel() {
    val state: StateFlow<EntryDetailUiState> =
        combine(repository.entries, observeShownDuck()) { entries, duck ->
            when (entries) {
                is Outcome.Success -> entries.value.find { it.id == id }?.detail(duck) ?: EntryDetailUiState.Gone
                is Outcome.Failure -> EntryDetailUiState.Failed
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), EntryDetailUiState.Loading)

    private fun BowelEntry.detail(duck: Duck): EntryDetailUiState {
        val deviceTimeZone = currentTimeZone()
        val dateTime = localDateTime(deviceTimeZone)
        return EntryDetailUiState.Loaded(
            date = DateLabel.of(dateTime.date, today = clock.now().toLocalDateTime(deviceTimeZone).date),
            time = dateTime.time,
            rating = rating,
            kinds = kinds.sorted(),
            place = place,
            minutes = minutes,
            earned = earned(),
            stoolType = stoolType,
            accuracyMeters = location?.accuracyMeters?.roundToInt(),
            description = description,
            duck = duck,
        )
    }
}
