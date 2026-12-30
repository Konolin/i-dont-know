package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Progress
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_progress
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_not_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_unknown
import com.konolin.idontknow.addons.boweltracker.ui.dayAndMonth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TrophyDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.foundText
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.hintText
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

private val TileSize = 100.dp
private val DrawingSize = 84.dp

/**
 * The picked trophy, large, with what is known about it (AC-67). The card that keeps its place [scrolls] what doesn't
 * fit in it; the one at the end of the page is scrolled with the page.
 */
@Composable
internal fun TrophyCard(
    state: TrophiesUiState.Loaded,
    scrolls: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        val trophy = state.shown
        if (trophy == null) {
            Text(stringResource(Res.string.bowel_trophies_hint), Modifier.padding(spacing.screen))
            return@Surface
        }
        // Each trophy begins at its top.
        key(trophy) {
            val inside = if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier
            val scroll = inside.padding(spacing.large)
            if (hasLargeText()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.medium), modifier = scroll) {
                    Tile(trophy, state)
                    About(trophy, state)
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.large),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = scroll,
                ) {
                    Tile(trophy, state)
                    About(trophy, state, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Tile(
    trophy: Trophy,
    state: TrophiesUiState.Loaded,
) {
    val colors = bathroomColors
    val found = state.cabinet.completion(trophy) != null
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(TileSize)
                .clip(MaterialTheme.shapes.large)
                .background(if (found) colors.rarities[trophy.rarity.ordinal] else colors.emptyTile),
    ) { TrophyDrawing(trophy, found, Modifier.width(DrawingSize)) }
}

@Composable
private fun About(
    trophy: Trophy,
    state: TrophiesUiState.Loaded,
    modifier: Modifier = Modifier,
) {
    val completion = state.cabinet.completion(trophy)
    val rarity = stringResource(trophy.rarity.nameText)
    Column(modifier) {
        Text(
            if (completion == null) {
                stringResource(Res.string.bowel_trophy_not_found, rarity)
            } else {
                val date = completion.at.date
                val day = date.dayAndMonth()
                val told = if (date.year == state.year) day else "$day ${date.year}"
                stringResource(Res.string.bowel_trophy_found, rarity, told)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(if (completion == null) Res.string.bowel_unknown else trophy.nameText),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        Text(
            stringResource(if (completion == null) trophy.hintText else trophy.foundText),
            style = MaterialTheme.typography.bodyMedium,
        )
        val progress = state.cabinet.progress[trophy]
        if (completion == null && progress != null) HowFar(progress)
    }
}

/** "9 of 11" beside its bar. */
@Composable
private fun HowFar(progress: Progress) {
    val spacing = MaterialTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = spacing.small),
    ) {
        LinearProgressIndicator(
            progress = { progress.have.toFloat() / progress.needed },
            gapSize = 0.dp,
            drawStopIndicator = {},
            // The words beside it say the same.
            modifier = Modifier.weight(1f).clearAndSetSemantics {},
        )
        Text(
            stringResource(Res.string.bowel_progress, progress.have, progress.needed),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
