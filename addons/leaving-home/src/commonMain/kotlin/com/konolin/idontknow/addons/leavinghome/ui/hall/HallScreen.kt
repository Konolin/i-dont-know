package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.StarterNames
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.ui.NameDialog
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.addons.leavinghome.ui.starterNames
import com.konolin.idontknow.addons.leavinghome.ui.summary.SummaryScreen
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

@Composable
internal fun HallScreen(
    onBack: () -> Unit,
    onOpen: (Uuid) -> Unit,
    onNewCheck: (listId: Uuid) -> Unit,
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
            onOpen(opening)
        }
    }
    val summary = (state as? HallUiState.Loaded)?.summary
    if (summary != null) {
        SummaryScreen(summary, onBack, onNewCheck)
    } else {
        HallContent(state, onBack, onOpen, viewModel::startNaming, viewModel::stopNaming, viewModel::add)
    }
}

/** Stands in for the hall until 004 T8 builds it: the lists, and a way to make one. */
@Composable
internal fun HallContent(
    state: HallUiState,
    onBack: () -> Unit,
    onOpen: (Uuid) -> Unit,
    onNew: () -> Unit,
    onCancelNew: () -> Unit,
    onSave: (ListName, StarterNames) -> Unit,
) {
    Scaffold(
        topBar = { AddonTopBar(stringResource(Res.string.leaving_name), onBack) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacing.screen),
        ) {
            when (state) {
                HallUiState.Loading -> {}

                HallUiState.Failed -> {
                    Text(stringResource(Res.string.leaving_load_failed))
                }

                is HallUiState.Loaded -> {
                    state.lists.forEach { list -> ListButton(listName(list.name, list.starter)) { onOpen(list.id) } }
                    if (state.canAdd) {
                        TextButton(onNew) { Text(stringResource(Res.string.leaving_list_new)) }
                    }
                }
            }
        }
    }
    val naming = (state as? HallUiState.Loaded)?.naming ?: return
    val names = starterNames()
    NameDialog(
        title = stringResource(Res.string.leaving_list_new),
        initial = "",
        error = naming.error,
        onSave = { onSave(it, names) },
        onCancel = onCancelNew,
    )
}

@Composable
private fun ListButton(
    name: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            name,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.heightIn(min = 56.dp).padding(MaterialTheme.spacing.large),
        )
    }
}
