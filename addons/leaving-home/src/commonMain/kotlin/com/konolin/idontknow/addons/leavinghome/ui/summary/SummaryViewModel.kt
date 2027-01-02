package com.konolin.idontknow.addons.leavinghome.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

sealed interface SummaryUiState {
    data object Loading : SummaryUiState

    /** There is no such check, or it couldn't be read. */
    data object Failed : SummaryUiState

    data class Loaded(
        val check: EndedCheck,
        /** The list a new check would be of: the same one, or the next if that one was deleted (AC-61). */
        val newCheckList: Uuid?,
        val now: Instant,
        /** Putting the summary away couldn't be stored (AC-109). */
        val saveFailed: Boolean,
    ) : SummaryUiState
}

class SummaryViewModel(
    private val id: Uuid,
    lists: ListRepository,
    private val history: CheckHistoryRepository,
    private val clock: Clock,
) : ViewModel() {
    private val own = MutableStateFlow(Own(clock.now()))

    private data class Own(
        val now: Instant,
        val saveFailed: Boolean = false,
    )

    val state: StateFlow<SummaryUiState> =
        combine(history.ended(id), lists.lists, own) { ended, read, own ->
            val check = (ended as? Outcome.Success)?.value
            if (check == null) {
                SummaryUiState.Failed
            } else {
                val all = (read as? Outcome.Success)?.value.orEmpty()
                val same = all.find { it.id == check.listId } ?: all.firstOrNull()
                SummaryUiState.Loaded(check, same?.id, own.now, own.saveFailed)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), SummaryUiState.Loading)

    /** "Today" and "yesterday" are counted from now, also after a night. */
    fun resumed() = own.update { it.copy(now = clock.now()) }

    /** The user is done with the summary (AC-62). NonCancellable: leaving the screen at once must not lose it. */
    fun putAway() {
        viewModelScope.launch {
            val error = withContext(NonCancellable) { history.putSummariesAway() }
            if (error != null) own.update { it.copy(saveFailed = true) }
        }
    }

    fun errorShown() = own.update { it.copy(saveFailed = false) }
}
