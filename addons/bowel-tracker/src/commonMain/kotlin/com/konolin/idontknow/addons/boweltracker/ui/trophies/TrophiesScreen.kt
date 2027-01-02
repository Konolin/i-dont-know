package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_count
import com.konolin.idontknow.addons.boweltracker.ui.CardPage
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TrophiesScreen(
    onBack: () -> Unit,
    viewModel: TrophiesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TrophiesContent(state, onBack, viewModel::show)
}

/** The cabinet, with the card of one trophy at the bottom. */
@Composable
internal fun TrophiesContent(
    state: TrophiesUiState,
    onBack: () -> Unit,
    onShow: (Trophy) -> Unit,
) {
    val loaded = state as? TrophiesUiState.Loaded
    val count = loaded?.let { stringResource(Res.string.bowel_trophies_count, it.cabinet.found) }
    WallScreen(stringResource(Res.string.bowel_trophies), onBack, subtitle = count) {
        when (state) {
            TrophiesUiState.Loading -> {}

            TrophiesUiState.Failed -> {
                LoadFailed()
            }

            is TrophiesUiState.Loaded -> {
                Trophies(state, onShow)
            }
        }
    }
}

@Composable
private fun LoadFailed() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.padding(MaterialTheme.spacing.screen),
    ) {
        Text(stringResource(Res.string.bowel_load_failed), Modifier.padding(MaterialTheme.spacing.large))
    }
}

@Composable
private fun Trophies(
    state: TrophiesUiState.Loaded,
    onShow: (Trophy) -> Unit,
) {
    CardPage(card = { scrolls, modifier -> TrophyCard(state, scrolls, modifier) }) {
        CabinetShelves(state.cabinet, state.shown, onShow)
    }
}
