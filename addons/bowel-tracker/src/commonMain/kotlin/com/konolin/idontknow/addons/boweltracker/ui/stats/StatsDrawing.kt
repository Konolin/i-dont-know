// The shapes of the stats, measured in docs/design/bathroom/screens/stats-calendar-full.html.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.ui.drawing.BathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors

private val DashedEdge = 3.dp

/** A roll seen from its end, filling a square of [diameter] at [topLeft]. */
private fun DrawScope.rollEnd(
    topLeft: Offset,
    diameter: Float,
    colors: BathroomColors,
    paper: Color = Color.White,
) {
    val centre = topLeft + Offset(diameter / 2, diameter / 2)
    val unit = diameter / 24
    drawCircle(paper, 11 * unit, centre)
    drawCircle(colors.rollEndRing, 7.5f * unit, centre, style = Stroke(1.5f * unit))
    drawCircle(colors.tube, 4.5f * unit, centre)
    drawCircle(colors.tubeHole, 2.8f * unit, centre)
}

@Composable
internal fun RollEnd(
    diameter: Dp,
    modifier: Modifier = Modifier,
    /** White, unless it stands on white. */
    paper: Color = Color.White,
) {
    val colors = bathroomColors
    Canvas(modifier.size(diameter)) { rollEnd(Offset.Zero, size.width, colors, paper) }
}

/** [rolls] roll ends beside each other, the last one cut where the number ends. */
@Composable
internal fun RollRow(
    rolls: Float,
    diameter: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    Canvas(modifier.size(diameter * rolls, diameter)) {
        val wide = size.height
        clipRect(right = size.width) {
            var left = 0f
            while (left < size.width - 1) {
                rollEnd(Offset(left, 0f), wide, colors)
                left += wide
            }
        }
    }
}

/** The dashes on the right of a sheet that is pulled off a roll. */
internal fun Modifier.dashedEnd(color: Color) =
    drawBehind {
        val width = DashedEdge.toPx()
        val x = size.width - width / 2
        val dashes = PathEffect.dashPathEffect(floatArrayOf(2 * width, width))
        drawLine(color, Offset(x, 0f), Offset(x, size.height), width, pathEffect = dashes)
    }

/** The light across the mirror above the calendar's numbers. */
internal fun Modifier.mirrorShine(color: Color) =
    drawBehind {
        val wave =
            Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, 52.dp.toPx())
                val wide = size.width
                cubicTo(wide * 0.72f, 30.dp.toPx(), wide * 0.55f, 66.dp.toPx(), wide * 0.3f, 42.dp.toPx())
                cubicTo(size.width * 0.18f, 30.dp.toPx(), size.width * 0.08f, 44.dp.toPx(), 0f, 40.dp.toPx())
                close()
            }
        drawPath(wave, color)
        val streak =
            Path().apply {
                addRect(Rect(Offset(size.width * 0.52f, -size.height), Offset(size.width * 0.58f, size.height * 2)))
            }
        clipRect {
            drawContext.transform.rotate(30f, Offset(size.width * 0.55f, size.height / 2))
            drawPath(streak, color.copy(alpha = 0.35f))
            drawContext.transform.rotate(-30f, Offset(size.width * 0.55f, size.height / 2))
        }
    }
