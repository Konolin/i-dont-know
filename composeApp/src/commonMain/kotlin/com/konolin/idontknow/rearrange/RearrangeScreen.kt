package com.konolin.idontknow.rearrange

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.storage.MoveDirection
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.core.ui.TopBar
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.ic_down
import com.konolin.idontknow.resources.ic_up
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.resources.rearrange_done
import com.konolin.idontknow.resources.rearrange_earlier
import com.konolin.idontknow.resources.rearrange_later
import com.konolin.idontknow.shell.HouseFailure
import com.konolin.idontknow.shell.LoadFailed
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The rooms as a list, to change their order (AC-59). */
@Composable
fun RearrangeScreen(
    onDone: () -> Unit,
    viewModel: RearrangeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    HouseFailure((state as? RearrangeUiState.Loaded)?.failure, snackbar, onTold = viewModel::failureShown)
    RearrangeContent(state, viewModel::move, viewModel::loadAgain, onDone, snackbar)
}

@Composable
fun RearrangeContent(
    state: RearrangeUiState,
    onMove: (Addon, MoveDirection) -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        topBar = { TopBar(stringResource(Res.string.menu_rearrange)) {} },
        bottomBar = {
            AppButton(
                stringResource(Res.string.rearrange_done),
                onDone,
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                    ).fillMaxWidth()
                    .padding(MaterialTheme.spacing.screen),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when (state) {
            RearrangeUiState.Loading -> {}

            RearrangeUiState.Failed -> {
                LoadFailed(onRetry, Modifier.padding(padding))
            }

            is RearrangeUiState.Loaded -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                    modifier =
                        Modifier
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(MaterialTheme.spacing.screen),
                ) {
                    state.addons.forEachIndexed { place, addon ->
                        // Keeps a screen reader on the room that moved.
                        key(addon.id.value) {
                            RoomRow(
                                addon,
                                isFirst = place == 0,
                                isLast = place == state.addons.lastIndex,
                                onMove = { onMove(addon, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomRow(
    addon: Addon,
    isFirst: Boolean,
    isLast: Boolean,
    onMove: (MoveDirection) -> Unit,
) {
    val name = stringResource(addon.displayName)
    AppTheme(addon.roomColor) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = MaterialTheme.spacing.large, end = MaterialTheme.spacing.small)
                        .padding(vertical = MaterialTheme.spacing.small),
            ) {
                Icon(
                    painterResource(addon.icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(addon.roomName),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row {
                    MoveButton(Res.drawable.ic_up, stringResource(Res.string.rearrange_earlier, name), !isFirst) {
                        onMove(MoveDirection.EARLIER)
                    }
                    MoveButton(Res.drawable.ic_down, stringResource(Res.string.rearrange_later, name), !isLast) {
                        onMove(MoveDirection.LATER)
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveButton(
    icon: DrawableResource,
    label: String,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = isEnabled) {
        Icon(painterResource(icon), contentDescription = label)
    }
}
