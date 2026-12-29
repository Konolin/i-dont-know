package com.konolin.idontknow.quickadd

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.quick_add_empty
import com.konolin.idontknow.resources.quick_add_title
import com.konolin.idontknow.shell.AddonRow
import com.konolin.idontknow.shell.LoadFailed
import com.konolin.idontknow.shell.MessageWithButton
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The quick actions of the added addons, over the screen the user is on (AC-62). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    onOpen: (QuickAdd) -> Unit,
    onBrowseAddons: () -> Unit,
    onClose: () -> Unit,
    viewModel: QuickAddViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        QuickAddContent(state, onOpen, onBrowseAddons, viewModel::loadAgain)
    }
}

@Composable
fun QuickAddContent(
    state: QuickAddUiState,
    onOpen: (QuickAdd) -> Unit,
    onBrowseAddons: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.screen),
    ) {
        Text(
            stringResource(Res.string.quick_add_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        when (state) {
            QuickAddUiState.Loading -> {}

            QuickAddUiState.Failed -> {
                LoadFailed(onRetry)
            }

            is QuickAddUiState.Loaded -> {
                state.actions.forEach {
                    AddonRow(
                        addon = it.addon,
                        text = stringResource(it.action.label),
                        onClick = { onOpen(it) },
                        detail = stringResource(it.addon.displayName),
                    )
                }
                if (state.actions.isEmpty()) {
                    MessageWithButton(
                        message = stringResource(Res.string.quick_add_empty),
                        button = stringResource(Res.string.home_empty_action),
                        onClick = onBrowseAddons,
                    )
                }
            }
        }
    }
}
