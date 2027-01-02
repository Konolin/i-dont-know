package com.konolin.idontknow.addons.boweltracker.ui.ducks

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_ducks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_ducks_count
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.ui.CardPage
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DucksScreen(
    onBack: () -> Unit,
    viewModel: DucksViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DucksContent(state, onBack, viewModel::show, viewModel::use)
}

/** The bath with all the ducks, and the card of one of them at the bottom. */
@Composable
internal fun DucksContent(
    state: DucksUiState,
    onBack: () -> Unit,
    onShow: (Duck) -> Unit,
    onUse: (Duck) -> Unit,
) {
    val loaded = state as? DucksUiState.Loaded
    val count = loaded?.let { stringResource(Res.string.bowel_ducks_count, it.unlocked.size) }
    WallScreen(stringResource(Res.string.bowel_ducks), onBack, subtitle = count) {
        when (state) {
            DucksUiState.Loading -> {}

            DucksUiState.Failed -> {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.padding(MaterialTheme.spacing.screen),
                ) {
                    Text(stringResource(Res.string.bowel_load_failed), Modifier.padding(MaterialTheme.spacing.large))
                }
            }

            is DucksUiState.Loaded -> {
                CardPage(card = { scrolls, modifier -> DuckCard(state, scrolls, onUse, modifier) }) {
                    Bath(state, onShow)
                }
            }
        }
    }
}
