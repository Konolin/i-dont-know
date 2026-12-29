package com.konolin.idontknow.addons.boweltracker.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.konolin.idontknow.addons.boweltracker.domain.duckMood
import com.konolin.idontknow.addons.boweltracker.domain.kindLine
import com.konolin.idontknow.addons.boweltracker.domain.turnsDuckToWall
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckBubble
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.PaperRoll
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText

private val DuckWidth = 104.dp
private val BubbleWidth = 132.dp

/** The duck and what it says about the entry, beside the roll that was left. */
@Composable
internal fun DetailDrawing(entry: EntryDetailUiState.Loaded) {
    val isLarge = hasLargeText()
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large)
            .heightIn(min = 172.dp)
            .clipToBounds(),
    ) {
        val rollWidth = min(maxWidth - BubbleWidth - 16.dp, 160.dp)
        if (isLarge) {
            Column {
                Bubble(entry, Modifier.padding(start = 10.dp, top = 10.dp, end = 10.dp).fillMaxWidth())
                Row(verticalAlignment = Alignment.Bottom) {
                    EntryDuck(entry, Modifier.padding(start = 10.dp, top = 15.dp).offset(y = 4.dp))
                    PaperRoll(entry.rating, Modifier.padding(10.dp).width(rollWidth))
                }
            }
        } else {
            PaperRoll(
                entry.rating,
                Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 10.dp).width(rollWidth),
            )
            Bubble(entry, Modifier.padding(start = 10.dp, top = 10.dp).width(BubbleWidth))
            Box(Modifier.align(Alignment.BottomStart)) {
                EntryDuck(entry, Modifier.padding(start = 10.dp).offset(y = 4.dp))
            }
        }
    }
}

@Composable
private fun Bubble(
    entry: EntryDetailUiState.Loaded,
    modifier: Modifier,
) = DuckBubble(
    kindLine(entry.kinds),
    tailStart = 46.dp,
    modifier = modifier,
    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
private fun EntryDuck(
    entry: EntryDetailUiState.Loaded,
    modifier: Modifier,
) = DuckDrawing(
    entry.duck,
    modifier.width(DuckWidth),
    mood = entry.rating.duckMood,
    facesLeft = entry.rating.turnsDuckToWall,
)
