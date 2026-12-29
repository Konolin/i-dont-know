package com.konolin.idontknow.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.domain.HouseChange
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.addons_change_failed
import com.konolin.idontknow.resources.addons_no_permissions
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.remove_cancel
import com.konolin.idontknow.resources.remove_delete
import com.konolin.idontknow.resources.remove_delete_failed
import com.konolin.idontknow.resources.remove_dialog_body
import com.konolin.idontknow.resources.remove_dialog_title
import com.konolin.idontknow.resources.remove_keep
import com.konolin.idontknow.shell.BarActions
import com.konolin.idontknow.shell.LoadFailed
import com.konolin.idontknow.shell.Tab
import com.konolin.idontknow.shell.TabScaffold
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The catalog: every addon the app has, to add or remove. */
@Composable
fun AddonsScreen(
    bars: BarActions,
    viewModel: AddonsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val loaded = state as? AddonsUiState.Loaded
    LaunchedEffect(loaded?.failure) {
        val failure = loaded?.failure ?: return@LaunchedEffect
        snackbar.showSnackbar(getString(failure.message))
        viewModel.failureShown()
    }
    TabScaffold(Tab.ADDONS, bars, snackbar = snackbar) { padding ->
        AddonsContent(
            state = state,
            onAdd = viewModel::add,
            onRemove = viewModel::askToRemove,
            onRetry = viewModel::loadAgain,
            padding = padding,
        )
    }
    loaded?.removing?.let { addon ->
        RemoveAddonDialog(
            addon = addon,
            onKeepData = viewModel::removeAndKeepData,
            onDeleteData = viewModel::removeAndDeleteData,
            onCancel = viewModel::cancelRemoving,
        )
    }
}

private val HouseChange.Failure.message
    get() =
        when (this) {
            HouseChange.NotSaved -> Res.string.addons_change_failed
            HouseChange.DataNotDeleted -> Res.string.remove_delete_failed
        }

@Composable
fun AddonsContent(
    state: AddonsUiState,
    onAdd: (Addon) -> Unit,
    onRemove: (Addon) -> Unit,
    onRetry: () -> Unit,
    padding: PaddingValues = PaddingValues(),
) {
    when (state) {
        AddonsUiState.Loading -> {}

        AddonsUiState.Failed -> {
            LoadFailed(onRetry, Modifier.padding(padding))
        }

        is AddonsUiState.Loaded -> {
            LazyColumn(
                contentPadding = PaddingValues(MaterialTheme.spacing.screen),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier = Modifier.padding(padding).fillMaxSize(),
            ) {
                items(state.addons, key = { it.addon.id.value }) { entry ->
                    AddonCard(
                        entry = entry,
                        isEnabled = !state.isChanging,
                        onAdd = { onAdd(entry.addon) },
                        onRemove = { onRemove(entry.addon) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AddonCard(
    entry: CatalogAddon,
    isEnabled: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
) {
    val addon = entry.addon
    // The colour its room has, or would have.
    AppTheme(addon.roomColor) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier = Modifier.padding(MaterialTheme.spacing.large),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                ) {
                    Icon(
                        painterResource(addon.icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(stringResource(addon.displayName), style = MaterialTheme.typography.titleLarge)
                }
                Text(stringResource(addon.description), style = MaterialTheme.typography.bodyLarge)
                addon.capabilities.map { it.label }.ifEmpty { listOf(Res.string.addons_no_permissions) }.forEach {
                    Text(
                        stringResource(it),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (entry.isAdded) {
                    FlowRow(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        itemVerticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(Res.string.addons_added),
                            // Quiet, so it doesn't look like a second button.
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        TextButton(onClick = onRemove, enabled = isEnabled) {
                            Text(stringResource(Res.string.addons_remove))
                        }
                    }
                } else {
                    AppButton(stringResource(Res.string.addons_add), onAdd, enabled = isEnabled)
                }
            }
        }
    }
}

@Composable
fun RemoveAddonDialog(
    addon: Addon,
    onKeepData: () -> Unit,
    onDeleteData: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(Res.string.remove_dialog_title, stringResource(addon.displayName))) },
        text = {
            Text(stringResource(Res.string.remove_dialog_body), style = MaterialTheme.typography.bodyLarge)
        },
        // One under the other: three buttons beside each other don't fit once the text is larger.
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onKeepData) { Text(stringResource(Res.string.remove_keep)) }
                TextButton(onDeleteData) {
                    Text(stringResource(Res.string.remove_delete), color = MaterialTheme.colorScheme.error)
                }
                TextButton(onCancel) { Text(stringResource(Res.string.remove_cancel)) }
            }
        },
    )
}
