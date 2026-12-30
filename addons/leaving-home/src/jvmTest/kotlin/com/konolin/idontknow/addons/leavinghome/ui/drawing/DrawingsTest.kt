package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.FISH_PICTURE
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.domain.WINDOWS
import com.konolin.idontknow.core.ui.AppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

private const val DRAWING = "drawing"

/** Draws the pictures and reads them back, because a picture file that draws nothing is still a file. */
@OptIn(ExperimentalTestApi::class)
class DrawingsTest {
    @Test
    fun `every thing of the collection and the fish has a picture`() {
        assertEquals(ReadyThing.entries.map { it.code }.toSet() + FISH_PICTURE, thingPictures.keys)
    }

    @Test
    fun `every stamp of the day has a picture`() {
        assertEquals(Stamp.entries.toSet(), stampArt.keys)
    }

    @Test
    fun `every thing has its own picture, which changes once a thing with a state is ticked`() =
        runComposeUiTest {
            var shown by mutableStateOf(thingPictures.keys.first() to false)
            setContent {
                AppTheme {
                    ThingImage(shown.first, shown.second, DRAWING, Modifier.size(64.dp))
                }
            }
            // As they are drawn: before the tick and after it.
            val drawn =
                thingPictures.keys.associateWith { code ->
                    listOf(false, true).map { ready ->
                        shown = code to ready
                        pixels().also { assertNotEquals(1, it.toSet().size, "$code, ready $ready, is blank") }
                    }
                }
            // Of the things to take, only the keys have a second picture.
            val lookTheSame = ReadyThing.entries.filter { it.check == null && it != ReadyThing.KEYS }.map { it.code }
            assertEquals(lookTheSame.toSet(), drawn.filterValues { it[0] == it[1] }.keys)
            assertEquals(
                drawn.size,
                drawn.values
                    .map { it[0] }
                    .toSet()
                    .size,
            )
        }

    @Test
    fun `every stamp draws its own picture on the paper`() =
        runComposeUiTest {
            var shown by mutableStateOf<Stamp?>(null)
            setContent {
                AppTheme { StampImage(shown, DRAWING) }
            }
            val drawn =
                (listOf(null) + Stamp.entries).map {
                    shown = it
                    pixels()
                }
            // The empty paper and the 24 stamps all look different.
            assertEquals(Stamp.entries.size + 1, drawn.toSet().size)
        }

    @Test
    fun `a postmark prints its day and time over the stamp, the day in capitals`() =
        runComposeUiTest {
            var postmark by mutableStateOf<PostmarkText?>(null)
            setContent {
                AppTheme { StampImage(Stamp.HERON, DRAWING, Modifier.width(238.dp), postmark) }
            }

            fun drawn(
                day: String,
                time: String,
            ): List<Int> {
                postmark = PostmarkText(day, time)
                return pixels()
            }
            val bare = pixels()
            val marked = drawn("29 Dec", "14:03")
            assertNotEquals(bare, marked)
            assertNotEquals(marked, drawn("30 Dec", "14:03"))
            assertNotEquals(marked, drawn("29 Dec", "08:15"))
            // The same ink whichever way the day is written.
            assertEquals(marked, drawn("29 DEC", "14:03"))
        }

    @Test
    fun `the thermostat is drawn with its temperature on the dial`() =
        runComposeUiTest {
            var temperature by mutableStateOf<Int?>(null)
            setContent {
                AppTheme {
                    ThingImage(ReadyThing.THERMOSTAT.code, true, DRAWING, Modifier.size(64.dp), temperature)
                }
            }
            val bare = pixels()
            temperature = 18
            val eighteen = pixels()
            temperature = 21
            assertNotEquals(bare, eighteen)
            assertNotEquals(eighteen, pixels())
        }

    @Test
    fun `the house front lights as many windows as it is told, from the left`() =
        runComposeUiTest {
            var lit by mutableStateOf(0)
            setContent {
                AppTheme { HouseFront(lit, DRAWING) }
            }
            val dark = windows()
            assertEquals(1, dark.toSet().size)
            (1..WINDOWS).forEach { count ->
                lit = count
                val now = windows()
                assertEquals(List(WINDOWS) { it < count }, now.indices.map { now[it] != dark[it] }, "$count lit")
            }
        }

    /** The glass of each window, at a point the bars don't cross. */
    private fun ComposeUiTest.windows(): List<Int> {
        val image = onNodeWithContentDescription(DRAWING).captureToImage().toPixelMap()
        val unit = image.width / 390f
        return List(WINDOWS) { image[((33 + it * 60) * unit).toInt(), (55 * unit).toInt()].hashCode() }
    }

    private fun ComposeUiTest.pixels(): List<Int> {
        waitForIdle()
        val image = onNodeWithContentDescription(DRAWING).captureToImage().toPixelMap()
        return image.buffer.toList()
    }
}
