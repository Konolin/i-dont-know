package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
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
import kotlin.time.Clock
import kotlin.time.Instant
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
        /** The check whose summary stands in front of the hall (AC-60). */
        val summary: Uuid?,
    ) : HallUiState
}

/** The addon's start screen. Until 004 T8 builds the hall, it is a picker of lists. */
class HallViewModel(
    private val lists: ListRepository,
    private val checks: CheckEndingRepository,
    history: CheckHistoryRepository,
    private val clock: Clock,
) : ViewModel() {
    private val own = MutableStateFlow(Own(clock.now()))

    private data class Own(
        /** When the screen was last shown, which the summary's twelve hours are counted to. */
        val now: Instant,
        val startFailed: Boolean = false,
        val naming: Naming? = null,
        val opening: Uuid? = null,
    )

    val state: StateFlow<HallUiState> =
        combine(lists.lists, history.lastLeft, own) { read, last, own ->
            val summary = (last as? Outcome.Success)?.value?.takeIf { it.showsSummaryAt(own.now) }
            when {
                read !is Outcome.Success || last !is Outcome.Success || own.startFailed -> {
                    HallUiState.Failed
                }

                // There is always a list once the first ones are made.
                read.value.isEmpty() -> {
                    HallUiState.Loading
                }

                else -> {
                    val canAdd = read.value.size < MAX_LISTS
                    HallUiState.Loaded(read.value, canAdd, own.naming, own.opening, summary?.checkId)
                }
            }
            // Nothing old is replayed once the screen has been away: the lists would flash where a summary belongs.
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS, replayExpirationMillis = 0),
            HallUiState.Loading,
        )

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

    /** The summary may have run out while the app was away. */
    fun resumed() = own.update { it.copy(now = clock.now()) }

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
