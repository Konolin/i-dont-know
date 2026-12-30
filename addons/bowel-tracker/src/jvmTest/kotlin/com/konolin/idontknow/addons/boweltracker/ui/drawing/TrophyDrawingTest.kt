package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val SIDE = 64

/** The drawings are read from the app's resources and painted, so one that is broken or missing fails here. */
class TrophyDrawingTest {
    @Test
    fun `AC-73 every trophy has a drawing of its own`() {
        val pictures = Trophy.entries.map { painted(it, found = true) }

        assertTrue(pictures.all { picture -> picture.any { it.alpha > 0f } })
        assertEquals(Trophy.entries.size, pictures.map { it.hashCode() }.distinct().size)
    }

    @Test
    fun `AC-66 a trophy that is not found is painted in one flat colour`() {
        Trophy.entries.forEach { trophy ->
            val outline = painted(trophy, found = false).filter { it.alpha > 0f }

            // Black, thinner at the edges, and never more than the fifth of it that the outline has.
            assertTrue(outline.isNotEmpty(), trophy.name)
            assertTrue(outline.all { it.red == 0f && it.green == 0f && it.blue == 0f && it.alpha < 0.22f }, trophy.name)
        }
    }

    private fun painted(
        trophy: Trophy,
        found: Boolean,
    ): List<Color> {
        val scene =
            ImageComposeScene(SIDE, SIDE, Density(1f)) { TrophyDrawing(trophy, found, Modifier.fillMaxSize()) }
        return try {
            // The drawing is loaded by the first pass and painted by the second.
            scene.render()
            val pixels = scene.render().toComposeImageBitmap().toPixelMap()
            List(SIDE * SIDE) { pixels[it % SIDE, it / SIDE] }
        } finally {
            scene.close()
        }
    }
}
