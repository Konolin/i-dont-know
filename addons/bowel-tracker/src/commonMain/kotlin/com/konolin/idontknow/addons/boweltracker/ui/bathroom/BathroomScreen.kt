// The places of what stands in the room, from docs/design/bathroom/screens/room.html without its top bar.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.bathroom

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_arrow_down
import com.konolin.idontknow.addons.boweltracker.resources.bowel_ducks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_gear
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_date
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_never
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_today
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_yesterday
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies
import com.konolin.idontknow.addons.boweltracker.ui.EntrySummary
import com.konolin.idontknow.addons.boweltracker.ui.asHoursAndMinutes
import com.konolin.idontknow.addons.boweltracker.ui.drawing.BathroomDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.BathroomHeight
import com.konolin.idontknow.addons.boweltracker.ui.drawing.BathroomWidth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckBubble
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.HangingRoll
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TrophyDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.floorBoards
import com.konolin.idontknow.addons.boweltracker.ui.drawing.halfSheetBelow
import com.konolin.idontknow.addons.boweltracker.ui.drawing.paperStart
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tearLine
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.addons.boweltracker.ui.rememberPull
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** A drawing smaller than this is hard to use, so the screen scrolls instead. */
private const val SMALLEST_SCALE = 0.6f

private val ButtonHeight = 48.dp

@Composable
internal fun BathroomScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onList: () -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit,
    onTrophies: () -> Unit,
    onDucks: () -> Unit,
    viewModel: BathroomViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BathroomContent(state, onBack, onAdd, onList, onSettings, onStats, onTrophies, onDucks)
}

/** The bathroom seen from the front, with the latest entry on its floor. */
@Composable
internal fun BathroomContent(
    state: BathroomUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onList: () -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit,
    onTrophies: () -> Unit,
    onDucks: () -> Unit,
) {
    Scaffold(
        topBar = {
            AddonTopBar(stringResource(Res.string.bowel_name), onBack, subtitle = state.lastSeen()) {
                val settings = stringResource(Res.string.bowel_settings)
                BarButton(Res.drawable.bowel_gear, settings, onClick = onSettings)
            }
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val byWidth = min(maxWidth, BathroomWidth) / BathroomWidth
            // Large text, or a screen too low for the room: the card scrolls along, so that nothing is cut off.
            if (hasLargeText() || maxHeight / BathroomHeight < SMALLEST_SCALE) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                ) {
                    // In the drawing large words would cover the mirror, so there the duck speaks from above it.
                    val large = hasLargeText()
                    if (large) SpokenLine(state, byWidth)
                    Furnished(state, byWidth, onAdd, onStats, onTrophies, onDucks, withLine = !large)
                    Floor(state, onList)
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    // The card takes the height that it needs, and the drawing gets the rest.
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                        val scale = minOf(byWidth, maxHeight / BathroomHeight)
                        Furnished(state, scale, onAdd, onStats, onTrophies, onDucks)
                    }
                    Floor(state, onList)
                }
            }
        }
    }
}

/** The floor in front of the room, with the card on it. */
@Composable
private fun Floor(
    state: BathroomUiState,
    onList: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth().floorBoards(bathroomColors),
    ) { LatestEntry(state, onList) }
}

/** "Last seen today, 08:12" (AC-56), or nothing while that isn't known. */
@Composable
private fun BathroomUiState.lastSeen(): String? = if (this is BathroomUiState.Loaded) lastSeenText(latest) else null

@Composable
private fun lastSeenText(entry: EntrySummary?): String =
    when (entry?.date) {
        null -> stringResource(Res.string.bowel_last_seen_never)
        DateLabel.Today -> stringResource(Res.string.bowel_last_seen_today, entry.time.asHoursAndMinutes())
        DateLabel.Yesterday -> stringResource(Res.string.bowel_last_seen_yesterday, entry.time.asHoursAndMinutes())
        else -> stringResource(Res.string.bowel_last_seen_date, entry.date.text())
    }

/** The drawing with the wall roll, the duck and what it says on it. */
@Composable
private fun Furnished(
    state: BathroomUiState,
    scale: Float,
    onAdd: () -> Unit,
    onStats: () -> Unit,
    onTrophies: () -> Unit,
    onDucks: () -> Unit,
    withLine: Boolean = true,
) {
    val loaded = state as? BathroomUiState.Loaded
    Box(Modifier.size(BathroomWidth * scale, BathroomHeight * scale)) {
        BathroomDrawing(scale, Modifier.fillMaxSize())
        Mirror(scale, onStats)
        Shelf(loaded?.shelf.orEmpty(), scale, onTrophies)
        // While the choice isn't read yet no duck is drawn, rather than one that is swapped a moment later.
        val duck = state.duck
        if (duck != null) SittingDuck(duck, scale, onDucks)
        val line = state.line.takeIf { withLine }
        if (line != null) {
            DuckBubble(
                line,
                tailStart = 112.dp * scale,
                modifier =
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp * scale, bottom = (BathroomHeight - 292.dp) * scale)
                        // Ends before the paper does begin, on a small drawing too.
                        .widthIn(max = 208.dp * scale),
            )
        }
        // A full roll while there is nothing to go by (AC-58).
        WallRoll(loaded?.latest?.rating ?: Rating.FULL, scale, onAdd)
    }
}

/** The duck in the drawing. While the choice isn't read yet there is none, rather than one swapped a moment later. */
private val BathroomUiState.duck: Duck?
    get() = (this as? BathroomUiState.Loaded)?.duck ?: Duck.CLASSIC.takeIf { this == BathroomUiState.Failed }

/** What the duck says. It greets also while the entries can't be read (AC-59). */
private val BathroomUiState.line: DuckLine?
    get() = (this as? BathroomUiState.Loaded)?.line ?: duck?.let(DuckLine::Hello)

/** What the duck says on a line of its own, above the drawing. */
@Composable
private fun SpokenLine(
    state: BathroomUiState,
    scale: Float,
) {
    val line = state.line ?: return
    DuckBubble(
        line,
        tailStart = 112.dp * scale,
        modifier =
            Modifier
                .width(BathroomWidth * scale)
                .padding(horizontal = MaterialTheme.spacing.large)
                // Room for the tail, which takes none of its own.
                .padding(bottom = MaterialTheme.spacing.large),
    )
}

/** The duck on the toilet, which opens the ducks (AC-76). */
@Composable
private fun SittingDuck(
    duck: Duck,
    scale: Float,
    onDucks: () -> Unit,
) {
    val label = stringResource(Res.string.bowel_ducks)
    Box(Modifier.offset(108.dp * scale, 318.dp * scale).width(124.dp * scale)) {
        DuckDrawing(duck, Modifier.fillMaxWidth())
        // Stops short of the paper at the duck's right, which is tapped too.
        Box(
            Modifier
                .matchParentSize()
                .padding(end = 8.dp * scale)
                .clip(RoundedCornerShape(16.dp * scale))
                .clickable(role = Role.Button, onClick = onDucks)
                .semantics { contentDescription = label },
        )
    }
}

/** The mirror, which opens the stats (AC-102). */
@Composable
private fun Mirror(
    scale: Float,
    onStats: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier =
            Modifier
                .offset(22.dp * scale, 6.dp * scale)
                .size(132.dp * scale, 150.dp * scale)
                .clip(RoundedCornerShape(16.dp * scale))
                .clickable(role = Role.Button, onClick = onStats)
                .padding(start = 8.dp * scale, end = 8.dp * scale, bottom = 19.dp * scale),
    ) {
        Text(
            stringResource(Res.string.bowel_stats),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            // The mirror keeps its size, so large text gets as large as it still fits (AC-60).
            autoSize = TextAutoSize.StepBased(maxFontSize = MaterialTheme.typography.titleLarge.fontSize),
        )
    }
}

/** The roll on the wall, whose paper is tapped or pulled to add an entry (AC-55). */
@Composable
private fun WallRoll(
    rating: Rating,
    scale: Float,
    onAdd: () -> Unit,
) {
    val colors = bathroomColors
    val left = 216.dp
    val top = 140.dp
    HangingRoll(
        rating,
        pulled = 0.dp,
        modifier = Modifier.offset(left * scale, top * scale).size(170.dp * scale, 150.dp * scale),
        paper = false,
    )
    val start = paperStart(rating)
    val pull = rememberPull(onAdd)
    // Wide enough for its words on a small drawing too. Large text takes the wall up to its edge.
    val width = if (hasLargeText()) (BathroomWidth - left - start.x.dp) * scale else max(90.dp * scale, 84.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .offset((left + start.x.dp) * scale, (top + start.y.dp) * scale)
                .width(width)
                .then(if (rating.halfPoints % 2 == 1) Modifier.halfSheetBelow(colors.paper) else Modifier)
                .background(colors.paper)
                .tearLine(colors.tearLine)
                .then(pull.modifier)
                .heightIn(min = 128.dp * scale + pull.pulled)
                .padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
        Text(
            stringResource(Res.string.bowel_pull),
            color = colors.accentOnPaper,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
        Icon(painterResource(Res.drawable.bowel_arrow_down), contentDescription = null, tint = colors.accentOnPaper)
    }
}

/** The four trophies found last, and the button that opens the cabinet (AC-64, AC-73). */
@Composable
private fun Shelf(
    trophies: List<Trophy>,
    scale: Float,
    onTrophies: () -> Unit,
) {
    // Side by side in the middle of the shelf, the one found last at the right.
    val first = 276f - (trophies.size * 43f - 5f) / 2
    trophies.forEachIndexed { index, trophy ->
        // For a screen reader, which can't see the drawing.
        val name = stringResource(trophy.nameText)
        TrophyDrawing(
            trophy,
            found = true,
            Modifier
                .offset((first + index * 43f).dp * scale, 28.dp * scale)
                .width(38.dp * scale)
                .semantics { contentDescription = name },
        )
    }
    // The button keeps its size on a small drawing, around the same middle.
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.offset(y = 114.dp * scale - ButtonHeight / 2).width(BathroomWidth * scale),
    ) {
        Surface(
            onClick = onTrophies,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.offset(x = (276.dp - BathroomWidth / 2) * scale).heightIn(min = ButtonHeight),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    stringResource(Res.string.bowel_trophies),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
                )
            }
        }
    }
}
