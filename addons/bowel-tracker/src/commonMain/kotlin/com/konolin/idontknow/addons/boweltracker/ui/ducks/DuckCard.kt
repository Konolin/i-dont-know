package com.konolin.idontknow.addons.boweltracker.ui.ducks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.Progress
import com.konolin.idontknow.addons.boweltracker.domain.entriesNeeded
import com.konolin.idontknow.addons.boweltracker.domain.trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_from_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_from_start
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_from_trophy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_in_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_needs_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_needs_trophy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_unknown
import com.konolin.idontknow.addons.boweltracker.ui.HowFar
import com.konolin.idontknow.addons.boweltracker.ui.aboutText
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.hintText
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.addons.boweltracker.ui.rarity
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

private val TileWidth = 116.dp
private val TileHeight = 134.dp
private val DuckWidth = 92.dp
private val ButtonHeight = 48.dp

/**
 * The picked duck, large, with where it came from or what it takes (AC-79). The card that keeps its place
 * [scrolls] what doesn't fit in it; the one at the end of the page is scrolled with the page.
 */
@Composable
internal fun DuckCard(
    state: DucksUiState.Loaded,
    scrolls: Boolean,
    onUse: (Duck) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        val duck = state.picked
        // Each duck begins at its top.
        key(duck) {
            val inside = if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier
            val scroll = inside.padding(spacing.large)
            if (hasLargeText()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.medium), modifier = scroll) {
                    Tile(duck, duck in state.unlocked)
                    About(duck, state, onUse)
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.large),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = scroll,
                ) {
                    Tile(duck, duck in state.unlocked)
                    About(duck, state, onUse, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Tile(
    duck: Duck,
    unlocked: Boolean,
) {
    val colors = bathroomColors
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(TileWidth, TileHeight)
                .clip(MaterialTheme.shapes.large)
                .background(if (unlocked) colors.rarities[duck.rarity.ordinal] else colors.emptyTile),
    ) {
        DuckDrawing(duck, Modifier.width(DuckWidth).padding(top = MaterialTheme.spacing.medium), unlocked = unlocked)
    }
}

@Composable
private fun About(
    duck: Duck,
    state: DucksUiState.Loaded,
    onUse: (Duck) -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlocked = duck in state.unlocked
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny), modifier = modifier) {
        Text(
            stringResource(if (unlocked) duck.nameText else Res.string.bowel_unknown),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        if (unlocked) Moved(duck, state, onUse) else Missing(duck, state.entries)
    }
}

/** What a duck that moved in says about itself, and the way to put it on the toilet. */
@Composable
private fun Moved(
    duck: Duck,
    state: DucksUiState.Loaded,
    onUse: (Duck) -> Unit,
) {
    Text(stringResource(duck.aboutText), style = MaterialTheme.typography.bodyMedium)
    val trophy = duck.trophy
    val needed = duck.entriesNeeded ?: 0
    Text(
        when {
            trophy != null -> stringResource(Res.string.bowel_duck_from_trophy, stringResource(trophy.nameText))
            needed > 0 -> stringResource(Res.string.bowel_duck_from_entries, needed)
            else -> stringResource(Res.string.bowel_duck_from_start)
        },
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (duck == state.shown) {
        Text(
            stringResource(Res.string.bowel_duck_in_use),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = MaterialTheme.spacing.small),
        )
    } else {
        if (state.changeFailed) {
            Text(
                stringResource(Res.string.bowel_duck_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            onClick = { onUse(duck) },
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.padding(top = MaterialTheme.spacing.small).fillMaxWidth().heightIn(min = ButtonHeight),
        ) { Text(stringResource(Res.string.bowel_duck_use), textAlign = TextAlign.Center) }
    }
}

/** What it takes for a duck to move in, and how far that is where it counts. */
@Composable
private fun Missing(
    duck: Duck,
    entries: Int,
) {
    val needed = duck.entriesNeeded
    val trophy = duck.trophy
    if (needed != null) {
        Text(stringResource(Res.string.bowel_duck_needs_entries, needed), style = MaterialTheme.typography.bodyMedium)
        HowFar(Progress(entries.coerceAtMost(needed), needed))
    } else if (trophy != null) {
        Text(
            stringResource(Res.string.bowel_duck_needs_trophy, stringResource(trophy.hintText)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
