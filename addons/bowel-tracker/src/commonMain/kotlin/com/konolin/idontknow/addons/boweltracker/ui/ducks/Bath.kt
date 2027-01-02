// The measures of the bath and its water, from docs/design/bathroom/screens/ducks.html.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.ducks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.entriesNeeded
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_hidden
import com.konolin.idontknow.addons.boweltracker.resources.bowel_ducks_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_ducks_trophies
import com.konolin.idontknow.addons.boweltracker.resources.bowel_part_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_unknown
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** The narrowest a duck gets at the normal text size. With larger text fewer swim beside each other. */
private val LeastColumn = 92.dp
private const val MOST_COLUMNS = 3

private val Rim = 12.dp
private val TubShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp, bottomStart = 60.dp, bottomEnd = 60.dp)
private val WaterShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 44.dp, bottomEnd = 44.dp)
private val DuckRoom = 96.dp
private val DuckWidth = 76.dp

/** The bath: the ducks that move in by the number of entries, then those that come with a trophy (AC-76). */
@Composable
internal fun Bath(
    state: DucksUiState.Loaded,
    onShow: (Duck) -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(TubShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(Rim),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().clip(WaterShape).background(bathroomColors.water)) {
            val least = LeastColumn * LocalDensity.current.fontScale
            val columns = (maxWidth / least).toInt().coerceIn(1, MOST_COLUMNS)
            val (byEntries, byTrophy) = Duck.entries.partition { it.entriesNeeded != null }
            Column(Modifier.padding(bottom = MaterialTheme.spacing.section)) {
                Section(stringResource(Res.string.bowel_ducks_entries), byEntries, state, columns, onShow)
                Section(stringResource(Res.string.bowel_ducks_trophies), byTrophy, state, columns, onShow)
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    ducks: List<Duck>,
    state: DucksUiState.Loaded,
    columns: Int,
    onShow: (Duck) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
    // The count goes below the title when the two don't fit beside each other.
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(start = spacing.medium, end = spacing.medium, top = spacing.medium),
    ) {
        val ink = MaterialTheme.colorScheme.onSurface
        Text(title, color = ink, style = style, modifier = Modifier.semantics { heading() })
        val unlocked = ducks.count { it in state.unlocked }
        Text(stringResource(Res.string.bowel_part_found, unlocked, ducks.size), color = ink, style = style)
    }
    ducks.chunked(columns).forEach { row ->
        Row {
            row.forEach { duck ->
                Swimming(
                    duck,
                    unlocked = duck in state.unlocked,
                    picked = duck == state.picked,
                    onShow = { onShow(duck) },
                    modifier = Modifier.weight(1f),
                )
            }
            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** A duck in the water with its name, or only its outline (AC-78). */
@Composable
private fun Swimming(
    duck: Duck,
    unlocked: Boolean,
    picked: Boolean,
    onShow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val label = stringResource(if (unlocked) duck.nameText else Res.string.bowel_duck_hidden)
    val light = bathroomColors.cabinetPicked
    val water = bathroomColors.water
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .selectable(picked, role = Role.Button, onClick = onShow)
                .semantics { contentDescription = label }
                .padding(horizontal = spacing.tiny, vertical = spacing.small),
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier =
                Modifier
                    .size(DuckRoom)
                    .drawBehind { if (picked) light(light, water) }
                    .padding(bottom = spacing.medium),
        ) {
            DuckDrawing(duck, Modifier.width(DuckWidth), unlocked = unlocked)
        }
        Text(
            stringResource(if (unlocked) duck.nameText else Res.string.bowel_unknown),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            // The place already says what it is.
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

/** The light around the picked duck, with the water in front of its lower edge. */
private fun DrawScope.light(
    light: Color,
    water: Color,
) {
    drawCircle(light, size.width / 2, Offset(size.width / 2, size.height / 2))
    val top = size.height * 0.88f
    val wave =
        Path().apply {
            moveTo(0f, top)
            quadraticTo(size.width * 0.25f, top - size.height * 0.07f, size.width * 0.5f, top)
            quadraticTo(size.width * 0.75f, top + size.height * 0.07f, size.width, top)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
    drawPath(wave, water)
}
