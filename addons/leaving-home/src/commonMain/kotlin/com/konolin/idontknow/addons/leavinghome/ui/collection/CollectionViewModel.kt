package com.konolin.idontknow.addons.leavinghome.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.OwnThing
import com.konolin.idontknow.addons.leavinghome.domain.OwnThingRepository
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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
        /** The things under Yours, of both tabs (AC-19). */
        val own: List<OwnThing>,
        /** How often each of them is on the list. */
        val ownCounts: Map<Uuid, Int>,
        /** How many were added since the collection was opened. */
        val added: Int,
        /** Why the last tap added nothing. */
        val error: LeavingHomeError?,
    ) : CollectionUiState
}

class CollectionViewModel(
    private val id: Uuid,
    /** Whether a thing to take that is added here leaves the list again after today. */
    private val onlyToday: Boolean,
    lists: ListRepository,
    private val ownThings: OwnThingRepository,
    private val items: ItemRepository,
) : ViewModel() {
    private val error = MutableStateFlow<LeavingHomeError?>(null)

    /** What the list held when the collection was opened: whatever else it holds now was added since (AC-21). */
    private var atOpen: Set<Uuid>? = null

    val state: StateFlow<CollectionUiState> =
        combine(lists.lists, ownThings.ownThings, error) { read, yours, error ->
            if (read !is Outcome.Success || yours !is Outcome.Success) {
                CollectionUiState.Failed
            } else {
                read.value
                    .find { it.id == id }
                    ?.let { loaded(it, yours.value, error) }
                    ?: CollectionUiState.Gone
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), CollectionUiState.Loading)

    private fun loaded(
        list: LeavingList,
        yours: List<OwnThing>,
        error: LeavingHomeError?,
    ): CollectionUiState.Loaded {
        val things = list.checks + list.takes
        val ids = things.map { it.id }.toSet()
        val before = atOpen ?: ids.also { atOpen = it }
        return CollectionUiState.Loaded(
            list = list,
            counts = things.mapNotNull { it.thing }.groupingBy { it }.eachCount(),
            own = yours,
            ownCounts = things.mapNotNull { it.ownId }.groupingBy { it }.eachCount(),
            added = (ids - before).size,
            error = error,
        )
    }

    fun add(thing: ReadyThing) = adding { items.addThing(id, thing, onlyToday) }

    fun addOwn(ownId: Uuid) = adding { ownThings.addToList(id, ownId, onlyToday) }

    private fun adding(write: suspend () -> LeavingHomeError?) {
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the write.
            error.value = withContext(NonCancellable) { write() }
        }
    }

    fun errorShown() {
        error.value = null
    }
}
