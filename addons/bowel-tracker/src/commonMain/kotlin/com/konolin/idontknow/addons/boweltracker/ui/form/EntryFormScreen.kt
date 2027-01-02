package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_keep_editing
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save_failed
import com.konolin.idontknow.addons.boweltracker.ui.found.FoundScreen
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

/** The room that the fields between the drawing and the button need, or the whole form scrolls (AC-91). */
private val LeastForTheFields = 200.dp
private val SaveButtonRoom = 90.dp

@Composable
internal fun EntryFormScreen(
    id: Uuid?,
    onClose: () -> Unit,
    viewModel: EntryFormViewModel = koinViewModel { parametersOf(id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val editing = state as? EntryFormUiState.Editing
    val changed =
        editing != null && (editing.changed || viewModel.description.text.toString() != editing.openedDescription)
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    // While something is being stored there is nothing left to discard, and the screen closes by itself once it is
    // stored. Left before that, it would close twice and take the screen below with it.
    val storing = editing?.storing == true
    val back = {
        when {
            storing -> {}

            changed -> {
                askDiscard = true
            }

            else -> {
                onClose()
            }
        }
    }

    // Stored, or nothing left to edit: the form closes by itself, once.
    val close by rememberUpdatedState(onClose)
    val saved = editing?.saved == true
    val brought = editing?.brought
    val done = state.closesForm
    LaunchedEffect(done) { if (done) close() }

    // Nothing is looked for while the app is in the background (AC-36).
    LifecycleStartEffect(viewModel) {
        viewModel.location.show()
        onStopOrDispose { viewModel.location.hide() }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = storing || (changed && !saved && !done),
        onBackCompleted = back,
    )
    val actions = rememberActions(viewModel)
    if (brought != null) {
        FoundScreen(brought, editing.duckFailed, onUseDuck = viewModel::useDuck, onDone = onClose)
    } else {
        EntryFormContent(isNew = id == null, state, viewModel.description, actions, onBack = back)
    }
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
private fun rememberActions(viewModel: EntryFormViewModel): FormActions =
    remember(viewModel) {
        FormActions(
            rate = viewModel::rate,
            toggleKind = viewModel::toggle,
            pickType = viewModel::pickType,
            changeMinutes = viewModel::changeMinutes,
            togglePlace = viewModel::toggle,
            pickDate = viewModel::pickDate,
            pickTime = viewModel::pickTime,
            save = viewModel::save,
            location =
                LocationActions(
                    ask = viewModel.location::ask,
                    answered = viewModel.location::answered,
                    remove = viewModel.location::remove,
                    openSettings = viewModel.location::openSettings,
                ),
        )
    }

private val EntryFormUiState.Editing.storing: Boolean get() = saving || choosingDuck

/** Stored with nothing to show, or nothing left to edit. What a new entry brought is shown first (AC-74). */
private val EntryFormUiState.closesForm: Boolean
    get() =
        when (this) {
            is EntryFormUiState.Editing -> (saved && brought == null) || duckChosen
            EntryFormUiState.Gone -> true
            else -> false
        }

@Composable
internal fun EntryFormContent(
    isNew: Boolean,
    state: EntryFormUiState,
    description: TextFieldState,
    actions: FormActions,
    onBack: () -> Unit,
) {
    val title = if (isNew) Res.string.bowel_form_add_title else Res.string.bowel_form_edit_title
    Scaffold(topBar = { AddonTopBar(stringResource(title), onBack) }) { padding ->
        Column(Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize()) {
            when (state) {
                EntryFormUiState.Failed -> {
                    Text(
                        stringResource(Res.string.bowel_load_failed),
                        Modifier.padding(MaterialTheme.spacing.screen),
                    )
                }

                is EntryFormUiState.Editing -> {
                    FormLayout(state, description, actions, isNew)
                }

                EntryFormUiState.Loading, EntryFormUiState.Gone -> {}
            }
        }
    }
}

/**
 * The drawing and the save button stay where they are and the fields scroll between them, unless that leaves too little
 * room for the fields: then everything scrolls (AC-91).
 */
@Composable
private fun FormLayout(
    state: EntryFormUiState.Editing,
    description: TextFieldState,
    actions: FormActions,
    isNew: Boolean,
) {
    // Measured above the keyboard, which leaves less room like a low screen does.
    BoxWithConstraints(Modifier.imePadding()) {
        val fixed = !hasLargeText() && maxHeight >= headerHeight(maxWidth) + SaveButtonRoom + LeastForTheFields
        val header: @Composable () -> Unit = {
            FormHeader(state.values.rating, state.duck, state.line, onRate = actions.rate)
        }
        // The fields keep their place in the tree either way, so the notes keep the keyboard when the room changes.
        Column(Modifier.fillMaxSize()) {
            if (fixed) header()
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                if (!fixed) header()
                FormFields(state, description, actions, isNew)
                if (!fixed) SaveButton(state, onSave = actions.save)
            }
            if (fixed) SaveButton(state, onSave = actions.save)
        }
    }
}

@Composable
private fun SaveButton(
    state: EntryFormUiState.Editing,
    onSave: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier.padding(MaterialTheme.spacing.screen),
    ) {
        if (state.saveFailed) {
            Text(stringResource(Res.string.bowel_save_failed), color = MaterialTheme.colorScheme.error)
        }
        AppButton(
            stringResource(Res.string.bowel_save),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canSave,
        )
    }
}

@Composable
private fun DiscardDialog(
    onDiscard: () -> Unit,
    onKeep: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(Res.string.bowel_discard_title)) },
        confirmButton = { TextButton(onDiscard) { Text(stringResource(Res.string.bowel_discard)) } },
        dismissButton = { TextButton(onKeep) { Text(stringResource(Res.string.bowel_keep_editing)) } },
    )
}
