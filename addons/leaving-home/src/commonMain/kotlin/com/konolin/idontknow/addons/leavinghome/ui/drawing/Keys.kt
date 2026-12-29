// Coordinates are those of the drawings in the mockups (docs/design/hall), where one unit is one dp.
// The file is named after what it draws, not after the one type it needs for that.
@file:Suppress("MagicNumber", "MatchingDeclarationName")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate

/** A key on the rack: of the first kind, of the second, or the dashed one that stands for a new list. */
internal enum class RackKeyStyle { BRASS, RED, NEW }

/** A key hanging from the rack, 32 by 80. */
@Composable
internal fun RackKey(
    style: RackKeyStyle,
    modifier: Modifier = Modifier,
) {
    val colors = hallColors
    val blade = remember { path("M16 43v36M16 66h10M16 77h10") }
    val newBlade = remember { path("M16 44v34M16 68h9") }
    Drawing(32f, 80f, modifier) {
        drawLine(colors.metal, Offset(16f, 0f), Offset(16f, 14f), strokeWidth = 4f)
        if (style == RackKeyStyle.NEW) {
            val dashed = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)))
            drawCircle(colors.newKey, radius = 13f, center = Offset(16f, 30f), style = dashed)
            drawPath(newBlade, colors.newKey, style = dashed)
        } else {
            val color = if (style == RackKeyStyle.BRASS) colors.brass else colors.red
            drawCircle(color, radius = 11f, center = Offset(16f, 30f), style = Stroke(7f))
            drawPath(blade, color, style = Stroke(7f))
        }
    }
}

/** The key that is dragged into the lock to leave. */
@Composable
internal fun LeavingKey(modifier: Modifier = Modifier) {
    val colors = hallColors
    val blade = remember { path("M31 20H78M62 20v11M74 20v11") }
    Drawing(84f, 40f, modifier) {
        drawCircle(colors.gold, radius = 12f, center = Offset(17f, 20f), style = Stroke(8f))
        drawPath(blade, colors.gold, style = line(8f))
    }
}

/** The lock at the end of the key's way, its keyhole turned by [turn] degrees. */
@Composable
internal fun KeyLock(
    turn: Float,
    modifier: Modifier = Modifier,
) {
    val colors = hallColors
    val slot = remember { path("M23 22h6l3 16H20z") }
    Drawing(52f, 52f, modifier) {
        drawCircle(colors.gold, radius = 26f, center = Offset(26f, 26f))
        rotate(turn, pivot = Offset(26f, 26f)) {
            drawCircle(colors.ink, radius = 6f, center = Offset(26f, 21f))
            drawPath(slot, colors.ink)
        }
    }
}

/** Three arrows that show which way the key goes, each stronger than the one before. */
@Composable
internal fun SlideArrows(modifier: Modifier = Modifier) {
    val colors = hallColors
    val arrow = remember { path("M8 6l8 9l-8 9") }
    Drawing(52f, 30f, modifier) {
        listOf(0.35f, 0.65f, 1f).forEachIndexed { index, alpha ->
            translate(left = index * 16f) { drawPath(arrow, colors.gold.copy(alpha = alpha), style = line(4f)) }
        }
    }
}
