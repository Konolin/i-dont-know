package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckBoard
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.LastLeft
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.MAX_LISTS
import com.konolin.idontknow.addons.leavinghome.domain.OpenCheck
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.domain.StarterNames
import com.konolin.idontknow.addons.leavinghome.domain.nextList
import com.konolin.idontknow.addons.leavinghome.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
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

/** What the sign on the door says about the next list (AC-4, AC-5). */
sealed interface Sign {
    data class Start(
        val checks: Int,
        val takes: Int,
    ) : Sign

    /** There is an open check of the list. */
    data class Continue(
        val left: Int,
        val total: Int,
    ) : Sign

    /** The list has nothing in it. */
    data object AddItems : Sign
}

/** The door: the next list and what its sign says. */
data class Door(
    val list: LeavingList,
    val sign: Sign,
    /** The sign names the list only if there is another one. */
    val isNamed: Boolean,
)

sealed interface HallUiState {
    /** Only until the lists are read. */
    data object Loading : HallUiState

    /** The lists or the checks can't be read, or the first lists can't be made. */
    data object Failed : HallUiState

    /**
     * The summary of [checkId] stands in front of the hall (AC-60). It reads its own check, so that it can be put
     * away even if the rest of the hall can't be read.
     */
    data class Summary(
        val checkId: Uuid,
    ) : HallUiState

    data class Loaded(
        val lists: List<LeavingList>,
        val canAdd: Boolean,
        val door: Door,
        /** The check at the bottom of the hall: the latest that has ended (AC-7). */
        val latest: EndedCheck?,
        /** The stamps in the frame, of the latest finished checks, the newest first (AC-6). */
        val stamps: List<Stamp?>,
        /** The time the clock shows. */
        val now: Instant,
        val naming: Naming?,
        /** A list that was just made and is to be opened (AC-15). */
        val opening: Uuid?,
        /** Checks that were to be deleted by now couldn't be, so all are still there (AC-110). */
        val deleteFailed: Boolean,
    ) : HallUiState
}

/** How many stamps the frame holds. */
private const val FRAMED = 3

private const val MINUTE_MILLIS = 60_000L

/** The addon's start screen. */
class HallViewModel(
    private val lists: ListRepository,
    checks: CheckRepository,
    private val endings: CheckEndingRepository,
    private val history: CheckHistoryRepository,
    private val clock: Clock,
) : ViewModel() {
    private val own = MutableStateFlow(Own(clock.now()))

    private data class Own(
        /** When the screen was last shown, which the clock shows and the summary's twelve hours are counted to. */
        val now: Instant,
        val startFailed: Boolean = false,
        val naming: Naming? = null,
        val opening: Uuid? = null,
        val deleteFailed: Boolean = false,
    )

    /** The list of the open check with what is stored of it, or null while there is none. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val open: Flow<Outcome<Pair<Uuid, OpenCheck?>?>> =
        endings.openList.flatMapLatest { read ->
            when {
                read !is Outcome.Success -> flowOf(Outcome.Failure(LeavingHomeError.StorageFailed))
                read.value == null -> flowOf(Outcome.Success(null))
                else -> checks.open(read.value).map { check -> check.withList(read.value) }
            }
        }

    private data class Checks(
        val last: Outcome<LastLeft?>,
        val all: Outcome<List<EndedCheck>>,
        val open: Outcome<Pair<Uuid, OpenCheck?>?>,
    )

    val state: StateFlow<HallUiState> =
        combine(lists.lists, combine(history.lastLeft, history.all, open, ::Checks), own) { read, stored, own ->
            val summary = (stored.last as? Outcome.Success)?.value?.takeIf { it.showsSummaryAt(own.now) }
            when {
                read !is Outcome.Success || own.startFailed || stored.last !is Outcome.Success -> {
                    HallUiState.Failed
                }

                summary != null -> {
                    HallUiState.Summary(summary.checkId)
                }

                stored.all !is Outcome.Success || stored.open !is Outcome.Success -> {
                    HallUiState.Failed
                }

                // There is always a list once the first ones are made.
                read.value.isEmpty() -> {
                    HallUiState.Loading
                }

                else -> {
                    loaded(read.value, stored.all.value, stored.open.value, own)
                }
            }
            // Nothing old is replayed once the screen has been away: the hall would flash where a summary belongs.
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
            closeOld()
        }
    }

    private fun loaded(
        all: List<LeavingList>,
        ended: List<EndedCheck>,
        open: Pair<Uuid, OpenCheck?>?,
        own: Own,
    ): HallUiState.Loaded {
        val next = checkNotNull(nextList(all, open?.first))
        return HallUiState.Loaded(
            lists = all,
            canAdd = all.size < MAX_LISTS,
            door = Door(next, sign(next, open?.takeIf { it.first == next.id }?.second), isNamed = all.size > 1),
            latest = ended.firstOrNull(),
            stamps = ended.filterNot { it.isClosed }.take(FRAMED).map { it.stamp },
            now = own.now,
            naming = own.naming,
            opening = own.opening,
            deleteFailed = own.deleteFailed,
        )
    }

    private fun sign(
        list: LeavingList,
        check: OpenCheck?,
    ): Sign {
        if (list.checks.isEmpty() && list.takes.isEmpty()) return Sign.AddItems
        val board = CheckBoard.of(list, check)
        return if (check == null) {
            Sign.Start(board.checks.size, board.takes.size)
        } else {
            Sign.Continue(board.left, board.total)
        }
    }

    /**
     * When the addon is opened, a check left open for half a day ends (AC-59) and checks that have been kept long
     * enough are deleted (AC-105). The next opening tries again after a failure; one to delete is also said
     * (AC-110).
     */
    private suspend fun closeOld() {
        val error =
            withContext(NonCancellable) {
                endings.closeOld()
                history.deleteOld()
            }
        if (error != null) own.update { it.copy(deleteFailed = true) }
    }

    fun deleteFailureShown() = own.update { it.copy(deleteFailed = false) }

    /** The summary may have run out, and the open check too, while the app was away. */
    fun resumed() {
        own.update { it.copy(now = clock.now()) }
        viewModelScope.launch { closeOld() }
    }

    /** How long until the clock shows the next minute. */
    fun millisToNextMinute(): Long = MINUTE_MILLIS - clock.now().toEpochMilliseconds().mod(MINUTE_MILLIS)

    /** The clock shows the present time also while the hall stays open (AC-3). */
    fun tick() = own.update { it.copy(now = clock.now()) }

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

private fun Outcome<OpenCheck?>.withList(listId: Uuid): Outcome<Pair<Uuid, OpenCheck?>?> =
    when (this) {
        is Outcome.Success -> Outcome.Success(listId to value)
        is Outcome.Failure -> Outcome.Failure(error)
    }
