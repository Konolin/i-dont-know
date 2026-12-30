// The measures of the room, from docs/design/bathroom/screens/room.html.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

// The room is 390 wide and 640 high: the mockup without its top bar.
internal val BathroomWidth = 390.dp
internal val BathroomHeight = 640.dp

/** Where the tiles and the floor begin, from the top of the room. */
private const val TILES_TOP = 244f
private const val FLOOR_TOP = 606f

/** How far the wall, the tiles and the floor go on beside and below the room, so that a larger screen has no gap. */
private const val BEYOND = 1000f

private const val TILE = 46f
private const val FIRST_COLUMN = 23f
private const val FIRST_GAP = 12f

/**
 * The room at [scale] of the mockup: the tiles, the floor, the mirror, the shelf, the towel, the toilet and the spare
 * rolls. The
 * painted wall above the tiles is whatever this is drawn on.
 */
@Composable
internal fun BathroomDrawing(
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    Canvas(modifier) {
        scale(scale * 1.dp.toPx(), Offset.Zero) {
            drawWallAndFloor(colors)
            drawMirror(colors)
            box(colors.shelf, Offset(186f, 66f), Size(180f, 10f), radius = 3f)
            listOf(200f, 346f).forEach { x -> box(colors.shelf, Offset(x, 76f), Size(6f, 16f)) }
            box(colors.holder, Offset(288f, 378f), Size(88f, 8f), radius = 4f)
            box(colors.towel, Offset(300f, 378f), Size(64f, 96f))
            box(colors.paper, Offset(300f, 452f), Size(64f, 8f))
            translate(left = 8f, top = 302f) { scale(1.7f, Offset.Zero) { drawToilet(colors) } }
            listOf(Offset(308f, 600f), Offset(353f, 600f), Offset(330.5f, 561f)).forEach { drawSpareRoll(it, colors) }
        }
    }
}

/** The floor behind what stands below the room, so that it goes on. */
internal fun Modifier.floorBoards(colors: BathroomColors) =
    drawBehind {
        drawRect(colors.floor)
        listOf(FIRST_GAP, FIRST_GAP + TILE).forEach { gap ->
            val y = gap.dp.toPx()
            drawLine(colors.floorGap, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
        }
    }

private fun DrawScope.drawWallAndFloor(colors: BathroomColors) {
    box(colors.tile, Offset(-BEYOND, TILES_TOP), Size(2 * BEYOND, FLOOR_TOP - TILES_TOP))
    generateSequence(TILES_TOP + TILE) { it + TILE }.takeWhile { it < FLOOR_TOP }.forEach { y ->
        drawLine(colors.grout, Offset(-BEYOND, y), Offset(BEYOND, y), 2f)
    }
    generateSequence(FIRST_COLUMN - TILE * 10) { it + TILE }.takeWhile { it < BEYOND }.forEach { x ->
        drawLine(colors.grout, Offset(x, TILES_TOP), Offset(x, FLOOR_TOP), 2f)
    }
    box(colors.tileEdge, Offset(-BEYOND, TILES_TOP - 6), Size(2 * BEYOND, 8f))
    box(colors.floor, Offset(-BEYOND, FLOOR_TOP), Size(2 * BEYOND, BEYOND))
    listOf(652f, 700f).forEach { y -> drawLine(colors.floorGap, Offset(-BEYOND, y), Offset(BEYOND, y), 2f) }
}

private fun DrawScope.drawMirror(colors: BathroomColors) {
    box(colors.holder, Offset(22f, 6f), Size(132f, 150f), radius = 16f)
    box(colors.mirrorGlass, Offset(30f, 14f), Size(116f, 134f), radius = 10f)
    val shine =
        Path().apply {
            moveTo(30f, 24f)
            quadraticTo(30f, 14f, 40f, 14f)
            lineTo(136f, 14f)
            quadraticTo(146f, 14f, 146f, 24f)
            lineTo(146f, 36f)
            quadraticTo(126f, 48f, 106f, 40f)
            quadraticTo(84f, 34f, 68f, 44f)
            quadraticTo(50f, 52f, 30f, 38f)
            close()
        }
    drawPath(shine, colors.mirrorShine)
    drawMirrorDoodle(colors.paper)
}

/** A few bars and a duck, written on the steam. */
private fun DrawScope.drawMirrorDoodle(color: Color) {
    val pen = Stroke(4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val doodle =
        Path().apply {
            listOf(52f to 60f, 66f to 46f, 80f to 54f).forEach { (x, top) ->
                moveTo(x, 76f)
                lineTo(x, top)
            }
            moveTo(98f, 60f)
            cubicTo(94f, 76f, 126f, 80f, 128f, 62f)
            cubicTo(128f, 56f, 124f, 54f, 121f, 52f)
            cubicTo(128f, 40f, 104f, 36f, 108f, 48f)
            cubicTo(106f, 56f, 102f, 58f, 98f, 60f)
            close()
            moveTo(125f, 43f)
            lineTo(132f, 46f)
            lineTo(124f, 49f)
        }
    drawPath(doodle, color, style = pen)
}

private fun DrawScope.drawSpareRoll(
    center: Offset,
    colors: BathroomColors,
) {
    drawCircle(colors.paper, 22f, center)
    drawCircle(colors.tube, 9f, center)
    drawCircle(colors.tubeHole, 6f, center)
}
