package com.konolin.idontknow.addons.leavinghome.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

sealed interface HistoryUiState {
    data object Loading : HistoryUiState

    data object Failed : HistoryUiState

    data class Loaded(
        /** The newest first. */
        val checks: List<EndedCheck>,
        /** The check whose card is shown (AC-64). */
        val chosen: EndedCheck?,
        val now: Instant,
    ) : HistoryUiState
}

/** The earlier checks (AC-63, AC-64). */
class HistoryViewModel(
    history: CheckHistoryRepository,
    private val clock: Clock,
) : ViewModel() {
    private val own = MutableStateFlow(Own(clock.now()))

    private data class Own(
        val now: Instant,
        val chosen: Uuid? = null,
    )

    val state: StateFlow<HistoryUiState> =
        combine(history.all, own) { read, own ->
            when (read) {
                is Outcome.Success -> {
                    HistoryUiState.Loaded(read.value, read.value.find { it.id == own.chosen }, own.now)
                }

                is Outcome.Failure -> {
                    HistoryUiState.Failed
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), HistoryUiState.Loading)

    /** "Today" and "yesterday" are counted from now. */
    fun resumed() = own.update { it.copy(now = clock.now()) }

    /** Shows the card of a check, or closes it with null. */
    fun choose(id: Uuid?) = own.update { it.copy(chosen = id) }
}
