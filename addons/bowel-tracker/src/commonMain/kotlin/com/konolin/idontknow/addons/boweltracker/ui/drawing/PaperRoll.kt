// The measures of the roll, from the drawings in docs/design/bathroom.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import kotlin.math.roundToInt

// Everything is measured in the drawings of docs/design/bathroom, which are 170 wide.

/** The part of the drawing that is shown. Half a sheet needs more room below than the roll does above. */
private val WithFullRoll = Rect(left = 0f, top = 0f, right = 170f, bottom = 150f)
private val InTile = Rect(left = 2f, top = 11f, right = 154f, bottom = 153f)

private const val LEFT = 34f
private const val RIGHT = 124f
private const val MIDDLE = 75f

/** How wide the round side looks, seen from the front. */
private const val SIDE = 0.42f

/** Half the height of the roll with 0 to 5 full points. With 0 only the tube is left. */
private val radii = listOf(13f, 24f, 33f, 42f, 51f, 60f)
private const val RING = 3f
private const val HOLE_WIDTH = 3.5f
private const val HOLE_HEIGHT = 9f

private const val SHEET_WIDTH = 50f
private const val SHEET_LENGTH = 16f
private const val TOOTH_WIDTH = 10f
private const val TOOTH_HEIGHT = 6f
private const val TEAR = 2.5f
private const val DASH = 5f
private const val DASH_GAP = 4f
private const val FOLD_TOP = 92f
private const val FOLD_BOTTOM = 128f

/**
 * The roll at this [rating], from the front: a ring for every full point, and half a sheet for a half one. Behind it is
 * the pale shape of a full roll. [modifier] sets its width or height. It has no label: its number stands beside it.
 */
@Composable
internal fun PaperRoll(
    rating: Rating,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    Canvas(modifier.aspectRatio(WithFullRoll.width / WithFullRoll.height)) {
        showing(WithFullRoll) {
            drawBody(radii.last(), colors.fullRoll, colors.fullRoll)
            drawRoll(rating, colors)
        }
    }
}

/** How far half a point of paper hangs, and how much hangs from a full roll that was pulled. */
private const val PAPER_PER_HALF_POINT = 13f
private const val PAPER_BELOW_A_FULL_ROLL = 45f
private const val PAPER_WIDTH = 90f
private const val NOT_RATED = 0.55f
private const val TORN_SHEET_LENGTH = 20f

/** Two short lines at the end of the paper, so far above it. */
private val gripLines = listOf(16f, 10f)
private const val GRIP_WIDTH = 26f

/**
 * The roll of the entry form, in its holder: the paper that hangs from it gets longer as the rating goes down, and
 * follows the finger by [pulled]. Without a rating it is a full roll in a paler colour (AC-17). It is 170 wide and 260
 * high in the units of the mockups.
 */
@Composable
internal fun HangingRoll(
    rating: Rating?,
    pulled: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    val shown = rating ?: Rating.FULL
    Canvas(modifier.alpha(if (rating == null) NOT_RATED else 1f)) {
        val unit = size.width / WithFullRoll.width
        scale(unit, Offset.Zero) {
            drawBody(radii.last(), colors.fullRoll, colors.fullRoll)
            box(colors.holder, Offset(0f, 69f), Size(170f, 12f), radius = 6f)
            box(colors.holder, Offset(0f, 49f), Size(12f, 52f), radius = 5f)
            drawRoll(shown, colors, halfSheet = false)
            box(colors.holder, Offset(124f, 69f), Size(46f, 12f), radius = 6f)
            box(colors.holder, Offset(158f, 49f), Size(12f, 52f), radius = 5f)
            val used = Rating.FULL.halfPoints - shown.halfPoints
            val follows = (pulled.toPx() / unit).coerceAtLeast(0f)
            if (used > 0 || follows > 0f) {
                drawHangingPaper(shown, PAPER_BELOW_A_FULL_ROLL + used * PAPER_PER_HALF_POINT + follows, colors)
            }
        }
    }
}

private fun DrawScope.drawHangingPaper(
    rating: Rating,
    length: Float,
    colors: BathroomColors,
) {
    val left = LEFT - radii[rating.halfPoints / 2] * SIDE
    val bottom = MIDDLE + length
    box(colors.paper, Offset(left, MIDDLE), Size(PAPER_WIDTH, length))
    drawLine(
        colors.tearLine,
        Offset(left, bottom - TEAR),
        Offset(left + PAPER_WIDTH, bottom - TEAR),
        TEAR,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH, DASH_GAP)),
    )
    // Where a finger takes hold.
    gripLines.forEach { up ->
        val start = Offset(left + (PAPER_WIDTH - GRIP_WIDTH) / 2, bottom - up)
        drawLine(colors.rollRing, start, start + Offset(GRIP_WIDTH, 0f), RING, StrokeCap.Round)
    }
    if (rating.halfPoints % 2 == 1) {
        val halfSheet =
            Path().apply {
                moveTo(left, bottom)
                relativeLineTo(SHEET_WIDTH, 0f)
                relativeLineTo(0f, TORN_SHEET_LENGTH)
                tearOff(SHEET_WIDTH, TOOTH_WIDTH, TOOTH_HEIGHT)
                close()
            }
        drawPath(halfSheet, colors.paper)
    }
}

/** A small roll for a list, on a tile, because white paper doesn't show on a white row. */
@Composable
internal fun RollTile(
    rating: Rating,
    modifier: Modifier = Modifier,
    width: Dp = 70.dp,
) {
    val colors = bathroomColors
    Box(
        modifier
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Canvas(Modifier.width(width).aspectRatio(InTile.width / InTile.height)) {
            showing(InTile) { drawRoll(rating, colors) }
        }
    }
}

private fun DrawScope.showing(
    part: Rect,
    draw: DrawScope.() -> Unit,
) {
    val unit = size.width / part.width
    withTransform({
        scale(unit, unit, Offset.Zero)
        translate(-part.left, -part.top)
    }) { draw() }
}

private fun DrawScope.drawRoll(
    rating: Rating,
    colors: BathroomColors,
    halfSheet: Boolean = true,
) {
    val points = rating.halfPoints / 2
    val radius = radii[points]
    val left = LEFT - radius * SIDE
    if (points == 0) {
        drawBody(radius, colors.tube, colors.tube)
    } else {
        drawBody(radius, colors.paper, colors.paper)
    }
    if (halfSheet && rating.halfPoints % 2 == 1) drawHalfSheet(left, bottom = MIDDLE + radius, colors)
    if (rating == Rating.FULL) drawFold(left, colors.rollFold)
    if (points > 0) drawSide(radius, colors.rollSide)
    for (point in 1..points) drawSide(radii[point] - RING / 2, colors.rollRing, Stroke(RING))
    drawSide(radii.first(), colors.tube)
    drawOval(
        colors.tubeHole,
        Offset(RIGHT - HOLE_WIDTH, MIDDLE - HOLE_HEIGHT),
        Size(2 * HOLE_WIDTH, 2 * HOLE_HEIGHT),
    )
}

private fun DrawScope.drawBody(
    radius: Float,
    color: Color,
    sideColor: Color,
) {
    val side = Size(2 * radius * SIDE, 2 * radius)
    drawOval(color, Offset(LEFT - radius * SIDE, MIDDLE - radius), side)
    drawRect(color, Offset(LEFT, MIDDLE - radius), Size(RIGHT - LEFT, 2 * radius))
    drawSide(radius, sideColor)
}

private fun DrawScope.drawSide(
    radius: Float,
    color: Color,
    style: DrawStyle = Fill,
) = drawOval(
    color,
    Offset(RIGHT - radius * SIDE, MIDDLE - radius),
    Size(2 * radius * SIDE, 2 * radius),
    style = style,
)

private fun DrawScope.drawHalfSheet(
    left: Float,
    bottom: Float,
    colors: BathroomColors,
) {
    val sheet =
        Path().apply {
            moveTo(left, MIDDLE)
            relativeLineTo(SHEET_WIDTH, 0f)
            lineTo(left + SHEET_WIDTH, bottom + SHEET_LENGTH)
            tearOff(SHEET_WIDTH, TOOTH_WIDTH, TOOTH_HEIGHT)
            close()
        }
    drawPath(sheet, colors.paper)
    drawLine(
        colors.rollRing,
        Offset(left + 2, bottom - 2),
        Offset(left + SHEET_WIDTH, bottom - 2),
        TEAR,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH, DASH_GAP)),
    )
}

/** Draws the torn edge of paper to the left: teeth that are [toothWidth] from tip to notch, for [width] in all. */
internal fun Path.tearOff(
    width: Float,
    toothWidth: Float,
    toothHeight: Float,
) = repeat((width / toothWidth).roundToInt()) { tooth ->
    relativeLineTo(-toothWidth, if (tooth % 2 == 0) toothHeight else -toothHeight)
}

/** The end of a new roll is folded to a point, like in a hotel. */
private fun DrawScope.drawFold(
    left: Float,
    color: Color,
) {
    val width = RIGHT - LEFT
    val fold =
        Path().apply {
            moveTo(left, FOLD_TOP)
            lineTo(left, FOLD_BOTTOM)
            lineTo(left + width / 2, FOLD_BOTTOM)
            close()
            moveTo(left + width, FOLD_TOP)
            lineTo(left + width, FOLD_BOTTOM)
            lineTo(left + width / 2, FOLD_BOTTOM)
            close()
        }
    drawPath(fold, color)
}
