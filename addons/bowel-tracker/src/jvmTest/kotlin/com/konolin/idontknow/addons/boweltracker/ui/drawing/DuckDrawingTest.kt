package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckMood
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// The body at one pixel to a unit, with room around it for what a duck wears.
private const val LEFT = 22
private const val TOP = 2
private const val RIGHT = 24
private const val BOTTOM = 8
private val Width = LEFT + DuckBody.width.toInt() + RIGHT
private val Height = TOP + DuckBody.height.toInt() + BOTTOM

/** The drawings are read from the app's resources and painted, so one that is broken or missing fails here. */
class DuckDrawingTest {
    @Test
    fun `AC-79 every duck has a drawing of its own`() {
        val pictures = Duck.entries.map { painted(it) }

        assertTrue(pictures.all { picture -> picture.any { it.alpha > 0f } })
        assertEquals(Duck.entries.size, pictures.distinct().size)
    }

    @Test
    fun `AC-70 the mood changes the eye, unless a duck has eyes of its own`() {
        // Those whose drawing in docs/design/bathroom/art has no group `eyes`.
        val ownEyes =
            listOf("VIP", "VETERAN", "FINAL_BOSS", "ZEN", "ZOMBIE", "MUMMY", "KNIGHT", "GHOST", "BURGLAR", "NIGHT_OWL")

        Duck.entries.forEach { duck ->
            val looks = DuckMood.entries.map { painted(duck, it) }.distinct()

            assertEquals(if (duck.name in ownEyes) 1 else DuckMood.entries.size, looks.size, duck.name)
        }
    }

    @Test
    fun `AC-78 a duck that is not unlocked is painted in one flat colour, whatever its mood`() {
        Duck.entries.forEach { duck ->
            val looks = DuckMood.entries.map { painted(duck, it, unlocked = false) }.distinct()
            val outline = looks.single().filter { it.alpha > 0f }

            // Black, thinner at the edges, and never more than the fifth of it that the outline has.
            assertTrue(outline.isNotEmpty(), duck.name)
            assertTrue(outline.all { it.red == 0f && it.green == 0f && it.blue == 0f && it.alpha < 0.22f }, duck.name)
        }
    }

    @Test
    fun `AC-79 the fur under the king's cape is not cut off`() {
        // The shared frame ends here. Only the king reaches further.
        val frameEnd = Width * (TOP + DuckBody.height.toInt() + 2)

        assertTrue(painted(Duck.KING).drop(frameEnd).any { it.alpha > 0f })
        assertTrue(painted(Duck.CLASSIC).drop(frameEnd).none { it.alpha > 0f })
    }

    private fun painted(
        duck: Duck,
        mood: DuckMood = DuckMood.CALM,
        unlocked: Boolean = true,
    ): List<Color> {
        val scene =
            ImageComposeScene(Width, Height, Density(1f)) {
                DuckDrawing(
                    duck,
                    Modifier.padding(LEFT.dp, TOP.dp, RIGHT.dp, BOTTOM.dp).fillMaxSize(),
                    mood = mood,
                    unlocked = unlocked,
                )
            }
        return try {
            // The drawing is loaded by the first pass and painted by the second.
            scene.render()
            val pixels = scene.render().toComposeImageBitmap().toPixelMap()
            List(Width * Height) { pixels[it % Width, it / Width] }
        } finally {
            scene.close()
        }
    }
}
