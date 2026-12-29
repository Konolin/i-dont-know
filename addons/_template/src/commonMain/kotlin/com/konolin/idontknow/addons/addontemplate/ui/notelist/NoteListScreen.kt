package com.konolin.idontknow.addons.addontemplate.ui.notelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.konolin.idontknow.addons.addontemplate.domain.Note
import com.konolin.idontknow.addons.addontemplate.domain.NoteText
import com.konolin.idontknow.addons.addontemplate.resources.Res
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_delete_body
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_delete_cancel
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_delete_confirm
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_delete_title
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_delete
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_delete_failed
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_empty
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_load_failed
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_retry
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_save
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_save_failed
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_text
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_text_too_long
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_name
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoteListScreen(
    onBack: () -> Unit,
    viewModel: NoteListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val failure = (state as? NoteListUiState.Loaded)?.change?.failure
    LaunchedEffect(failure) {
        if (failure == null) return@LaunchedEffect
        snackbar.showSnackbar(getString(failure))
        viewModel.failureShown()
    }
    Scaffold(
        topBar = { AddonTopBar(stringResource(Res.string.addon_template_name), onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        NoteListContent(
            state = state,
            draft = viewModel.draft,
            onSave = viewModel::save,
            onDelete = viewModel::delete,
            onRetry = viewModel::loadAgain,
            modifier = Modifier.padding(padding),
        )
    }
}

private val NoteChange.failure
    get() =
        when (this) {
            NoteChange.SAVE_FAILED -> Res.string.addon_template_list_save_failed
            NoteChange.DELETE_FAILED -> Res.string.addon_template_list_delete_failed
            NoteChange.NONE, NoteChange.RUNNING -> null
        }

@Composable
fun NoteListContent(
    state: NoteListUiState,
    draft: TextFieldState,
    onSave: (NoteText) -> Unit,
    onDelete: (Note) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        NoteListUiState.Loading -> {}

        NoteListUiState.Failed -> {
            LoadFailed(onRetry, modifier)
        }

        is NoteListUiState.Loaded -> {
            LoadedNotes(state, draft, onSave, onDelete, modifier)
        }
    }
}

@Composable
private fun LoadedNotes(
    state: NoteListUiState.Loaded,
    draft: TextFieldState,
    onSave: (NoteText) -> Unit,
    onDelete: (Note) -> Unit,
    modifier: Modifier = Modifier,
) {
    var deleting by remember { mutableStateOf<Note?>(null) }
    LazyColumn(
        contentPadding = PaddingValues(MaterialTheme.spacing.screen),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = modifier.fillMaxSize(),
    ) {
        item { NewNote(draft, isEnabled = state.change != NoteChange.RUNNING, onSave = onSave) }
        if (state.notes.isEmpty()) {
            item { Text(stringResource(Res.string.addon_template_list_empty)) }
        }
        items(state.notes, key = { it.id.toString() }) { note ->
            NoteRow(note, isEnabled = state.change != NoteChange.RUNNING, onDelete = { deleting = note })
        }
    }
    deleting?.let { note ->
        DeleteNoteDialog(
            onDelete = {
                deleting = null
                onDelete(note)
            },
            onCancel = { deleting = null },
        )
    }
}

@Composable
private fun NewNote(
    draft: TextFieldState,
    isEnabled: Boolean,
    onSave: (NoteText) -> Unit,
) {
    val text = NoteText.of(draft.text.toString())
    val isTooLong = text == null && draft.text.isNotBlank()
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        OutlinedTextField(
            state = draft,
            label = { Text(stringResource(Res.string.addon_template_list_text)) },
            isError = isTooLong,
            supportingText = {
                if (isTooLong) {
                    Text(stringResource(Res.string.addon_template_list_text_too_long, NoteText.MAX_LENGTH))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton(
            stringResource(Res.string.addon_template_list_save),
            onClick = { text?.let(onSave) },
            enabled = isEnabled && text != null,
        )
    }
}

@Composable
private fun NoteRow(
    note: Note,
    isEnabled: Boolean,
    onDelete: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier.padding(
                    start = MaterialTheme.spacing.large,
                    top = MaterialTheme.spacing.small,
                    bottom = MaterialTheme.spacing.small,
                    end = MaterialTheme.spacing.small,
                ),
        ) {
            Text(note.text, Modifier.weight(1f))
            TextButton(onDelete, enabled = isEnabled) { Text(stringResource(Res.string.addon_template_list_delete)) }
        }
    }
}

@Composable
private fun DeleteNoteDialog(
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.addon_template_delete_title)) },
        text = { Text(stringResource(Res.string.addon_template_delete_body)) },
        confirmButton = {
            TextButton(onDelete) {
                Text(
                    stringResource(Res.string.addon_template_delete_confirm),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onCancel) { Text(stringResource(Res.string.addon_template_delete_cancel)) }
        },
    )
}

@Composable
private fun LoadFailed(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        modifier = modifier.padding(MaterialTheme.spacing.screen),
    ) {
        Text(stringResource(Res.string.addon_template_list_load_failed))
        AppButton(stringResource(Res.string.addon_template_list_retry), onRetry)
    }
}
