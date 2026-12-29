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

// In the units of the drawings of the roll.
internal const val SHEET_WIDTH = 50f
internal const val TOOTH_WIDTH = 10f
internal const val TOOTH_HEIGHT = 6f
internal const val TORN_SHEET_LENGTH = 20f
internal const val PAPER_WIDTH = 90f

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

/** Draws the torn edge of paper to the left: teeth that are [toothWidth] from tip to notch, for [width] in all. */
internal fun Path.tearOff(
    width: Float,
    toothWidth: Float,
    toothHeight: Float,
) = repeat((width / toothWidth).roundToInt()) { tooth ->
    relativeLineTo(-toothWidth, if (tooth % 2 == 0) toothHeight else -toothHeight)
}

/** The half sheet that hangs below a piece of paper of this size for a half point. */
internal fun Modifier.halfSheetBelow(color: Color) =
    drawBehind {
        val unit = size.width / PAPER_WIDTH
        val sheet =
            Path().apply {
                moveTo(0f, size.height)
                relativeLineTo(SHEET_WIDTH * unit, 0f)
                relativeLineTo(0f, TORN_SHEET_LENGTH * unit)
                tearOff(SHEET_WIDTH * unit, TOOTH_WIDTH * unit, TOOTH_HEIGHT * unit)
                close()
            }
        drawPath(sheet, color)
    }
