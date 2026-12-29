package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.AddonTopBar

private val TileSize = 46.dp
private val Grout = 2.dp

/** Where the first lines between tiles are, from the left and from the top of the tiles. */
private val FirstColumn = 23.dp
private val FirstRow = 36.dp

/** A screen of the bathroom: its title on the painted wall, and [content] in front of the tiles. */
@Composable
internal fun WallScreen(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = bathroomColors
    Scaffold(
        topBar = {
            Column {
                AddonTopBar(title, onBack, subtitle = subtitle)
                Spacer(Modifier.fillMaxWidth().height(8.dp).background(colors.tileEdge))
            }
        },
        containerColor = colors.tile,
    ) { padding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.padding(padding).fillMaxSize().tiles(colors),
            content = content,
        )
    }
}

/** Tiles that begin at the top of what this is on. */
internal fun Modifier.tiles(colors: BathroomColors) =
    drawBehind {
        val tile = TileSize.toPx()
        drawRect(colors.tile)
        generateSequence(FirstRow.toPx()) { it + tile }.takeWhile { it < size.height }.forEach { y ->
            drawLine(colors.grout, Offset(0f, y), Offset(size.width, y), Grout.toPx())
        }
        generateSequence(FirstColumn.toPx()) { it + tile }.takeWhile { it < size.width }.forEach { x ->
            drawLine(colors.grout, Offset(x, 0f), Offset(x, size.height), Grout.toPx())
        }
    }
