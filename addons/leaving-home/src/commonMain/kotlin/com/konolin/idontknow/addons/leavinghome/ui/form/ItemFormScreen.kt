package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_yours
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_edit_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_new_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_full
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete_text
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.ui.DiscardDialog
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

@Composable
internal fun ItemFormScreen(
    listId: Uuid,
    target: FormTarget,
    onClose: () -> Unit,
    viewModel: ItemFormViewModel = koinViewModel { parametersOf(listId, target) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val editing = state as? ItemFormUiState.Editing
    val changed = editing != null && viewModel.isChanged(editing)
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    // While it is being stored there is nothing left to discard: the form closes by itself.
    val back = {
        when {
            editing?.isStoring == true -> Unit
            changed -> askDiscard = true
            else -> onClose()
        }
    }

    // Stored, or nothing left to edit: the form closes by itself, once.
    val close by rememberUpdatedState(onClose)
    val done = state == ItemFormUiState.Done
    LaunchedEffect(done) { if (done) close() }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = changed || editing?.isStoring == true,
        onBackCompleted = back,
    )
    ItemFormContent(target, state, viewModel, back)
    if (askDiscard) {
        DiscardDialog(
            onDiscard = {
                askDiscard = false
                onClose()
            },
            onKeep = { askDiscard = false },
        )
    }
}

@Composable
private fun ItemFormContent(
    target: FormTarget,
    state: ItemFormUiState,
    viewModel: ItemFormViewModel,
    onBack: () -> Unit,
) {
    val editing = state as? ItemFormUiState.Editing
    val snackbar = remember { SnackbarHostState() }
    FormErrors(editing, snackbar, viewModel::errorShown)
    Scaffold(
        topBar = { FormBar(target, editing, onBack) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (editing != null) {
                AppButton(
                    stringResource(Res.string.leaving_item_save),
                    viewModel::save,
                    Modifier
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                        ).fillMaxWidth()
                        .padding(MaterialTheme.spacing.screen),
                    enabled = viewModel.canSave(editing),
                )
            }
        },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.tiny),
        ) {
            if (state == ItemFormUiState.Failed) Text(stringResource(Res.string.leaving_load_failed))
            if (editing != null) FormFields(editing, viewModel)
        }
    }
}

@Composable
private fun FormFields(
    editing: ItemFormUiState.Editing,
    viewModel: ItemFormViewModel,
) {
    NameAndPicture(editing.choices, viewModel.name)
    PicturePicker(editing.isTake, editing.choices.picture, editing.choices.temperature) {
        viewModel.choose(editing.choices.copy(picture = it))
    }
    if (!editing.isTake) {
        KindPicker(editing.choices.kind, viewModel::chooseKind)
        StatePicker(editing.choices, viewModel)
        CheckSettings(editing.choices, editing.typedRooms, viewModel::choose)
    }
    if (editing.ownId != null) DeleteOwn(viewModel.openedName, viewModel::deleteOwn)
}

@Composable
private fun FormBar(
    target: FormTarget,
    editing: ItemFormUiState.Editing?,
    onBack: () -> Unit,
) {
    val isNew = target is FormTarget.New
    val title = if (isNew) Res.string.leaving_item_new else Res.string.leaving_item_edit
    val subtitle =
        editing?.let {
            val list = it.list?.let { list -> listName(list.name, list.starter) }
            when {
                isNew -> {
                    stringResource(Res.string.leaving_item_new_sub, list.orEmpty())
                }

                else -> {
                    stringResource(
                        Res.string.leaving_item_edit_sub,
                        list ?: stringResource(Res.string.leaving_group_yours),
                    )
                }
            }
        }
    AddonTopBar(stringResource(title), onBack, subtitle = subtitle)
}

@Composable
private fun DeleteOwn(
    name: String,
    onDelete: () -> Unit,
) {
    var isAsking by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { isAsking = true }) {
        Text(stringResource(Res.string.leaving_own_delete), color = MaterialTheme.colorScheme.error)
    }
    if (isAsking) {
        AlertDialog(
            onDismissRequest = { isAsking = false },
            title = { Text(stringResource(Res.string.leaving_own_delete_title, name)) },
            text = { Text(stringResource(Res.string.leaving_own_delete_text)) },
            confirmButton = {
                TextButton(onClick = {
                    isAsking = false
                    onDelete()
                }) {
                    Text(stringResource(Res.string.leaving_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { isAsking = false }) { Text(stringResource(Res.string.leaving_cancel)) }
            },
        )
    }
}

@Composable
private fun FormErrors(
    editing: ItemFormUiState.Editing?,
    snackbar: SnackbarHostState,
    onShown: () -> Unit,
) {
    val error = editing?.error
    val deleteFailed = editing?.deleteFailed == true
    LaunchedEffect(error, deleteFailed) {
        val text =
            when {
                deleteFailed -> Res.string.leaving_delete_failed
                error == LeavingHomeError.ListFull -> Res.string.leaving_list_full
                error != null -> Res.string.leaving_save_failed
                else -> return@LaunchedEffect
            }
        snackbar.showSnackbar(getString(text))
        onShown()
    }
}
