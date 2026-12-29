package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val ToothWidth = 12.5.dp
private val ToothHeight = 8.dp
private val AboveTeeth = 6.dp

/** The height of what [tornEdge] is on. */
internal val TornEdgeHeight = AboveTeeth + ToothHeight

/** The dashes along the bottom, where the next sheet starts. */
internal fun Modifier.tearLine(
    color: Color,
    width: Dp = 3.dp,
) = drawBehind {
    val line = width.toPx()
    val y = size.height - line / 2
    val dashes = PathEffect.dashPathEffect(floatArrayOf(2 * line, line))
    drawLine(color, Offset(0f, y), Offset(size.width, y), line, pathEffect = dashes)
}

/** The end of a sheet that was torn off, as wide as what this is on and [TornEdgeHeight] high. */
internal fun Modifier.tornEdge(paper: Color) =
    drawBehind {
        // As many whole teeth as fit, so that both ends look the same.
        val pairs = (size.width / (2 * ToothWidth.toPx())).roundToInt().coerceAtLeast(1)
        val edge =
            Path().apply {
                lineTo(size.width, 0f)
                lineTo(size.width, AboveTeeth.toPx())
                tearOff(size.width, size.width / (2 * pairs), ToothHeight.toPx())
                close()
            }
        drawPath(edge, paper)
    }
