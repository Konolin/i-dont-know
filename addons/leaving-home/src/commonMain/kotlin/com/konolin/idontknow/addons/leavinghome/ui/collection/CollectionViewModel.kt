package com.konolin.idontknow.addons.leavinghome.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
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

sealed interface CollectionUiState {
    /** Only until the list is read. */
    data object Loading : CollectionUiState

    data object Failed : CollectionUiState

    /** The list is gone: there is nothing to add to. */
    data object Gone : CollectionUiState

    data class Loaded(
        val list: LeavingList,
        /** How often each ready-made thing is on the list (AC-21). */
        val counts: Map<ReadyThing, Int>,
        /** How many were added since the collection was opened. */
        val added: Int,
        /** Why the last tap added nothing. */
        val error: LeavingHomeError?,
    ) : CollectionUiState
}

class CollectionViewModel(
    private val id: Uuid,
    lists: ListRepository,
    private val items: ItemRepository,
) : ViewModel() {
    private val own = MutableStateFlow(Own())

    private data class Own(
        val added: Int = 0,
        val error: LeavingHomeError? = null,
    )

    val state: StateFlow<CollectionUiState> =
        combine(lists.lists, own) { read, own ->
            if (read !is Outcome.Success) {
                CollectionUiState.Failed
            } else {
                val list = read.value.find { it.id == id }
                if (list == null) {
                    CollectionUiState.Gone
                } else {
                    val counts = (list.checks + list.takes).mapNotNull { it.thing }.groupingBy { it }.eachCount()
                    CollectionUiState.Loaded(list, counts, own.added, own.error)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), CollectionUiState.Loading)

    fun add(thing: ReadyThing) {
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the write.
            val error = withContext(NonCancellable) { items.addThing(id, thing) }
            own.update { it.copy(added = if (error == null) it.added + 1 else it.added, error = error) }
        }
    }

    fun errorShown() = own.update { it.copy(error = null) }
}
