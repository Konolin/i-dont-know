// The measures of the drawing and the rays, from docs/design/bathroom/screens/found-trophy.html.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.found

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.konolin.idontknow.addons.boweltracker.domain.NewTrophies
import com.konolin.idontknow.addons.boweltracker.domain.Rarity
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_number
import com.konolin.idontknow.addons.boweltracker.ui.drawing.BathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TrophyDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.foundText
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** One turn of the rays takes this long. */
private const val TURN_MILLIS = 90_000
private const val RAYS = 16
private const val RAY_DEGREES = 360f / RAYS / 2
private const val RAY_LIGHT = 0.06f

private val MaxTextWidth = 480.dp
private val ButtonHeight = 56.dp
private val ArtWidth = 256.dp
private val ArtHeight = 292.dp

/** What a new entry brought (AC-74). */
@Composable
internal fun FoundScreen(
    found: NewTrophies,
    onDone: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.colorScheme
    Scaffold(containerColor = colors.primary, contentColor = colors.onPrimary) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val height = maxHeight
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier =
                        Modifier
                            .widthIn(max = MaxTextWidth)
                            .fillMaxWidth()
                            .heightIn(min = height)
                            .padding(spacing.screen),
                ) {
                    Text(
                        stringResource(Res.string.bowel_found_number, found.number),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center,
                        // Above the rays, which go on behind the whole screen.
                        modifier = Modifier.padding(top = spacing.section).zIndex(1f),
                    )
                    Art(found.best)
                    What(found)
                    Button(
                        onClick = onDone,
                        shape = MaterialTheme.shapes.large,
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = colors.onPrimary,
                                contentColor = colors.primary,
                            ),
                        modifier =
                            Modifier.padding(top = spacing.screen).fillMaxWidth().heightIn(min = ButtonHeight),
                    ) {
                        Text(
                            stringResource(Res.string.bowel_found_done),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/** The trophy on a wooden stand, in front of a circle of its rarity and slow rays. */
@Composable
private fun Art(trophy: Trophy) {
    val colors = bathroomColors
    val ray = MaterialTheme.colorScheme.onPrimary.copy(alpha = RAY_LIGHT)
    // It stands still where the phone is set to reduce motion.
    val turn by
        rememberInfiniteTransition()
            .animateFloat(0f, 360f, infiniteRepeatable(tween(TURN_MILLIS, easing = LinearEasing)))
    Box(Modifier.size(ArtWidth, ArtHeight).drawBehind { rays(ray, turn) }) {
        Box(Modifier.size(ArtWidth).background(colors.rarity(trophy.rarity), CircleShape))
        TrophyDrawing(trophy, found = true, Modifier.offset(38.dp, 70.dp).width(180.dp))
        Box(Modifier.offset(28.dp, 250.dp).size(200.dp, 26.dp).background(colors.shelf))
        Box(Modifier.offset(8.dp, 276.dp).size(240.dp, 16.dp).background(colors.tubeHole))
    }
}

/** From the middle of the circle to beyond the screen. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.rays(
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

@Composable
private fun What(found: NewTrophies) {
    val spacing = MaterialTheme.spacing
    val colors = bathroomColors
    val rarity = found.best.rarity
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.small),
        modifier = Modifier.padding(top = spacing.section).zIndex(1f),
    ) {
        Text(
            stringResource(rarity.nameText),
            color = if (rarity == Rarity.LEGENDARY) colors.onLegendary else colors.onRarity,
            style = MaterialTheme.typography.labelLarge,
            modifier =
                Modifier
                    .background(colors.rarity(rarity), MaterialTheme.shapes.small)
                    .padding(horizontal = spacing.small, vertical = spacing.tiny),
        )
        Text(
            stringResource(found.best.nameText),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(found.best.foundText),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (found.others.isNotEmpty()) {
            val names = found.others.map { stringResource(it.nameText) }.joinToString()
            Text(
                stringResource(Res.string.bowel_found_more, names),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = spacing.small),
            )
        }
    }
}

private fun BathroomColors.rarity(rarity: Rarity) = rarities[rarity.ordinal]
