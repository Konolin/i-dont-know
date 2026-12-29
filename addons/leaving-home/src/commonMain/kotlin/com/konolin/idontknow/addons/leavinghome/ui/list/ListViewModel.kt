package com.konolin.idontknow.addons.leavinghome.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Removal
import com.konolin.idontknow.addons.leavinghome.domain.StarterNames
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

/** The dialog that is open over a list. */
sealed interface ListDialog {
    data class Rename(
        val error: LeavingHomeError? = null,
    ) : ListDialog

    data object ConfirmDelete : ListDialog
}

/** What is said at the bottom of a list. */
sealed interface ListMessage {
    data class Removed(
        val removal: Removal,
    ) : ListMessage

    data object SaveFailed : ListMessage

    data object DeleteFailed : ListMessage
}

/** What the user can do on the screen of a list. */
interface ListEvents {
    fun open(dialog: ListDialog)

    fun closeDialog()

    fun messageShown()

    fun rename(
        name: ListName,
        starterNames: StarterNames,
    )

    fun delete()

    fun remove(itemId: Uuid)

    fun putBack(removal: Removal)

    fun reorder(itemIds: List<Uuid>)
}

sealed interface ListUiState {
    /** Only until the list is read. */
    data object Loading : ListUiState

    data object Failed : ListUiState

    /** The list was deleted: there is nothing left to show. */
    data object Gone : ListUiState

    data class Loaded(
        val list: LeavingList,
        /** The only list can't be deleted (AC-18). */
        val canDelete: Boolean,
        val dialog: ListDialog?,
        val message: ListMessage?,
        /** Counts the changes that weren't stored, so the screen shows the stored order again (AC-109). */
        val failures: Int,
    ) : ListUiState
}

class ListViewModel(
    private val id: Uuid,
    private val lists: ListRepository,
    private val items: ItemRepository,
) : ViewModel(),
    ListEvents {
    private val own = MutableStateFlow(Own())

    private data class Own(
        val dialog: ListDialog? = null,
        val message: ListMessage? = null,
        val failures: Int = 0,
    )

    val state: StateFlow<ListUiState> =
        combine(lists.lists, own) { read, own ->
            if (read !is Outcome.Success) {
                ListUiState.Failed
            } else {
                val list = read.value.find { it.id == id }
                if (list == null) {
                    ListUiState.Gone
                } else {
                    ListUiState.Loaded(list, read.value.size > 1, own.dialog, own.message, own.failures)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), ListUiState.Loading)

    override fun open(dialog: ListDialog) {
        own.update { it.copy(dialog = dialog) }
    }

    override fun closeDialog() {
        own.update { it.copy(dialog = null) }
    }

    override fun messageShown() {
        own.update { it.copy(message = null) }
    }

    override fun rename(
        name: ListName,
        starterNames: StarterNames,
    ) = write {
        val error = lists.rename(id, name, starterNames)
        own.update { it.copy(dialog = error?.let { failed -> ListDialog.Rename(failed) }) }
    }

    override fun delete() =
        write {
            closeDialog()
            if (lists.delete(id) != null) own.update { it.copy(message = ListMessage.DeleteFailed) }
        }

    override fun remove(itemId: Uuid) =
        write {
            when (val removed = items.remove(itemId)) {
                is Outcome.Success -> own.update { it.copy(message = ListMessage.Removed(removed.value)) }
                is Outcome.Failure -> saveFailed()
            }
        }

    override fun putBack(removal: Removal) = write { if (items.putBack(removal) != null) saveFailed() }

    override fun reorder(itemIds: List<Uuid>) = write { if (items.reorder(id, itemIds) != null) saveFailed() }

    private fun saveFailed() = own.update { it.copy(message = ListMessage.SaveFailed, failures = it.failures + 1) }

    /** NonCancellable: leaving the screen at once must not lose the write. */
    private fun write(change: suspend () -> Unit) {
        viewModelScope.launch { withContext(NonCancellable) { change() } }
    }
}
