package com.konolin.idontknow.core.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.konolin.idontknow.core.addonapi.RoomColor
import kotlin.test.Test
import kotlin.test.assertTrue

/** The contrasts that `docs/design/direction.md` promises, at least 4.5 to 1 (WCAG AA). */
class ColorsTest {
    @Test
    fun `text can be read on every background of every room in light and dark`() =
        everyScheme { scheme ->
            assertReadable(scheme.onPrimaryContainer, on = scheme.primaryContainer)
            assertReadable(scheme.onBackground, on = scheme.background)
            assertReadable(scheme.onSurface, on = scheme.surfaceContainer)
            assertReadable(scheme.onSurfaceVariant, on = scheme.background)
            assertReadable(scheme.onSurfaceVariant, on = scheme.surfaceContainer)
            assertReadable(scheme.inverseOnSurface, on = scheme.inverseSurface)
            assertReadable(scheme.error, on = scheme.background)
            assertReadable(scheme.error, on = scheme.surfaceContainer)
        }

    @Test
    fun `the accent can be read on every background and text on the accent`() =
        everyScheme { scheme ->
            assertReadable(scheme.primary, on = scheme.background)
            assertReadable(scheme.primary, on = scheme.surfaceContainer)
            assertReadable(scheme.primary, on = scheme.primaryContainer)
            assertReadable(scheme.onPrimary, on = scheme.primary)
            assertReadable(scheme.inversePrimary, on = scheme.inverseSurface)
        }

    private fun everyScheme(check: (ColorScheme) -> Unit) =
        RoomColor.entries.forEach { room ->
            listOf(false, true).forEach { isDark -> check(roomColorScheme(room, isDark)) }
        }

    private fun assertReadable(
        text: Color,
        on: Color,
    ) {
        val (dark, light) = listOf(text.luminance(), on.luminance()).sorted()
        val contrast = (light + 0.05f) / (dark + 0.05f)
        assertTrue(contrast >= 4.5f, "$text on $on is only $contrast to 1")
    }
}
