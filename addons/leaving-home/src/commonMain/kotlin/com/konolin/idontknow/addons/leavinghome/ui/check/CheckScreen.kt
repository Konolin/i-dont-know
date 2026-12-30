package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay_off
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay_on
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_add
import com.konolin.idontknow.addons.leavinghome.ui.AddTile
import com.konolin.idontknow.addons.leavinghome.ui.SwitchRow
import com.konolin.idontknow.addons.leavinghome.ui.TileGrid
import com.konolin.idontknow.addons.leavinghome.ui.drawing.HouseFront
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.addons.leavinghome.ui.roomName
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

/** Where a check leads to. */
internal class CheckNavigation(
    val onBack: () -> Unit,
    val onTakeToday: () -> Unit,
    /** The check of another list, which hasn't ended. */
    val onOtherCheck: (listId: Uuid) -> Unit,
    /** The check is finished. */
    val onLeft: () -> Unit,
)

/** A drawing is as wide as it was drawn. */
private val DrawingWidth = 390.dp

@Composable
internal fun CheckScreen(
    id: Uuid,
    navigation: CheckNavigation,
    viewModel: CheckViewModel = koinViewModel { parametersOf(id) },
    leaveViewModel: LeaveViewModel = koinViewModel { parametersOf(id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val leave by leaveViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state is CheckUiState.Gone) {
        if (state is CheckUiState.Gone) navigation.onBack()
    }
    LaunchedEffect(leave.hasLeft) {
        if (leave.hasLeft) navigation.onLeft()
    }
    val current = state as? CheckUiState.Loaded
    // While the check is being finished the screen keeps what it showed: the finished check is gone from it.
    val kept = remember(leave.isLeaving) { current }
    val loaded = if (leave.isLeaving) kept else current
    val snackbar = remember { SnackbarHostState() }
    SaveFailures(snackbar, loaded?.saveFailed == true, viewModel::errorShown)
    SaveFailures(snackbar, leave.failed, leaveViewModel::errorShown)
    val left = loaded?.let { leftText(it.board) }
    Scaffold(
        topBar = {
            val title =
                loaded?.let { listName(it.list.name, it.list.starter) } ?: stringResource(Res.string.leaving_name)
            AddonTopBar(title, navigation.onBack, subtitle = left)
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(top = padding.calculateTopPadding()).fillMaxSize()) {
            if (state is CheckUiState.Failed) {
                Text(stringResource(Res.string.leaving_load_failed), Modifier.padding(MaterialTheme.spacing.screen))
            }
            if (loaded != null) {
                // A drawing keeps its width and stands in the middle on a wide screen.
                HouseFront(
                    loaded.board.litWindows,
                    left,
                    Modifier.align(Alignment.CenterHorizontally).widthIn(max = DrawingWidth).fillMaxWidth(),
                )
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Things(loaded, viewModel, navigation.onTakeToday)
                }
                val somethingLeft = loaded.board.left > 0
                KeyBar(
                    dockText(loaded.board),
                    isEnabled = loaded.board.total > 0,
                    returns = leave.keyReturns,
                    onLeave = { leaveViewModel.leave(somethingLeft) },
                )
            }
        }
    }
    if (loaded != null) {
        CheckWindows(loaded, viewModel)
        LeaveWindows(loaded, leave, leaveViewModel, navigation)
    }
}

/** Says that something wasn't stored (AC-109). */
@Composable
private fun SaveFailures(
    snackbar: SnackbarHostState,
    failed: Boolean,
    onShown: () -> Unit,
) {
    LaunchedEffect(failed) {
        if (!failed) return@LaunchedEffect
        snackbar.showSnackbar(getString(Res.string.leaving_save_failed))
        onShown()
    }
}

/** The questions before leaving, and before a second check. */
@Composable
private fun LeaveWindows(
    state: CheckUiState.Loaded,
    leave: LeaveState,
    events: LeaveEvents,
    navigation: CheckNavigation,
) {
    if (leave.isAsking) LeaveDialog(state.board.unchecked, events::stay, events::leaveAnyway)
    leave.other?.let { other ->
        OtherCheckDialog(
            otherName = listName(other.name, other.starter),
            name = listName(state.list.name, state.list.starter),
            onContinue = { navigation.onOtherCheck(other.id) },
            onStart = { events.closeOther(other.id) },
            onDismiss = navigation.onBack,
        )
    }
}

/** The sheet of a thing and the dialog for its note, which lie over the check. */
@Composable
private fun CheckWindows(
    state: CheckUiState.Loaded,
    events: CheckEvents,
) {
    state.sheet?.takeIf { state.noteOf == null }?.let { thing ->
        val close = { events.openSheet(null) }
        CheckSheet(
            thing,
            SheetActions(
                onClose = close,
                onNote = { events.editNote(thing.item.id) },
                onSkip = { isSkipped ->
                    events.setSkipped(thing.item.id, isSkipped)
                    if (isSkipped) close()
                },
                onToggle = {
                    events.toggle(thing)
                    close()
                },
            ),
        )
    }
    state.noteOf?.let { thing ->
        NoteDialog(
            thing.note,
            state.noteFailed,
            onSave = { events.saveNote(thing.item.id, it) },
            onCancel = { events.editNote(null) },
        )
    }
}

/** Whether someone stays home, the things to check room by room, and the things to take. */
@Composable
private fun Things(
    state: CheckUiState.Loaded,
    events: CheckEvents,
    onTakeToday: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier =
            Modifier
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.medium),
    ) {
        val hidden = state.board.hidden
        SwitchRow(
            stringResource(Res.string.leaving_stay),
            if (state.stayHome) {
                pluralStringResource(Res.plurals.leaving_stay_on, hidden, hidden)
            } else {
                stringResource(Res.string.leaving_stay_off)
            },
            state.stayHome,
            onChange = events::setStayHome,
        )
        Rooms(state, events)
        Takes(state.board.takes, events::toggle, onTakeToday)
    }
}

/** The things to check in walking order, with a heading wherever the room changes (AC-37). */
@Composable
private fun Rooms(
    state: CheckUiState.Loaded,
    events: CheckEvents,
) {
    val checks = state.board.checks
    val rooms = checks.map { roomName(it.item) }
    // Things without a room only need saying so where others have one.
    val hasRooms = rooms.any { it != null }
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        checks.forEachIndexed { index, thing ->
            key(thing.item.id) {
                val room = rooms[index]
                val changes = if (index == 0) hasRooms else room != rooms[index - 1]
                if (changes) RoomHeading(room ?: stringResource(Res.string.leaving_room_none))
                CheckRow(
                    thing,
                    state.timeZoneId,
                    onToggle = { events.toggle(thing) },
                    onMore = { events.openSheet(thing.item.id) },
                )
            }
        }
    }
}

@Composable
private fun RoomHeading(text: String) {
    Text(
        text,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.tiny).semantics { heading() },
    )
}

@Composable
private fun Takes(
    takes: List<Checked>,
    onToggle: (Checked) -> Unit,
    onTakeToday: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacing.tiny)) {
            Text(
                stringResource(Res.string.leaving_take),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            if (takes.isNotEmpty()) {
                Text(
                    stringResource(Res.string.leaving_take_count, takes.count { it.isTicked }, takes.size),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        TileGrid(
            takes,
            MaterialTheme.spacing.small,
            last = { modifier ->
                AddTile(
                    stringResource(Res.string.leaving_take_today),
                    98.dp,
                    onTakeToday,
                    modifier,
                    label = stringResource(Res.string.leaving_take_today_add),
                )
            },
        ) { thing, modifier -> TakeTile(thing, { onToggle(thing) }, modifier) }
    }
}
