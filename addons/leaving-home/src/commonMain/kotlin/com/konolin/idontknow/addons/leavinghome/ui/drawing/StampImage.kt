// Coordinates are those of the stamp in the mockups (docs/design/hall), 100 by 120.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_balloon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_bee
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_bicycle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_cactus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_cat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_edge
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_fox
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_hedgehog
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_heron
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_lemon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_lighthouse
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_moon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_mushroom
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_octopus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_owl
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_pear
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_penguin
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_rocket
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_sailboat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_snail
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_snowman
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_teapot
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_tent
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_whale
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** What stands on each stamp of the day. */
internal val stampArt: Map<Stamp, DrawableResource> =
    mapOf(
        Stamp.HERON to Res.drawable.leaving_stamp_heron,
        Stamp.TEAPOT to Res.drawable.leaving_stamp_teapot,
        Stamp.LIGHTHOUSE to Res.drawable.leaving_stamp_lighthouse,
        Stamp.SNAIL to Res.drawable.leaving_stamp_snail,
        Stamp.CACTUS to Res.drawable.leaving_stamp_cactus,
        Stamp.MOON to Res.drawable.leaving_stamp_moon,
        Stamp.SAILBOAT to Res.drawable.leaving_stamp_sailboat,
        Stamp.MUSHROOM to Res.drawable.leaving_stamp_mushroom,
        Stamp.PEAR to Res.drawable.leaving_stamp_pear,
        Stamp.WHALE to Res.drawable.leaving_stamp_whale,
        Stamp.BALLOON to Res.drawable.leaving_stamp_balloon,
        Stamp.FOX to Res.drawable.leaving_stamp_fox,
        Stamp.OWL to Res.drawable.leaving_stamp_owl,
        Stamp.PENGUIN to Res.drawable.leaving_stamp_penguin,
        Stamp.OCTOPUS to Res.drawable.leaving_stamp_octopus,
        Stamp.BEE to Res.drawable.leaving_stamp_bee,
        Stamp.HEDGEHOG to Res.drawable.leaving_stamp_hedgehog,
        Stamp.LEMON to Res.drawable.leaving_stamp_lemon,
        Stamp.TENT to Res.drawable.leaving_stamp_tent,
        Stamp.ROCKET to Res.drawable.leaving_stamp_rocket,
        Stamp.SNOWMAN to Res.drawable.leaving_stamp_snowman,
        Stamp.BICYCLE to Res.drawable.leaving_stamp_bicycle,
        Stamp.UMBRELLA to Res.drawable.leaving_stamp_umbrella,
        Stamp.CAT to Res.drawable.leaving_stamp_cat,
    )

/** The day and time of a stamp's postmark, written as AC-68 says. */
internal data class PostmarkText(
    val day: String,
    val time: String,
)

/**
 * A stamp on its paper, 100 by 120. Without [stamp] the paper is empty. [label] is what a screen reader says for it;
 * [postmark] is printed over its lower corner.
 */
@Composable
internal fun StampImage(
    stamp: Stamp?,
    label: String?,
    modifier: Modifier = Modifier,
    postmark: PostmarkText? = null,
) {
    val described = if (label == null) Modifier else Modifier.semantics { contentDescription = label }
    Box(modifier.width(100.dp).aspectRatio(100f / 120f).then(described), contentAlignment = Alignment.Center) {
        Image(painterResource(Res.drawable.leaving_stamp_edge), null, Modifier.fillMaxSize())
        // The picture is 80 by 96, in the middle of the paper.
        stamp?.let { Image(painterResource(stampArt.getValue(it)), null, Modifier.fillMaxSize(0.8f)) }
        postmark?.let { Postmark(it, Modifier.fillMaxSize()) }
    }
}

@Composable
private fun Postmark(
    text: PostmarkText,
    modifier: Modifier = Modifier,
) {
    val ink = hallColors.ink
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyLarge.copy(color = ink, fontWeight = FontWeight.Bold)
    val waves = remember { path("M18 -7q5 -4 10 0t10 0t10 0M18 0q5 -4 10 0t10 0t10 0M18 7q5 -4 10 0t10 0t10 0") }
    Canvas(modifier) {
        val unit = size.width / 100f
        translate(27f * unit, 97f * unit) {
            rotate(-8f, pivot = Offset.Zero) {
                scale(unit, pivot = Offset.Zero) {
                    val ring = Stroke(1.6f)
                    val faded = ink.copy(alpha = 0.8f)
                    drawCircle(faded, radius = 17f, center = Offset.Zero, style = ring)
                    drawCircle(faded, radius = 13.5f, center = Offset.Zero, style = ring)
                    drawPath(waves, faded, style = ring)
                }
                centred(measurer, text.day.uppercase(), style, size = 6.5f * unit, baseline = -1.5f * unit)
                centred(measurer, text.time, style, size = 7.5f * unit, baseline = 6.5f * unit)
            }
        }
    }
}

/** Text of [size] pixels, centred on the origin and standing on [baseline]; it follows the drawing, not the phone. */
private fun DrawScope.centred(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    size: Float,
    baseline: Float,
) {
    val layout = measurer.measure(text, style.copy(fontSize = size.toSp(), lineHeight = size.toSp()), density = this)
    drawText(layout, topLeft = Offset(-layout.size.width / 2f, baseline - layout.firstBaseline))
}
