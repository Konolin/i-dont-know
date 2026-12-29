// Coordinates are those of the drawing in the mockups (docs/design/hall), where one unit is one dp.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.konolin.idontknow.core.ui.HouseColors
import com.konolin.idontknow.core.ui.houseColors

/** How many windows the house front always has. */
internal const val WINDOWS = 5

/** The house front on top of the check: a roof, five windows of which the first [litWindows] are lit, and a door. */
@Composable
internal fun HouseFront(
    litWindows: Int,
    label: String?,
    modifier: Modifier = Modifier,
) {
    val house = MaterialTheme.houseColors
    val hall = hallColors
    val roof = remember { path("M22 0H368L384 28H6z") }
    // Two rows of tiles, each tile the lower half of an ellipse.
    val tiles = remember { path(tileRow(28, 6) + tileRow(30, 16)) }
    Drawing(390f, 104f, modifier, label) {
        drawPath(roof, house.roof)
        clipPath(roof) { drawPath(tiles, house.tile, style = Stroke(2f)) }
        box(house.roofTrim, 0f, 26f, 390f, 8f, corner = 4f)
        box(house.wall, 8f, 34f, 374f, 70f)
        repeat(WINDOWS) { index ->
            window(left = 23f + index * 60f, lit = index < litWindows, house, hall)
        }
        frontDoor(house, hall)
    }
}

private fun tileRow(
    start: Int,
    top: Int,
): String = (start..start + 320 step 16).joinToString("") { "M$it ${top}a8 7 0 0 0 16 0" }

private fun DrawScope.window(
    left: Float,
    lit: Boolean,
    house: HouseColors,
    hall: HallColors,
) {
    box(house.windowFrame, left, 44f, 50f, 45f, corner = 3f)
    box(if (lit) house.litWindow else hall.unlitWindow, left + 3f, 47f, 44f, 39f)
    drawLine(house.windowFrame, Offset(left + 25f, 47f), Offset(left + 25f, 86f), strokeWidth = 3f)
    drawLine(house.windowFrame, Offset(left + 3f, 65f), Offset(left + 47f, 65f), strokeWidth = 3f)
    box(house.wallShade, left - 3f, 87f, 56f, 5f, corner = 2f)
}

private fun DrawScope.frontDoor(
    house: HouseColors,
    hall: HallColors,
) {
    box(house.windowFrame, 326f, 42f, 38f, 62f)
    box(hall.door, 330f, 46f, 30f, 58f)
    box(hall.doorPane, 336f, 52f, 18f, 16f)
    drawCircle(hall.gold, radius = 2.5f, center = Offset(335f, 80f))
}
