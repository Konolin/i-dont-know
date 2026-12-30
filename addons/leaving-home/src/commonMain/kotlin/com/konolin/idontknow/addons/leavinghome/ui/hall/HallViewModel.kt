package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.MAX_LISTS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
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

/** The dialog for a new list, while it is open. */
data class Naming(
    val error: LeavingHomeError? = null,
)

sealed interface HallUiState {
    /** Only until the lists are read. */
    data object Loading : HallUiState

    /** The lists can't be read, or the first ones can't be made. */
    data object Failed : HallUiState

    data class Loaded(
        val lists: List<LeavingList>,
        val canAdd: Boolean,
        val naming: Naming?,
        /** A list that was just made and is to be opened (AC-15). */
        val opening: Uuid?,
    ) : HallUiState
}

/** The addon's start screen. Until 004 T8 builds the hall, it is a picker of lists. */
class HallViewModel(
    private val lists: ListRepository,
    private val checks: CheckEndingRepository,
) : ViewModel() {
    private val own = MutableStateFlow(Own())

    private data class Own(
        val startFailed: Boolean = false,
        val naming: Naming? = null,
        val opening: Uuid? = null,
    )

    val state: StateFlow<HallUiState> =
        combine(lists.lists, own) { read, own ->
            when {
                read !is Outcome.Success || own.startFailed -> HallUiState.Failed

                // There is always a list once the first ones are made.
                read.value.isEmpty() -> HallUiState.Loading

                else -> HallUiState.Loaded(read.value, read.value.size < MAX_LISTS, own.naming, own.opening)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), HallUiState.Loading)

    init {
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the write.
            val error = withContext(NonCancellable) { lists.ensureStarterLists() }
            own.update { it.copy(startFailed = error != null) }
            // A check left open for half a day ends when the addon is opened (AC-59). A failure is logged, and the
            // next opening tries again.
            withContext(NonCancellable) { checks.closeOld() }
        }
    }

    fun startNaming() = own.update { it.copy(naming = Naming()) }

    fun stopNaming() = own.update { it.copy(naming = null) }

    fun add(
        name: ListName,
        starterNames: StarterNames,
    ) {
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the write.
            when (val added = withContext(NonCancellable) { lists.add(name, starterNames) }) {
                is Outcome.Success -> own.update { it.copy(naming = null, opening = added.value) }
                is Outcome.Failure -> own.update { it.copy(naming = it.naming?.copy(error = added.error)) }
            }
        }
    }

    fun opened() = own.update { it.copy(opening = null) }
}
