package com.konolin.idontknow.addons.leavinghome.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_delete_text
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_delete_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_menu
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_order
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_rename
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_removed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_undo
import com.konolin.idontknow.addons.leavinghome.ui.NameDialog
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.addons.leavinghome.ui.starterNames
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.TopBar
import com.konolin.idontknow.core.ui.resources.ic_back
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid
import com.konolin.idontknow.core.ui.resources.Res as CoreRes

@Composable
internal fun ListScreen(
    id: Uuid,
    onBack: () -> Unit,
    onAddItems: () -> Unit,
    onOpenItem: (Uuid) -> Unit,
    onStart: () -> Unit,
    onTake: () -> Unit,
    viewModel: ListViewModel = koinViewModel { parametersOf(id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state is ListUiState.Gone) {
        if (state is ListUiState.Gone) onBack()
    }

    // An Undo belongs to what was just done here: it isn't offered again after another screen.
    fun leave(to: () -> Unit) {
        viewModel.messageShown()
        to()
    }
    val navigation =
        ListNavigation(
            onBack = onBack,
            onAddItems = { leave(onAddItems) },
            onOpenItem = { leave { onOpenItem(it) } },
            onStart = { leave(onStart) },
            onTake = { leave(onTake) },
        )
    ListContent(state, viewModel, navigation)
}

/** Where a list leads to. */
private class ListNavigation(
    val onBack: () -> Unit,
    val onAddItems: () -> Unit,
    val onOpenItem: (Uuid) -> Unit,
    val onStart: () -> Unit,
    val onTake: () -> Unit,
)

@Composable
private fun ListContent(
    state: ListUiState,
    events: ListEvents,
    navigation: ListNavigation,
) {
    val snackbar = remember { SnackbarHostState() }
    val loaded = state as? ListUiState.Loaded
    ListMessages(loaded?.message, snackbar, events)
    Scaffold(
        topBar = { ListBar(loaded, navigation, events::open) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (loaded != null) {
                AppButton(
                    stringResource(Res.string.leaving_add_items),
                    navigation.onAddItems,
                    Modifier
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                        ).fillMaxWidth()
                        .padding(MaterialTheme.spacing.screen),
                )
            }
        },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.tiny),
        ) {
            when {
                state is ListUiState.Failed -> {
                    Text(stringResource(Res.string.leaving_load_failed))
                }

                loaded != null -> {
                    if (loaded.list.checks.isEmpty()) Text(stringResource(Res.string.leaving_list_empty))
                    CheckRows(
                        loaded.list.checks,
                        loaded.failures,
                        events::reorder,
                        events::remove,
                        navigation.onOpenItem,
                    )
                    TakeCard(loaded.list.takes, navigation.onTake)
                }
            }
        }
    }
    if (loaded != null) ListDialogs(loaded, events)
}

@Composable
private fun ListBar(
    state: ListUiState.Loaded?,
    navigation: ListNavigation,
    onOpen: (ListDialog) -> Unit,
) {
    if (state == null) {
        AddonTopBar(stringResource(Res.string.leaving_name), navigation.onBack)
        return
    }
    var isMenuOpen by remember { mutableStateOf(false) }

    fun choose(dialog: ListDialog) {
        isMenuOpen = false
        onOpen(dialog)
    }
    Column {
        TopBar(
            title = listName(state.list.name, state.list.starter),
            subtitle = stringResource(Res.string.leaving_list_order),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            trailing = {
                Box {
                    BarButton(
                        Res.drawable.leaving_more,
                        stringResource(Res.string.leaving_list_menu),
                        { isMenuOpen = true },
                    )
                    DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.leaving_list_rename)) },
                            onClick = { choose(ListDialog.Rename()) },
                        )
                        if (state.canDelete) {
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.leaving_list_delete)) },
                                onClick = { choose(ListDialog.ConfirmDelete) },
                            )
                        }
                    }
                }
            },
        ) {
            BarButton(CoreRes.drawable.ic_back, stringResource(CoreRes.string.nav_back), navigation.onBack)
        }
        StartRow(navigation.onStart)
    }
}

/**
 * The bar's second row, under the list's name: beside it, the words of the button would break the name apart on a
 * narrow screen or with large text.
 */
@Composable
private fun StartRow(onStart: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onStart,
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.tiny)
                .wrapContentWidth(Alignment.Start),
        ) {
            Text(stringResource(Res.string.leaving_start))
        }
    }
}

@Composable
private fun ListDialogs(
    state: ListUiState.Loaded,
    events: ListEvents,
) {
    val name = listName(state.list.name, state.list.starter)
    when (val dialog = state.dialog) {
        null -> {}

        is ListDialog.Rename -> {
            val names = starterNames()
            NameDialog(
                title = stringResource(Res.string.leaving_list_rename),
                initial = name,
                error = dialog.error,
                onSave = { events.rename(it, names) },
                onCancel = events::closeDialog,
            )
        }

        ListDialog.ConfirmDelete -> {
            AlertDialog(
                onDismissRequest = events::closeDialog,
                title = { Text(stringResource(Res.string.leaving_list_delete_title, name)) },
                text = { Text(stringResource(Res.string.leaving_list_delete_text)) },
                confirmButton = {
                    TextButton(events::delete) {
                        Text(stringResource(Res.string.leaving_delete), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(events::closeDialog) { Text(stringResource(Res.string.leaving_cancel)) }
                },
            )
        }
    }
}

/** Says at the bottom that a thing was removed, with a way back, or that something wasn't stored. */
@Composable
private fun ListMessages(
    message: ListMessage?,
    snackbar: SnackbarHostState,
    events: ListEvents,
) {
    val removed = (message as? ListMessage.Removed)?.removal?.item
    val removedName = if (removed == null) "" else itemName(removed)
    LaunchedEffect(message) {
        when (message) {
            null -> {
                return@LaunchedEffect
            }

            is ListMessage.Removed -> {
                val result =
                    snackbar.showSnackbar(
                        message = getString(Res.string.leaving_removed, removedName),
                        actionLabel = getString(Res.string.leaving_undo),
                        duration = SnackbarDuration.Long,
                    )
                if (result == SnackbarResult.ActionPerformed) events.putBack(message.removal)
            }

            ListMessage.SaveFailed -> {
                snackbar.showSnackbar(getString(Res.string.leaving_save_failed))
            }

            ListMessage.DeleteFailed -> {
                snackbar.showSnackbar(getString(Res.string.leaving_delete_failed))
            }
        }
        events.messageShown()
    }
}
