// The hex values of the hall. Like the ones in core/ui, they come from docs/design/direction.md, and what isn't in
// its table from the mockups in docs/design/hall.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** What the hall is painted with, besides the colours of the theme and of the house. Read them with [hallColors]. */
@Suppress("LongParameterList") // One for each colour of the drawings.
internal class HallColors(
    /** The panelling on the lower part of the wall. */
    val panel: Color,
    val panelLine: Color,
    /** The wooden floor. */
    val floor: Color,
    val floorLine: Color,
    /** The door, and the bar with the key at the bottom of a check. */
    val door: Color,
    /** The lower panel of the door and the bars of its window. */
    val doorShade: Color,
    /** What the key slides in. */
    val keyTrack: Color,
    /** A window of the house front that isn't lit. */
    val unlitWindow: Color,
    /** Frames, the skirting, the face of the clock. */
    val white: Color,
    /** The dashed key that stands for a new list. */
    val newKey: Color,
    /** The card the stamps lie on in their frame, and the strings of the sign on the door. */
    val cream: Color,
    /**
     * Behind the picture of a thing, and behind one that is chosen already. Light in the dark theme too, or a dark
     * picture is lost.
     */
    val tile: Color,
    val chosenTile: Color,
    /** The ring of the thermostat's dial. */
    val dialTrack: Color,
    /** The row of a ticked thing, and its picture's tile. */
    val tickedRow: Color,
    val tickedTile: Color,
    /** The row of a skipped thing, its picture's tile and its text. */
    val skippedRow: Color,
    val skippedTile: Color,
    val skippedText: Color,
    /** Behind the summary, where the hall stands in the dark. */
    val backdrop: Color,
) {
    // The same in light and dark.

    /** The key, the lock, a lit window and the circle of a skipped row. */
    val gold = Color(0xFFF4C86A)

    /** The mark in that circle, the hands of a clock and the numbers on a dial. */
    val ink = Color(0xFF24303A)
    val wood = Color(0xFF8A5A3B)
    val lightWood = Color(0xFFB58A64)
    val metal = Color(0xFF6D7C86)
    val red = Color(0xFFC4604E)

    /** The mark on the thermostat's dial. */
    val dialKnob = Color(0xFF4F7690)

    /** The first key on the rack, darker than the gold so that it shows on the wall. */
    val brass = Color(0xFFD9A93F)

    /** The marks of a clock. */
    val mark = Color(0xFF4B5862)

    /** What is seen through the window of the door. */
    val sky = Color(0xFFCFE0E6)
    val hill = Color(0xFF8FAE84)
    val tree = Color(0xFF6F9567)

    /** The small window in the door of the house front. */
    val doorPane = Color(0xFF9FB3C2)
}

private val light =
    HallColors(
        panel = Color(0xFFC6D6B4),
        panelLine = Color(0xFFB3C79E),
        floor = Color(0xFFC7A785),
        floorLine = Color(0xFFB99775),
        door = Color(0xFF4F7690),
        doorShade = Color(0xFF426479),
        keyTrack = Color(0xFF35536A),
        unlitWindow = Color(0xFF6C8294),
        white = Color(0xFFFFFFFF),
        newKey = Color(0xFF4B5862),
        cream = Color(0xFFF4F1EA),
        tile = Color(0xFFE6EEDC),
        chosenTile = Color(0xFFD3E0C5),
        dialTrack = Color(0xFFC9D3D8),
        tickedRow = Color(0xFFE6EEDC),
        tickedTile = Color(0xFFD3E0C5),
        skippedRow = Color(0xFFFBEBC4),
        skippedTile = Color(0xFFF4DBA0),
        skippedText = Color(0xFF6B4507),
        backdrop = Color(0xFF404B3D),
    )

private val dark =
    HallColors(
        panel = Color(0xFF2E3D27),
        panelLine = Color(0xFF3C4F33),
        floor = Color(0xFF7A6149),
        floorLine = Color(0xFF6B543E),
        door = Color(0xFF34566B),
        doorShade = Color(0xFF2A4656),
        keyTrack = Color(0xFF2A3B4A),
        unlitWindow = Color(0xFF3F5568),
        white = Color(0xFFDCE4E4),
        newKey = Color(0xFF9FB3C2),
        cream = Color(0xFFDCE4E4),
        tile = Color(0xFF94A889),
        chosenTile = Color(0xFF7F9573),
        dialTrack = Color(0xFF3F5568),
        tickedRow = Color(0xFF2E3D27),
        tickedTile = Color(0xFF3C4F33),
        skippedRow = Color(0xFF3F3117),
        skippedTile = Color(0xFF57441F),
        skippedText = Color(0xFFEBC374),
        backdrop = Color(0xFF1B2318),
    )

internal val hallColors: HallColors
    @Composable get() = if (isSystemInDarkTheme()) dark else light
