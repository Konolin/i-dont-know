package com.konolin.idontknow.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.domain.DoneToday
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.domain.Rooms
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface TodayUiState {
    /** Until every addon has answered, so that no row jumps from one group to the other. */
    data object Loading : TodayUiState

    /** The list of added addons can't be read now (AC-65). */
    data object Failed : TodayUiState

    /** Both groups in room order. With neither, no addon is added (AC-56). */
    data class Loaded(
        val done: List<DoneAddon>,
        val todo: List<TodoAddon>,
    ) : TodayUiState
}

data class DoneAddon(
    val addon: Addon,
    /** When the user did something in it, for the latest one today, where the phone is now. */
    val latest: LocalTime,
)

data class TodoAddon(
    val addon: Addon,
    /** Whether the addon couldn't tell, so it may have been used after all (AC-55). */
    val isUnknown: Boolean,
)

class TodayViewModel(
    private val house: House,
    private val doneToday: DoneToday,
) : ViewModel() {
    val state: StateFlow<TodayUiState> =
        doneToday.answers
            .map { it.toUiState() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), TodayUiState.Loading)

    fun loadAgain() = house.loadAgain()

    fun askAgain() = doneToday.askAgain()

    private fun DoneToday.Answers.toUiState(): TodayUiState =
        when (rooms) {
            is Rooms.Loaded -> {
                val done = mutableListOf<DoneAddon>()
                val todo = mutableListOf<TodoAddon>()
                rooms.addons.forEach { addon ->
                    when (val status = statuses.getValue(addon.id)) {
                        is TodayStatus.Done -> done += DoneAddon(addon, status.latest.toLocalTime())
                        TodayStatus.NotYet -> todo += TodoAddon(addon, isUnknown = false)
                        TodayStatus.Unknown -> todo += TodoAddon(addon, isUnknown = true)
                    }
                }
                TodayUiState.Loaded(done, todo)
            }

            Rooms.Unavailable -> {
                TodayUiState.Failed
            }
        }
}

private fun Instant.toLocalTime(): LocalTime = toLocalDateTime(TimeZoneContext.System.currentTimeZone()).time
