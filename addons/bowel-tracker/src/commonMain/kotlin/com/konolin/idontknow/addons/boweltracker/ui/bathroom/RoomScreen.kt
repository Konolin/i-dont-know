// The places of what stands in the room, from docs/design/bathroom/screens/room.html without its top bar.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.bathroom

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_arrow_down
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_date
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_never
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_today
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_yesterday
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.ui.EntrySummary
import com.konolin.idontknow.addons.boweltracker.ui.asHoursAndMinutes
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckBubble
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.HangingRoll
import com.konolin.idontknow.addons.boweltracker.ui.drawing.Room
import com.konolin.idontknow.addons.boweltracker.ui.drawing.RoomHeight
import com.konolin.idontknow.addons.boweltracker.ui.drawing.RoomWidth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.halfSheetBelow
import com.konolin.idontknow.addons.boweltracker.ui.drawing.paperStart
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tearLine
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.rememberPull
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.AddonTopBar
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The room that the latest entry takes below the drawing. */
private val CardRoom = 110.dp

/** A drawing smaller than this is hard to use, so the screen scrolls instead. */
private const val SMALLEST_SCALE = 0.6f

@Composable
internal fun RoomScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onList: () -> Unit,
    viewModel: RoomViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RoomContent(state, onBack, onAdd, onList)
}

/** The bathroom seen from the front, with the latest entry on its floor. */
@Composable
internal fun RoomContent(
    state: RoomUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onList: () -> Unit,
) {
    Scaffold(
        topBar = { AddonTopBar(stringResource(Res.string.bowel_name), onBack, subtitle = state.lastSeen()) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val byWidth = min(maxWidth, RoomWidth) / RoomWidth
            val fitting = minOf(byWidth, (maxHeight - CardRoom) / RoomHeight)
            val scrolls = hasLargeText() || fitting < SMALLEST_SCALE
            val scale = if (scrolls) byWidth else fitting
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier),
            ) {
                Furnished(state, scale, onAdd)
                LatestEntry(state, onList)
            }
        }
    }
}

/** "Last seen today, 08:12" (AC-56), or nothing while that isn't known. */
@Composable
private fun RoomUiState.lastSeen(): String? = if (this is RoomUiState.Loaded) lastSeenText(latest) else null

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
    state: RoomUiState,
    scale: Float,
    onAdd: () -> Unit,
) {
    val loaded = state as? RoomUiState.Loaded
    Box(Modifier.size(RoomWidth * scale, RoomHeight * scale)) {
        Room(scale, Modifier.fillMaxSize())
        DuckDrawing(
            loaded?.duck ?: Duck.CLASSIC,
            Modifier.offset(108.dp * scale, 318.dp * scale).width(124.dp * scale),
        )
        if (loaded != null) {
            DuckBubble(
                loaded.line,
                tailStart = 112.dp * scale,
                modifier =
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp * scale, bottom = (RoomHeight - 292.dp) * scale)
                        // Ends before the paper does begin, on a small drawing too.
                        .widthIn(max = 208.dp * scale),
            )
        }
        // A full roll while there is nothing to go by (AC-58).
        WallRoll(loaded?.latest?.rating ?: Rating.FULL, scale, onAdd)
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
    val width = if (hasLargeText()) (RoomWidth - left - start.x.dp) * scale else max(90.dp * scale, 84.dp)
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
