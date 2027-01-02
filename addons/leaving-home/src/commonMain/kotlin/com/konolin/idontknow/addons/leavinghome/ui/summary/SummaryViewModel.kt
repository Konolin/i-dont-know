package com.konolin.idontknow.addons.leavinghome.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.nextList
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

    /** The user has confirmed, and the check is being deleted. */
    data object Deleting : SummaryUiState

    /** The user has just deleted it (AC-67). */
    data object Deleted : SummaryUiState

    data class Loaded(
        val check: EndedCheck,
        /** The list a new check would be of: the same one, or the next if that one was deleted (AC-61). */
        val newCheckList: Uuid?,
        val now: Instant,
        /** Putting the summary away couldn't be stored (AC-109). */
        val saveFailed: Boolean,
        /** Deleting the check couldn't be done (AC-110). */
        val deleteFailed: Boolean = false,
        /** The user is asked whether to delete it (AC-67). */
        val isAsking: Boolean = false,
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
        val deleteFailed: Boolean = false,
        val isAsking: Boolean = false,
        /** From the moment the user confirms: the check is gone before the deleting is done. */
        val isDeleting: Boolean = false,
        val isDeleted: Boolean = false,
    )

    val state: StateFlow<SummaryUiState> =
        combine(history.ended(id), lists.lists, own) { ended, read, own ->
            val check = (ended as? Outcome.Success)?.value
            when {
                own.isDeleted -> {
                    SummaryUiState.Deleted
                }

                own.isDeleting -> {
                    SummaryUiState.Deleting
                }

                check == null -> {
                    SummaryUiState.Failed
                }

                else -> {
                    val all = (read as? Outcome.Success)?.value.orEmpty()
                    val same = nextList(all, check.listId)
                    SummaryUiState.Loaded(check, same?.id, own.now, own.saveFailed, own.deleteFailed, own.isAsking)
                }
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

    fun ask(isAsking: Boolean) = own.update { it.copy(isAsking = isAsking) }

    /** Deletes the check for good (AC-67). */
    fun delete() {
        own.update { it.copy(isAsking = false, isDeleting = true) }
        viewModelScope.launch {
            val error = withContext(NonCancellable) { history.delete(id) }
            own.update { it.copy(isDeleting = false, deleteFailed = error != null, isDeleted = error == null) }
        }
    }

    fun errorShown() = own.update { it.copy(saveFailed = false, deleteFailed = false) }
}
