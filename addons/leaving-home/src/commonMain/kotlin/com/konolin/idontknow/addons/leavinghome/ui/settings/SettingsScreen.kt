package com.konolin.idontknow.addons.leavinghome.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.HISTORY_CHOICES
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_days
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_never
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_history_keep
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_history_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_leaving
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_stamp
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_stamp_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_settings
import com.konolin.idontknow.addons.leavinghome.resources.leaving_shorter_checks
import com.konolin.idontknow.addons.leavinghome.resources.leaving_shorter_title
import com.konolin.idontknow.addons.leavinghome.ui.SwitchRow
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Above this size of text the choices stand under each other. */
private const val LARGE_TEXT = 1.3f

/** The cards are as wide as drawn, also on a wide screen. */
private val ContentWidth = 440.dp

@Composable
internal fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loaded = state as? SettingsUiState.Loaded
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(loaded?.failure) {
        val failure = loaded?.failure ?: return@LaunchedEffect
        val text =
            when (failure) {
                SettingsFailure.SAVE -> Res.string.leaving_save_failed
                SettingsFailure.DELETE -> Res.string.leaving_delete_failed
            }
        snackbar.showSnackbar(getString(text))
        viewModel.failureShown()
    }
    if (loaded?.asking != null) {
        ShorterDialog(onDelete = viewModel::confirm, onCancel = viewModel::cancel)
    }
    SettingsContent(state, snackbar, onBack, viewModel::keepFor, viewModel::setStamps)
}

@Composable
internal fun SettingsContent(
    state: SettingsUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onKeepFor: (Int?) -> Unit,
    onStamps: (Boolean) -> Unit,
) {
    Scaffold(
        topBar = {
            AddonTopBar(
                stringResource(Res.string.leaving_settings),
                onBack,
                subtitle = stringResource(Res.string.leaving_name),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier =
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(MaterialTheme.spacing.screen)
                        .widthIn(max = ContentWidth),
            ) {
                when (state) {
                    SettingsUiState.Loading -> {}

                    SettingsUiState.Failed -> {
                        Text(stringResource(Res.string.leaving_load_failed))
                    }

                    is SettingsUiState.Loaded -> {
                        Section(stringResource(Res.string.leaving_history)) {
                            HistoryChoice(state.settings.historyDays, onKeepFor)
                        }
                        Section(stringResource(Res.string.leaving_set_leaving)) {
                            SwitchRow(
                                stringResource(Res.string.leaving_set_stamp),
                                stringResource(Res.string.leaving_set_stamp_sub),
                                state.settings.stamps,
                                onChange = onStamps,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A heading with its card. */
@Composable
private fun Section(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = MaterialTheme.spacing.small).semantics { heading() },
    )
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.padding(MaterialTheme.spacing.large),
            content = content,
        )
    }
}

/** How long earlier checks are kept (AC-103). */
@Composable
private fun HistoryChoice(
    days: Int?,
    onKeepFor: (Int?) -> Unit,
) {
    Column {
        Text(stringResource(Res.string.leaving_set_history_keep), fontWeight = FontWeight.SemiBold)
        Text(
            stringResource(Res.string.leaving_set_history_sub),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    val choices = @Composable { place: Modifier ->
        HISTORY_CHOICES.forEach { choice ->
            val text =
                if (choice == null) {
                    stringResource(Res.string.leaving_never)
                } else {
                    pluralStringResource(Res.plurals.leaving_days, choice, choice)
                }
            Choice(text, isChosen = choice == days, place) { onKeepFor(choice) }
        }
    }
    if (LocalDensity.current.fontScale > LARGE_TEXT) {
        Column(Modifier.selectableGroup(), Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            choices(Modifier.fillMaxWidth())
        }
    } else {
        Row(Modifier.selectableGroup(), Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            choices(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Choice(
    text: String,
    isChosen: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isChosen) colors.primary else colors.primaryContainer.copy(alpha = UNCHOSEN),
        contentColor = if (isChosen) colors.onPrimary else colors.onSurface,
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick),
    ) {
        Box(Modifier.heightIn(min = 48.dp).padding(MaterialTheme.spacing.small), contentAlignment = Alignment.Center) {
            Text(text, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

private const val UNCHOSEN = 0.5f

/** Asks before a shorter time deletes checks at once (AC-106). */
@Composable
private fun ShorterDialog(
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.leaving_shorter_title)) },
        text = { Text(stringResource(Res.string.leaving_shorter_checks)) },
        confirmButton = { TextButton(onDelete) { Text(stringResource(Res.string.leaving_delete)) } },
        dismissButton = { TextButton(onCancel) { Text(stringResource(Res.string.leaving_cancel)) } },
    )
}
