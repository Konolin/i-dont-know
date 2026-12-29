package com.konolin.idontknow.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.home_list_reset
import com.konolin.idontknow.shell.BarActions
import com.konolin.idontknow.shell.LoadFailed
import com.konolin.idontknow.shell.MessageWithButton
import com.konolin.idontknow.shell.Tab
import com.konolin.idontknow.shell.TabScaffold
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The house: one room for each added addon. */
@Composable
fun HomeScreen(
    onOpen: (Addon) -> Unit,
    onBrowseAddons: () -> Unit,
    bars: BarActions,
    floorToShow: Int?,
    onFloorShown: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.askAgain()
        onPauseOrDispose {}
    }
    TabScaffold(Tab.HOME, bars) { padding ->
        HomeContent(
            state = state,
            onOpen = onOpen,
            onBrowseAddons = onBrowseAddons,
            onRetry = viewModel::loadAgain,
            modifier = Modifier.padding(padding),
            floorToShow = floorToShow,
            onFloorShown = onFloorShown,
        )
    }
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onOpen: (Addon) -> Unit,
    onBrowseAddons: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    floorToShow: Int? = null,
    onFloorShown: () -> Unit = {},
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.section, Alignment.Bottom),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    // Counted from the bottom, so the screen opens at the ground floor (AC-52) and a floor added on
                    // top doesn't move what the user was looking at.
                    .verticalScroll(rememberScrollState(), reverseScrolling = true)
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .padding(MaterialTheme.spacing.screen),
        ) {
            when (state) {
                HomeUiState.Loading -> {}

                HomeUiState.Failed -> {
                    LoadFailed(onRetry)
                }

                is HomeUiState.Loaded -> {
                    House(
                        addons = state.addons,
                        doneToday = state.doneToday,
                        hasFreeRoom = state.hasFreeRoom,
                        onOpen = onOpen,
                        onAddRoom = onBrowseAddons,
                        floorToShow = floorToShow,
                        onFloorShown = onFloorShown,
                    )
                    if (state.wasReset) {
                        Text(
                            stringResource(Res.string.home_list_reset),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (state.addons.isEmpty()) {
                        MessageWithButton(
                            message = stringResource(Res.string.home_empty),
                            button = stringResource(Res.string.home_empty_action),
                            onClick = onBrowseAddons,
                        )
                    }
                }
            }
        }
    }
}
