package com.konolin.idontknow.addons.leavinghome.ui.take

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Removal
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

/** What is said at the bottom of the things to take. */
sealed interface TakeMessage {
    data class Removed(
        val removal: Removal,
    ) : TakeMessage

    data object SaveFailed : TakeMessage
}

sealed interface TakeUiState {
    /** Only until the lists are read. */
    data object Loading : TakeUiState

    data object Failed : TakeUiState

    /** The list is gone. */
    data object Gone : TakeUiState

    data class Loaded(
        /** All lists, to pick from. */
        val lists: List<LeavingList>,
        /** The one whose things are shown. */
        val list: LeavingList,
        val message: TakeMessage?,
    ) : TakeUiState
}

/** What can be done with the message at the bottom. */
internal interface TakeEvents {
    fun messageShown()

    fun putBack(removal: Removal)
}

class TakeViewModel(
    openedWith: Uuid,
    lists: ListRepository,
    private val items: ItemRepository,
) : ViewModel(),
    TakeEvents {
    private data class Own(
        val listId: Uuid,
        val message: TakeMessage? = null,
    )

    private val own = MutableStateFlow(Own(openedWith))

    val state: StateFlow<TakeUiState> =
        combine(lists.lists, own) { read, own ->
            if (read !is Outcome.Success) {
                TakeUiState.Failed
            } else {
                val list = read.value.find { it.id == own.listId }
                if (list == null) TakeUiState.Gone else TakeUiState.Loaded(read.value, list, own.message)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), TakeUiState.Loading)

    /** An Undo belongs to the list it was offered on, so it goes with the change of list. */
    fun choose(listId: Uuid) = own.update { Own(listId) }

    override fun messageShown() = own.update { it.copy(message = null) }

    fun remove(itemId: Uuid) =
        write {
            when (val removed = items.remove(itemId)) {
                is Outcome.Success -> own.update { it.copy(message = TakeMessage.Removed(removed.value)) }
                is Outcome.Failure -> own.update { it.copy(message = TakeMessage.SaveFailed) }
            }
        }

    override fun putBack(removal: Removal) =
        write {
            if (items.putBack(removal) != null) own.update { it.copy(message = TakeMessage.SaveFailed) }
        }

    /** NonCancellable: leaving the screen at once must not lose the write. */
    private fun write(change: suspend () -> Unit) {
        viewModelScope.launch { withContext(NonCancellable) { change() } }
    }
}
