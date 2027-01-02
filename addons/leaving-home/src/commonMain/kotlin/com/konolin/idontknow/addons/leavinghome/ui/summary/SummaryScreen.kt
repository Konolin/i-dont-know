// Sizes are those of the mockup (docs/design/hall/screens/summary.html).
package com.konolin.idontknow.addons.leavinghome.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_check_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_check_delete_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_light_out
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_new_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.resources.ic_back
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid
import com.konolin.idontknow.core.ui.resources.Res as CoreRes

/** Above this size of text the two buttons stand under each other. */
private const val LARGE_TEXT = 1.3f

/** Below this height, as on a phone held sideways, the whole screen scrolls. */
private val LowScreen = 480.dp

/** The card and the buttons are as wide as drawn, also on a wide screen. */
private val ContentWidth = 390.dp

/** What the user left with, in front of the hall until they are done with it (AC-60, AC-61). */
@Composable
internal fun SummaryScreen(
    checkId: Uuid,
    onBack: () -> Unit,
    onNewCheck: (listId: Uuid) -> Unit,
    /** Whether the user picked it from the earlier checks: it can be deleted, and is not put away (AC-66). */
    isEarlier: Boolean = false,
    viewModel: SummaryViewModel = koinViewModel(key = checkId.toString()) { parametersOf(checkId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.resumed()
        onPauseOrDispose {}
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state == SummaryUiState.Deleting,
        onBackCompleted = {},
    )
    val loaded = state as? SummaryUiState.Loaded
    val snackbar = remember { SnackbarHostState() }
    val failure =
        when {
            loaded?.saveFailed == true -> Res.string.leaving_save_failed
            loaded?.deleteFailed == true -> Res.string.leaving_delete_failed
            else -> null
        }
    LaunchedEffect(failure) {
        if (failure == null) return@LaunchedEffect
        snackbar.showSnackbar(getString(failure))
        viewModel.errorShown()
    }
    LaunchedEffect(state == SummaryUiState.Deleted) {
        if (state == SummaryUiState.Deleted) onBack()
    }
    if (loaded?.isAsking == true) {
        DeleteCheckDialog(onDelete = viewModel::delete, onCancel = { viewModel.ask(false) })
    }
    SummaryContent(
        state,
        snackbar,
        SummaryActions(
            onBack = onBack,
            onNewCheck = { listId ->
                viewModel.putAway()
                onNewCheck(listId)
            },
            onHome = viewModel::putAway,
            onDelete = { viewModel.ask(true) },
        ),
        isEarlier = isEarlier,
    )
}

internal class SummaryActions(
    val onBack: () -> Unit,
    val onNewCheck: (listId: Uuid) -> Unit,
    val onHome: () -> Unit,
    val onDelete: () -> Unit = {},
)

@Composable
internal fun SummaryContent(
    state: SummaryUiState,
    snackbar: SnackbarHostState,
    actions: SummaryActions,
    isEarlier: Boolean = false,
) {
    val colors = hallColors
    val isLargeText = LocalDensity.current.fontScale > LARGE_TEXT
    Surface(color = colors.backdrop, contentColor = colors.white, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            // With large text or little height the card can't have a place of its own, so everything scrolls.
            val scrollsAsOne = isLargeText || maxHeight < LowScreen
            val whole =
                if (scrollsAsOne) {
                    Modifier.verticalScroll(rememberScrollState())
                } else {
                    Modifier
                }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = whole.fillMaxWidth()) {
                // While the check is deleted the screen closes itself: a back would close a second one.
                Header(onBack = { if (state != SummaryUiState.Deleting) actions.onBack() })
                val width = Modifier.widthIn(max = ContentWidth).fillMaxWidth()
                val middle = if (scrollsAsOne) width else width.weight(1f)
                Column(middle.padding(horizontal = MaterialTheme.spacing.screen)) {
                    when (state) {
                        SummaryUiState.Loading, SummaryUiState.Deleting, SummaryUiState.Deleted -> {}

                        SummaryUiState.Failed -> {
                            Text(stringResource(Res.string.leaving_load_failed))
                        }

                        is SummaryUiState.Loaded -> {
                            val card = if (scrollsAsOne) Modifier else Modifier.weight(1f, fill = false)
                            SummaryCard(state.check, state.now, card, scrolls = !scrollsAsOne)
                        }
                    }
                }
                SnackbarHost(snackbar)
                val list = (state as? SummaryUiState.Loaded)?.newCheckList
                if (isEarlier) {
                    // Only a check that could be read can be deleted.
                    if (state is SummaryUiState.Loaded) {
                        DeleteButton(width.padding(MaterialTheme.spacing.screen), actions.onDelete)
                    }
                } else {
                    Buttons(width.padding(MaterialTheme.spacing.screen), list, actions)
                }
            }
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = MaterialTheme.spacing.small),
    ) {
        BarButton(CoreRes.drawable.ic_back, label = stringResource(CoreRes.string.nav_back), onClick = onBack)
        Column(Modifier.weight(1f).padding(start = MaterialTheme.spacing.small)) {
            Text(
                stringResource(Res.string.leaving_name),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(Res.string.leaving_light_out), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Buttons(
    modifier: Modifier,
    list: Uuid?,
    actions: SummaryActions,
) {
    val newCheck = @Composable { place: Modifier ->
        if (list != null) {
            AppButton(stringResource(Res.string.leaving_new_check), { actions.onNewCheck(list) }, place)
        }
    }
    val home = @Composable { place: Modifier ->
        Button(
            actions.onHome,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            shape = MaterialTheme.shapes.large,
            modifier = place.heightIn(min = 56.dp),
        ) {
            Text(
                stringResource(Res.string.leaving_back_home),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
    if (LocalDensity.current.fontScale > LARGE_TEXT) {
        Column(modifier, Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            newCheck(Modifier.fillMaxWidth().heightIn(min = 56.dp))
            home(Modifier.fillMaxWidth())
        }
    } else {
        Row(modifier, Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
            newCheck(Modifier.weight(1f).heightIn(min = 56.dp))
            home(Modifier.weight(1f))
        }
    }
}

@Composable
private fun DeleteButton(
    modifier: Modifier,
    onDelete: () -> Unit,
) {
    Button(
        onDelete,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.error,
            ),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.heightIn(min = 56.dp),
    ) {
        Text(stringResource(Res.string.leaving_check_delete), textAlign = TextAlign.Center)
    }
}

/** Asks before a check is deleted (AC-67). */
@Composable
private fun DeleteCheckDialog(
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        text = { Text(stringResource(Res.string.leaving_check_delete_title)) },
        confirmButton = { TextButton(onDelete) { Text(stringResource(Res.string.leaving_delete)) } },
        dismissButton = { TextButton(onCancel) { Text(stringResource(Res.string.leaving_cancel)) } },
    )
}
