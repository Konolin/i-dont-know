// Coordinates are those of the hall in the mockup (docs/design/hall/screens/hall.html), where one unit is one dp.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale

/** The height of the panelling with the floor below it. */
private const val LOWER_WALL = 382f

/**
 * The panelled wall and the wooden floor, standing on the lower edge. What is above them is left to the screen, which
 * has the colour of the room. On a wide screen the panels go on to both sides.
 */
@Composable
internal fun HallWall(modifier: Modifier = Modifier) {
    val colors = hallColors
    Canvas(modifier) {
        scale(density, pivot = Offset.Zero) {
            // The drawing scope is in pixels; one unit of the mockup is one dp.
            wall(colors, top = size.height / density - LOWER_WALL, width = size.width / density)
        }
    }
}

private fun DrawScope.wall(
    colors: HallColors,
    top: Float,
    width: Float,
) {
    box(colors.panel, 0f, top, width, 244f)
    // The panels of the mockup stand 96 apart, the middle one in the middle of its 390.
    var left = (width - 390f) / 2f - 62f
    while (left > 0f) left -= 96f
    while (left < width) {
        drawRoundRect(colors.panelLine, Offset(left, top + 34f), Size(78f, 176f), CornerRadius(4f), Stroke(3f))
        left += 96f
    }
    box(colors.white, 0f, top, width, 9f)
    box(colors.white, 0f, top + 230f, width, 14f)
    box(colors.floor, 0f, top + 244f, width, 138f)
    listOf(290f, 338f).forEach { y ->
        drawLine(colors.floorLine, Offset(0f, top + y), Offset(width, top + y), strokeWidth = 2f)
    }
}

/** The board that the keys of the lists hang from. */
@Composable
internal fun KeyRack(modifier: Modifier = Modifier) {
    val colors = hallColors
    Drawing(200f, 22f, modifier) { box(colors.wood, 0f, 0f, 200f, 22f, corner = 5f) }
}

/** The wall clock of the hall. With [hour] and [minute] it shows that time; without them it has no hands. */
@Composable
internal fun HallClock(
    hour: Int?,
    minute: Int?,
    label: String?,
    modifier: Modifier = Modifier,
) {
    val colors = hallColors
    Drawing(100f, 100f, modifier, label) {
        val middle = Offset(50f, 50f)
        drawCircle(colors.wood, radius = 50f, center = middle)
        drawCircle(colors.white, radius = 43f, center = middle)
        repeat(12) { index ->
            rotate(index * 30f, pivot = middle) {
                drawLine(colors.mark, Offset(50f, 9f), Offset(50f, 15f), strokeWidth = if (index % 3 == 0) 3f else 2f)
            }
        }
        if (hour != null && minute != null) {
            rotate(minute * 6f, pivot = middle) {
                drawPath(path("M50 50V20"), colors.ink, style = line(4f))
            }
            rotate((hour % 12 + minute / 60f) * 30f, pivot = middle) {
                drawPath(path("M50 50V31"), colors.ink, style = line(5f))
            }
        }
        drawCircle(colors.red, radius = 4f, center = middle)
    }
}

/** The frame that holds the latest stamps. The stamps are laid on top of it. */
@Composable
internal fun StampFrame(modifier: Modifier = Modifier) {
    val colors = hallColors
    Drawing(152f, 128f, modifier) {
        box(colors.wood, 0f, 0f, 152f, 128f, corner = 4f)
        box(colors.cream, 8f, 8f, 136f, 112f)
    }
}

/** The front door, with a window into the garden. The sign that starts a check hangs on it. */
@Composable
internal fun FrontDoor(modifier: Modifier = Modifier) {
    val colors = hallColors
    val hills = remember { path("M32 112q34 -22 70 -6t60 -8V140H32z") }
    val tree = remember { path("M52 120V98M52 100c-10 0 -12 -14 0 -22c12 8 10 22 0 22z") }
    val bars = remember { path("M97 28V140M32 84H162") }
    Drawing(194f, 416f, modifier) {
        box(colors.white, 0f, 0f, 194f, 416f, corner = 4f)
        box(colors.door, 12f, 12f, 170f, 404f)
        box(colors.sky, 32f, 28f, 130f, 112f, corner = 6f)
        drawCircle(colors.gold, radius = 12f, center = Offset(130f, 56f))
        drawPath(hills, colors.hill)
        drawPath(tree, colors.tree)
        drawPath(tree, colors.tree, style = Stroke(3f))
        drawPath(bars, colors.doorShade, style = Stroke(7f))
        box(colors.doorShade, 32f, 322f, 130f, 70f, corner = 4f)
        drawCircle(colors.gold, radius = 9f, center = Offset(28f, 180f))
        drawCircle(colors.gold, radius = 6f, center = Offset(28f, 154f))
        drawLine(colors.ink, Offset(28f, 151f), Offset(28f, 157f), strokeWidth = 2.5f)
    }
}

/** The nail and the two strings that the sign on the door hangs from. */
@Composable
internal fun SignStrings(modifier: Modifier = Modifier) {
    val colors = hallColors
    val strings = remember { path("M75 6L14 50M75 6L136 50") }
    Drawing(150f, 60f, modifier) {
        drawPath(strings, colors.cream, style = Stroke(3f))
        drawCircle(colors.gold, radius = 5f, center = Offset(75f, 6f))
    }
}

/** The table by the door, with what to take on it. */
@Composable
internal fun HallTable(modifier: Modifier = Modifier) {
    val colors = hallColors
    Drawing(166f, 128f, modifier) {
        box(colors.lightWood, 8f, 12f, 150f, 56f)
        box(colors.wood, 12f, 68f, 12f, 60f)
        box(colors.wood, 142f, 68f, 12f, 60f)
        box(colors.wood, 0f, 0f, 166f, 12f, corner = 3f)
    }
}
