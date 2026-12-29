// This file is the one place that names the hex values.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.core.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.konolin.idontknow.core.addonapi.RoomColor

// Every colour comes from docs/design/direction.md, where its contrast was checked. Change it there first.

/** One room colour: [tint] fills the room and the header of its screens, [accent] colours buttons and marks. */
private class Tone(
    val tint: Color,
    val accent: Color,
)

/** What the light or the dark theme shares between all rooms. */
private class Shared(
    val paper: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val onAccent: Color,
)

private val light =
    Shared(
        paper = Color(0xFFF4F1EA),
        surface = Color(0xFFFFFFFF),
        ink = Color(0xFF24303A),
        muted = Color(0xFF55626C),
        onAccent = Color(0xFFFFFFFF),
    )

private val dark =
    Shared(
        paper = Color(0xFF141A20),
        surface = Color(0xFF1E262E),
        ink = Color(0xFFE9E6DE),
        muted = Color(0xFFA7B2BC),
        onAccent = Color(0xFF141A20),
    )

private fun RoomColor.light(): Tone =
    when (this) {
        RoomColor.SLATE -> Tone(tint = Color(0xFFE4E9ED), accent = Color(0xFF3D5468))
        RoomColor.TEAL -> Tone(tint = Color(0xFFD3E6E6), accent = Color(0xFF2F6B6E))
        RoomColor.LILAC -> Tone(tint = Color(0xFFE3DDEF), accent = Color(0xFF5C4A85))
        RoomColor.AMBER -> Tone(tint = Color(0xFFF6E3BC), accent = Color(0xFF805209))
        RoomColor.SAGE -> Tone(tint = Color(0xFFD9E5CC), accent = Color(0xFF3F6336))
        RoomColor.CLAY -> Tone(tint = Color(0xFFF1D9D2), accent = Color(0xFF99432F))
        RoomColor.SKY -> Tone(tint = Color(0xFFDCE3F0), accent = Color(0xFF3A5488))
    }

private fun RoomColor.dark(): Tone =
    when (this) {
        RoomColor.SLATE -> Tone(tint = Color(0xFF25313C), accent = Color(0xFFA9C3DA))
        RoomColor.TEAL -> Tone(tint = Color(0xFF1E3B3D), accent = Color(0xFF8FCFD1))
        RoomColor.LILAC -> Tone(tint = Color(0xFF2E2843), accent = Color(0xFFC3B2EC))
        RoomColor.AMBER -> Tone(tint = Color(0xFF3F3117), accent = Color(0xFFEBC374))
        RoomColor.SAGE -> Tone(tint = Color(0xFF263420), accent = Color(0xFFB2D19F))
        RoomColor.CLAY -> Tone(tint = Color(0xFF402822), accent = Color(0xFFEDAA98))
        RoomColor.SKY -> Tone(tint = Color(0xFF222E47), accent = Color(0xFFAFC2EE))
    }

/** The Material colours for a room. Every role a component may use is set, so Material's own purple never shows. */
internal fun roomColorScheme(
    room: RoomColor,
    isDark: Boolean,
): ColorScheme {
    val shared = if (isDark) dark else light
    val other = if (isDark) light else dark
    val tone = if (isDark) room.dark() else room.light()
    val otherTone = if (isDark) room.light() else room.dark()
    // Something that failed is shown in clay, the one warm red of the palette.
    val error = if (isDark) RoomColor.CLAY.dark() else RoomColor.CLAY.light()
    return (if (isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = tone.accent,
        onPrimary = shared.onAccent,
        primaryContainer = tone.tint,
        onPrimaryContainer = shared.ink,
        inversePrimary = otherTone.accent,
        secondary = tone.accent,
        onSecondary = shared.onAccent,
        secondaryContainer = tone.tint,
        onSecondaryContainer = shared.ink,
        tertiary = tone.accent,
        onTertiary = shared.onAccent,
        tertiaryContainer = tone.tint,
        onTertiaryContainer = shared.ink,
        background = shared.paper,
        onBackground = shared.ink,
        surface = shared.paper,
        onSurface = shared.ink,
        surfaceVariant = tone.tint,
        onSurfaceVariant = shared.muted,
        surfaceTint = tone.accent,
        inverseSurface = other.surface,
        inverseOnSurface = other.ink,
        error = error.accent,
        onError = shared.onAccent,
        errorContainer = error.tint,
        onErrorContainer = shared.ink,
        outline = shared.muted,
        outlineVariant = shared.muted,
        surfaceBright = shared.surface,
        surfaceDim = shared.paper,
        surfaceContainerLowest = shared.surface,
        surfaceContainerLow = shared.surface,
        surfaceContainer = shared.surface,
        surfaceContainerHigh = shared.surface,
        surfaceContainerHighest = shared.surface,
    )
}
