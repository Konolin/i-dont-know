// The hex values of the house. Like Colors.kt, they come from docs/design/direction.md.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** What the house on Home is painted with, besides the tint of each room. Read them with [houseColors]. */
@Suppress("LongParameterList") // One for each colour of the drawing.
public class HouseColors internal constructor(
    /** Its slate. */
    public val roof: Color,
    /** The edges of the tiles. */
    public val tile: Color,
    /** The ridge, the eaves, and what stands out of the roof. */
    public val roofTrim: Color,
    /** Its bricks. */
    public val chimney: Color,
    /** The lines between the bricks. */
    public val chimneyJoint: Color,
    /** Around both windows of the roof, and across them. */
    public val windowFrame: Color,
    /** The glass of the window with the light on. */
    public val litWindow: Color,
    /** The glass of the other window. */
    public val darkWindow: Color,
    /** Around and between the rooms. */
    public val wall: Color,
    /** Under the eaves. */
    public val wallShade: Color,
    /** The wooden floor of every room. */
    public val floor: Color,
    /** A place without a room. */
    public val freePlace: Color,
    /** The dashes around it. */
    public val freePlaceOutline: Color,
    /** The ground the house stands on. */
    public val grass: Color,
    /** At each side of the house. */
    public val bush: Color,
)

/** The [HouseColors] of the current theme, light or dark. */
public val MaterialTheme.houseColors: HouseColors
    @Composable get() = LocalHouseColors.current

internal val LocalHouseColors = staticCompositionLocalOf { lightHouse }

internal val lightHouse =
    HouseColors(
        roof = Color(0xFF3D5468),
        tile = Color(0xFF56708A),
        roofTrim = Color(0xFF2F4254),
        chimney = Color(0xFFB96A55),
        chimneyJoint = Color(0xFFA0563F),
        windowFrame = Color(0xFFF4F1EA),
        litWindow = Color(0xFFF4C86A),
        darkWindow = Color(0xFF9FB3C2),
        wall = Color(0xFFE4D9C6),
        wallShade = Color(0xFFC9C2B4),
        floor = Color(0xFFC7A785),
        freePlace = Color(0xFFEEE9DD),
        freePlaceOutline = Color(0xFF9A917E),
        grass = Color(0xFF8FAE84),
        bush = Color(0xFF6F9567),
    )

/** The same house at night: only the lit window keeps its brightness. */
internal val darkHouse =
    HouseColors(
        roof = Color(0xFF34495C),
        tile = Color(0xFF486077),
        roofTrim = Color(0xFF4F687F),
        chimney = Color(0xFF8A4E3F),
        chimneyJoint = Color(0xFF6E3B2E),
        windowFrame = Color(0xFFC9C2B4),
        litWindow = Color(0xFFF4C86A),
        darkWindow = Color(0xFF3F5568),
        wall = Color(0xFF3B362E),
        wallShade = Color(0xFF2A2620),
        floor = Color(0xFF7A6149),
        freePlace = Color(0xFF26231E),
        freePlaceOutline = Color(0xFF8C8370),
        grass = Color(0xFF34492F),
        bush = Color(0xFF46613F),
    )
