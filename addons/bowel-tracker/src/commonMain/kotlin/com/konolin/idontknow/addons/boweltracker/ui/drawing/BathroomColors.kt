// The hex values of the bathroom. Like the ones in core/ui, they come from docs/design/direction.md, and what isn't in
// its table from the mockups in docs/design/bathroom.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** What the bathroom is painted with, besides the colours of the theme. Read them with [bathroomColors]. */
@Suppress("LongParameterList") // One for each colour of the drawings.
internal class BathroomColors(
    /** The lower part of the wall, and what paper hangs in front of. */
    val tile: Color,
    /** Between the tiles. */
    val grout: Color,
    /** On top of the tiles. */
    val tileEdge: Color,
    val paper: Color,
    /** The roll that a long strip of paper comes from. */
    val paperRoll: Color,
    /** The side of a roll. */
    val rollSide: Color,
    /** The folded end of a full roll. */
    val rollFold: Color,
    /** One for each point, and where half a sheet was torn off. */
    val rollRing: Color,
    /** The shape of a full roll behind the roll. */
    val fullRoll: Color,
    /** What paper hangs from. */
    val holder: Color,
    val floor: Color,
    /** Between the floor boards. */
    val floorGap: Color,
    val mirrorGlass: Color,
    /** The light on the top of the mirror. */
    val mirrorShine: Color,
    val towel: Color,
) {
    /** The dashes between two sheets. */
    val tearLine = Color(0xFFBCD0D1)

    // The same in light and dark, because the paper stays light.
    val inkOnPaper = Color(0xFF24303A)
    val mutedOnPaper = Color(0xFF55626C)
    val accentOnPaper = Color(0xFF2F6B6E)

    val tube = Color(0xFFB58A64)
    val tubeHole = Color(0xFF6E4A2F)
    val duckEye = Color(0xFF24303A)
}

private val light =
    BathroomColors(
        tile = Color(0xFFC3DBDB),
        grout = Color(0xFFB1CECE),
        tileEdge = Color(0xFFFFFFFF),
        paper = Color(0xFFFFFFFF),
        paperRoll = Color(0xFFE9EFF0),
        rollSide = Color(0xFFE4EDEE),
        rollFold = Color(0xFFD3E0E3),
        rollRing = Color(0xFF8FAFB1),
        fullRoll = Color(0xFFBAD5D6),
        holder = Color(0xFF6D7C86),
        floor = Color(0xFFC7A785),
        floorGap = Color(0xFFB99775),
        mirrorGlass = Color(0xFFB9CDD6),
        mirrorShine = Color(0xFFDCE7EB),
        towel = Color(0xFFC4604E),
    )

private val dark =
    BathroomColors(
        tile = Color(0xFF24474A),
        grout = Color(0xFF1A3436),
        tileEdge = Color(0xFF3B6669),
        paper = Color(0xFFDCE4E4),
        paperRoll = Color(0xFFC3CED1),
        rollSide = Color(0xFFC3CED1),
        rollFold = Color(0xFFA9B7BC),
        rollRing = Color(0xFF6E9295),
        fullRoll = Color(0xFF2C5558),
        holder = Color(0xFF6D7C86),
        floor = Color(0xFF5E4A3A),
        floorGap = Color(0xFF4A392C),
        mirrorGlass = Color(0xFF7C949F),
        mirrorShine = Color(0xFF93A8B1),
        towel = Color(0xFFA3503F),
    )

internal val bathroomColors: BathroomColors
    @Composable get() = if (isSystemInDarkTheme()) dark else light
