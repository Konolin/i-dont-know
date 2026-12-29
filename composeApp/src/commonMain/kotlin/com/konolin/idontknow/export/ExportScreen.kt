package com.konolin.idontknow.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.domain.ExportState
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.export_nothing
import com.konolin.idontknow.resources.export_title
import com.konolin.idontknow.shell.ListRow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The addons whose data can be saved as a file. */
@Composable
fun ExportScreen(
    onBack: () -> Unit,
    viewModel: ExportViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { AddonTopBar(stringResource(Res.string.export_title), onBack) },
    ) { padding ->
        state.addons?.let {
            ExportList(it, isSaving = state.export == ExportState.Saving, viewModel::choose, Modifier.padding(padding))
        }
    }
    state.dialog?.let {
        PassphraseDialog(
            it,
            state.export == ExportState.Preparing,
            onConfirm = viewModel::export,
            onCancel = viewModel::closeDialog,
        )
    }
}

@Composable
private fun ExportList(
    addons: List<Addon>,
    isSaving: Boolean,
    onChoose: (Addon) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(MaterialTheme.spacing.screen),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = modifier.fillMaxSize(),
    ) {
        if (addons.isEmpty()) {
            item { Text(stringResource(Res.string.export_nothing), style = MaterialTheme.typography.bodyLarge) }
        }
        if (isSaving) {
            // The file is written to the place the user picked, which can take a while on a cloud drive.
            item { ExportProgress() }
        }
        items(addons, key = { it.id.value }) { addon ->
            AppTheme(addon.roomColor) {
                ListRow(stringResource(addon.displayName), onClick = { onChoose(addon) }, isEnabled = !isSaving) {
                    Icon(
                        painterResource(addon.icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
    }
}
