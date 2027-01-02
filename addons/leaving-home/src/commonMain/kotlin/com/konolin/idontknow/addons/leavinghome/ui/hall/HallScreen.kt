package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.StarterNames
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_gear
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_next_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_settings
import com.konolin.idontknow.addons.leavinghome.ui.NameDialog
import com.konolin.idontknow.addons.leavinghome.ui.starterNames
import com.konolin.idontknow.addons.leavinghome.ui.summary.SummaryScreen
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.spacing
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Above this size of text, or below this width, the hall isn't drawn: its things stand under each other. */
internal const val LARGE_TEXT = 1.3f
private val NarrowHall = 320.dp

@Composable
internal fun HallScreen(
    navigation: HallNavigation,
    viewModel: HallViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.resumed()
        onPauseOrDispose {}
    }
    val opening = (state as? HallUiState.Loaded)?.opening
    LaunchedEffect(opening) {
        if (opening != null) {
            viewModel.opened()
            navigation.onOpenList(opening)
        }
    }
    val summary = (state as? HallUiState.Summary)?.checkId
    if (summary != null) {
        SummaryScreen(summary, navigation.onBack, navigation.onCheck)
    } else {
        LaunchedEffect(viewModel) {
            while (true) {
                delay(viewModel.millisToNextMinute())
                viewModel.tick()
            }
        }
        val snackbar = remember { SnackbarHostState() }
        DeleteFailure(state, snackbar, viewModel::deleteFailureShown)
        HallContent(state, snackbar, navigation, viewModel::startNaming)
        NewListDialog(state, viewModel::stopNaming, viewModel::add)
    }
}

/** Says that old checks couldn't be deleted (AC-110). */
@Composable
private fun DeleteFailure(
    state: HallUiState,
    snackbar: SnackbarHostState,
    onShown: () -> Unit,
) {
    val hasFailed = (state as? HallUiState.Loaded)?.deleteFailed == true
    LaunchedEffect(hasFailed) {
        if (hasFailed) {
            snackbar.showSnackbar(getString(Res.string.leaving_delete_failed))
            onShown()
        }
    }
}

@Composable
internal fun HallContent(
    state: HallUiState,
    snackbar: SnackbarHostState,
    navigation: HallNavigation,
    onNew: () -> Unit,
) {
    Scaffold(
        topBar = {
            AddonTopBar(
                stringResource(Res.string.leaving_name),
                navigation.onBack,
                // Until there are reminders, there is none to name.
                subtitle = stringResource(Res.string.leaving_next_none).takeIf { state is HallUiState.Loaded },
                trailing = {
                    BarButton(
                        Res.drawable.leaving_gear,
                        stringResource(Res.string.leaving_settings),
                        navigation.onSettings,
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { padding ->
        when (state) {
            // The summary is drawn in the hall's place.
            HallUiState.Loading, is HallUiState.Summary -> {}

            HallUiState.Failed -> {
                Text(
                    stringResource(Res.string.leaving_load_failed),
                    Modifier.padding(padding).padding(MaterialTheme.spacing.screen),
                )
            }

            is HallUiState.Loaded -> {
                BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
                    if (LocalDensity.current.fontScale > LARGE_TEXT || maxWidth < NarrowHall) {
                        HallColumn(state, navigation, onNew)
                    } else {
                        HallRoom(state, navigation, onNew, maxWidth, maxHeight)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewListDialog(
    state: HallUiState,
    onCancel: () -> Unit,
    onSave: (ListName, StarterNames) -> Unit,
) {
    val naming = (state as? HallUiState.Loaded)?.naming ?: return
    val names = starterNames()
    NameDialog(
        title = stringResource(Res.string.leaving_list_new),
        initial = "",
        error = naming.error,
        onSave = { onSave(it, names) },
        onCancel = onCancel,
    )
}
