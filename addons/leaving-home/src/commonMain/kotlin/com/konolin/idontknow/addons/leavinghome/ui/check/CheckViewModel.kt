package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckBoard
import com.konolin.idontknow.addons.leavinghome.domain.CheckNote
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.OpenCheck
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

sealed interface CheckUiState {
    /** Only until the list and its check are read. */
    data object Loading : CheckUiState

    data object Failed : CheckUiState

    /** The list was deleted: there is nothing left to check. */
    data object Gone : CheckUiState

    data class Loaded(
        val list: LeavingList,
        val board: CheckBoard,
        val stayHome: Boolean,
        /** The time zone the check was started in, or null while there is none. */
        val timeZoneId: String?,
        /** The thing whose sheet is open (AC-44). */
        val sheet: Checked?,
        /** The thing whose note is being written (AC-46). */
        val noteOf: Checked?,
        /** The note in its dialog wasn't stored (AC-109). */
        val noteFailed: Boolean,
        /** The last other change wasn't stored (AC-109). */
        val saveFailed: Boolean,
    ) : CheckUiState
}

/** What can be done on the check screen. */
internal interface CheckEvents {
    fun toggle(thing: Checked)

    fun setSkipped(
        itemId: Uuid,
        isSkipped: Boolean,
    )

    fun setStayHome(stayHome: Boolean)

    fun saveNote(
        itemId: Uuid,
        note: CheckNote?,
    )

    /** Opens the sheet of a thing, or closes it with null. */
    fun openSheet(itemId: Uuid?)

    fun editNote(itemId: Uuid?)
}

/** While the check is being finished nothing on it changes: a tap would start a new one. */
internal object NoChanges : CheckEvents {
    override fun toggle(thing: Checked) = Unit

    override fun setSkipped(
        itemId: Uuid,
        isSkipped: Boolean,
    ) = Unit

    override fun setStayHome(stayHome: Boolean) = Unit

    override fun saveNote(
        itemId: Uuid,
        note: CheckNote?,
    ) = Unit

    override fun openSheet(itemId: Uuid?) = Unit

    override fun editNote(itemId: Uuid?) = Unit
}

class CheckViewModel(
    private val id: Uuid,
    lists: ListRepository,
    private val checks: CheckRepository,
) : ViewModel(),
    CheckEvents {
    private data class Own(
        val sheet: Uuid? = null,
        val noteOf: Uuid? = null,
        val noteFailed: Boolean = false,
        val saveFailed: Boolean = false,
    )

    private val own = MutableStateFlow(Own())

    val state: StateFlow<CheckUiState> =
        combine(lists.lists, checks.open(id), own) { read, check, own ->
            if (read !is Outcome.Success || check !is Outcome.Success) {
                CheckUiState.Failed
            } else {
                read.value.find { it.id == id }?.let { loaded(it, check.value, own) } ?: CheckUiState.Gone
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), CheckUiState.Loading)

    init {
        // No removal can be undone any more once the check is opened (AC-52). A failure is logged, and the next
        // opening tries again.
        viewModelScope.launch { withContext(NonCancellable) { checks.tidy(id) } }
    }

    private fun loaded(
        list: LeavingList,
        check: OpenCheck?,
        own: Own,
    ): CheckUiState.Loaded {
        val board = CheckBoard.of(list, check)
        val things = (board.checks + board.takes).associateBy { it.item.id }
        return CheckUiState.Loaded(
            list = list,
            board = board,
            stayHome = check?.stayHome == true,
            timeZoneId = check?.timeZoneId,
            sheet = own.sheet?.let(things::get),
            noteOf = own.noteOf?.let(things::get),
            noteFailed = own.noteFailed,
            saveFailed = own.saveFailed,
        )
    }

    /** A tap on a thing ticks it, or takes the tick away (AC-42). */
    override fun toggle(thing: Checked) =
        write {
            if (thing.isTicked) checks.untick(id, thing.item.id) else checks.tick(id, thing.item.id)
        }

    override fun setSkipped(
        itemId: Uuid,
        isSkipped: Boolean,
    ) = write { checks.setSkipped(id, itemId, isSkipped) }

    override fun setStayHome(stayHome: Boolean) = write { checks.setStayHome(id, stayHome) }

    /** The dialog stays with what was typed until the note is stored, and says so itself if it isn't (AC-109). */
    override fun saveNote(
        itemId: Uuid,
        note: CheckNote?,
    ) {
        own.update { it.copy(noteFailed = false) }
        viewModelScope.launch {
            val error = withContext(NonCancellable) { checks.setNote(id, itemId, note) }
            if (error == null) editNote(null) else own.update { it.copy(noteFailed = true) }
        }
    }

    override fun openSheet(itemId: Uuid?) = own.update { it.copy(sheet = itemId) }

    override fun editNote(itemId: Uuid?) = own.update { it.copy(noteOf = itemId, noteFailed = false) }

    fun errorShown() = own.update { it.copy(saveFailed = false) }

    /** NonCancellable: leaving the screen at once must not lose the write. */
    private fun write(change: suspend () -> LeavingHomeError?) {
        viewModelScope.launch {
            val error = withContext(NonCancellable) { change() }
            // The sheet closes, or it would lie over the message.
            if (error != null) own.update { it.copy(saveFailed = true, sheet = null) }
        }
    }
}
