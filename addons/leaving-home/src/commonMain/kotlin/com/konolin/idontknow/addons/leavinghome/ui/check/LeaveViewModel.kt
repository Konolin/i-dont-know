package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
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
import kotlin.uuid.Uuid

data class LeaveState(
    /** Another list whose check hasn't ended, which has to be continued or closed first (AC-40). */
    val other: LeavingList? = null,
    /** Whether the user is asked about what is left (AC-56). */
    val isAsking: Boolean = false,
    /** The check is being finished. */
    val isLeaving: Boolean = false,
    val hasLeft: Boolean = false,
    /** The finished check, if it got a stamp to show (AC-58). */
    val stamped: Uuid? = null,
    /** Goes up each time the key has to go back. */
    val keyReturns: Int = 0,
    /** A check couldn't be finished or closed (AC-109). */
    val failed: Boolean = false,
)

/** How the check is left. */
internal interface LeaveEvents {
    /** The key is in the lock. With [isSomethingLeft] the user is asked first. */
    fun leave(isSomethingLeft: Boolean)

    fun leaveAnyway()

    /** Back to checking, from the question about what is left. */
    fun stay()

    /** Closes the check of another list, so that this one can start (AC-40). */
    fun closeOther(listId: Uuid)

    /** The check screen is in front, at first or again, perhaps after a night. */
    fun resumed()
}

class LeaveViewModel(
    private val id: Uuid,
    lists: ListRepository,
    private val checks: CheckEndingRepository,
) : ViewModel(),
    LeaveEvents {
    private val own = MutableStateFlow(LeaveState())

    val state: StateFlow<LeaveState> =
        combine(lists.lists, checks.openList, own) { read, open, own ->
            // What can't be read is said by the check itself.
            val otherId = (open as? Outcome.Success)?.value?.takeIf { it != id }
            own.copy(other = (read as? Outcome.Success)?.value?.find { it.id == otherId })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), LeaveState())

    override fun leave(isSomethingLeft: Boolean) {
        if (isSomethingLeft) own.update { it.copy(isAsking = true) } else finish()
    }

    override fun leaveAnyway() {
        own.update { it.copy(isAsking = false) }
        finish()
    }

    override fun stay() = own.update { it.copy(isAsking = false, keyReturns = it.keyReturns + 1) }

    /** NonCancellable: leaving the screen at once must not lose the write. */
    override fun closeOther(listId: Uuid) {
        viewModelScope.launch {
            val error = withContext(NonCancellable) { checks.close(listId) }
            if (error != null) own.update { it.copy(failed = true) }
        }
    }

    /** A check left open for half a day has ended (AC-59). A failure is logged, and the next time tries again. */
    override fun resumed() {
        viewModelScope.launch { withContext(NonCancellable) { checks.closeOld() } }
    }

    fun errorShown() = own.update { it.copy(failed = false) }

    private fun finish() {
        if (own.value.isLeaving) return
        own.update { it.copy(isLeaving = true) }
        viewModelScope.launch {
            val finished = withContext(NonCancellable) { checks.finish(id) }
            own.update {
                when (finished) {
                    is Outcome.Success -> {
                        it.copy(hasLeft = true, stamped = finished.value)
                    }

                    // The check stays open and the key goes back (AC-109).
                    is Outcome.Failure -> {
                        it.copy(isLeaving = false, failed = true, keyReturns = it.keyReturns + 1)
                    }
                }
            }
        }
    }
}
