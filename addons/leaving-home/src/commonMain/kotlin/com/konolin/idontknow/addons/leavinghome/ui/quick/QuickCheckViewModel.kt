package com.konolin.idontknow.addons.leavinghome.ui.quick

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.nextList
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.uuid.Uuid

/** What the quick action opens. */
sealed interface QuickTarget {
    data object Loading : QuickTarget

    data object Failed : QuickTarget

    /** The check screen of the list, or its collection if it has nothing in it (AC-5). */
    data class Open(
        val listId: Uuid,
        val isEmpty: Boolean,
        /** Checks that were to be deleted by now couldn't be, so all are still there (AC-110). */
        val deleteFailed: Boolean,
    ) : QuickTarget
}

/**
 * Finds the next list, once: what is shown doesn't change to another list while the user is on it, also when finishing
 * its check makes another list the next one.
 */
class QuickCheckViewModel(
    lists: ListRepository,
    endings: CheckEndingRepository,
    history: CheckHistoryRepository,
) : ViewModel() {
    private val found = MutableStateFlow<QuickTarget>(QuickTarget.Loading)
    val target: StateFlow<QuickTarget> = found.asStateFlow()

    init {
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the writes.
            val (error, deleting) =
                withContext(NonCancellable) {
                    val starting = lists.ensureStarterLists()
                    // A check left open for half a day doesn't decide the list (AC-59).
                    endings.closeOld()
                    starting to history.deleteOld()
                }
            val all = lists.lists.first() as? Outcome.Success
            val open = endings.openList.first() as? Outcome.Success
            val next = all?.let { read -> nextList(read.value, open?.value) }
            found.value =
                if (error != null || open == null || next == null) {
                    QuickTarget.Failed
                } else {
                    QuickTarget.Open(next.id, next.isEmpty, deleteFailed = deleting != null)
                }
        }
    }

    fun deleteFailureShown() {
        found.update { if (it is QuickTarget.Open) it.copy(deleteFailed = false) else it }
    }
}

private val LeavingList.isEmpty: Boolean get() = checks.isEmpty() && takes.isEmpty()
