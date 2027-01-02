// The measures of the drawings and the rays, from docs/design/bathroom/screens/found-trophy.html and found-duck.html.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.found

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.Rarity
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.domain.trophy
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TrophyDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.rarity

/** One turn of the rays takes this long. */
private const val TURN_MILLIS = 90_000
private const val RAYS = 16
private const val RAY_DEGREES = 360f / RAYS / 2
private const val RAY_LIGHT = 0.06f

private val ArtWidth = 256.dp
private val ArtHeight = 292.dp
private val BathHeight = 296.dp
private val TubShape = RoundedCornerShape(bottomStart = 56.dp, bottomEnd = 56.dp)

/** The circle of a rarity and slow rays, with [content] on them. */
@Composable
private fun OnRays(
    rarity: Rarity,
    height: Dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = bathroomColors
    val ray = MaterialTheme.colorScheme.onPrimary.copy(alpha = RAY_LIGHT)
    // It stands still where the phone is set to reduce motion.
    val turn by
        rememberInfiniteTransition()
            .animateFloat(0f, 360f, infiniteRepeatable(tween(TURN_MILLIS, easing = LinearEasing)))
    Box(Modifier.size(ArtWidth, height).drawBehind { rays(ray, turn) }) {
        Box(Modifier.size(ArtWidth).background(colors.rarity(rarity), CircleShape))
        content()
    }
}

/** The new duck in a small bath. */
@Composable
internal fun DuckArt(duck: Duck) {
    val colors = bathroomColors
    OnRays(duck.rarity, BathHeight) {
        DuckDrawing(duck, Modifier.offset(25.dp, 8.dp).width(206.dp))
        Box(Modifier.offset(10.dp, 239.dp).size(236.dp, 57.dp).background(colors.tub, TubShape))
        Box(Modifier.offset((-2).dp, 221.dp).size(260.dp, 18.dp).background(colors.tubRim, CircleShape))
    }
}

/** The trophy on a wooden stand, with the [duck] that came with it beside it. */
@Composable
internal fun TrophyArt(
    trophy: Trophy,
    duck: Duck?,
) {
    val colors = bathroomColors
    OnRays(trophy.rarity, ArtHeight) {
        TrophyDrawing(trophy, found = true, Modifier.offset(38.dp, 70.dp).width(180.dp))
        Box(Modifier.offset(28.dp, 250.dp).size(200.dp, 26.dp).background(colors.shelf))
        Box(Modifier.offset(8.dp, 276.dp).size(240.dp, 16.dp).background(colors.tubeHole))
        if (duck != null) DuckDrawing(duck, Modifier.offset(185.dp, 170.dp).width(114.dp))
    }
}

/** From the middle of the circle to beyond the screen. */
private fun DrawScope.rays(
    color: Color,
    turn: Float,
) {
    val center = Offset(size.width / 2, size.width / 2)
    val radius = 700.dp.toPx()
    val around = Rect(center, radius)
    repeat(RAYS) {
        drawArc(color, turn + it * RAY_DEGREES * 2, RAY_DEGREES, useCenter = true, around.topLeft, around.size)
    }
}
