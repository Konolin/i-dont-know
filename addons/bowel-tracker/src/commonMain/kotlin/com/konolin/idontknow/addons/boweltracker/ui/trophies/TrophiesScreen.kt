package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_count
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The widest the cabinet and the card are drawn. */
private val MaxCabinetWidth = 480.dp

/** A screen lower than this, at the normal text size, has no room to keep the card in place. */
private val LowPage = 480.dp

private const val CARD_SHARE = 0.5f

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
    val spacing = MaterialTheme.spacing
    BoxWithConstraints(Modifier.widthIn(max = MaxCabinetWidth).fillMaxSize()) {
        // Large text, or a low screen: the card goes to the end of the page, so that the cabinet stays in reach.
        val pinned = maxHeight >= LowPage * LocalDensity.current.fontScale
        val cardHeight = maxHeight * CARD_SHARE
        Column(Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.screen, vertical = spacing.medium),
            ) {
                CabinetShelves(state.cabinet, state.shown, onShow)
                if (!pinned) TrophyCard(state, scrolls = false)
            }
            if (pinned) {
                TrophyCard(
                    state,
                    scrolls = true,
                    Modifier
                        .padding(start = spacing.large, end = spacing.large, bottom = spacing.screen)
                        .heightIn(max = cardHeight),
                )
            }
        }
    }
}
