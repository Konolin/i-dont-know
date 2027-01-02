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
    val mirrorGlass: Color,
    /** Behind what a sitting earned, and what a minute does. */
    val money: Color,
    /** The smaller words on [money]. */
    val moneyNote: Color,
    /** A place in the tier list that isn't the one shown. */
    val chip: Color,
    /** Behind what the receipt always says about the pay, on the paper. */
    val keptNote: Color,
    /** The calendar's tiles: by the number of entries, and for a day that is still to come. */
    val dayNone: Color,
    val dayOne: Color,
    val dayTwo: Color,
    val dayMany: Color,
    val onDayMany: Color,
    val dayLater: Color,
    /** The outline of what isn't found yet. */
    val notFound: Color,
    /** The inside of the trophy cabinet, the light behind the picked trophy, and the tile of one not found. */
    val cabinet: Color,
    val cabinetPicked: Color,
    val emptyTile: Color,
    /** The water the ducks swim in. */
    val water: Color,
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

    /** The small bath that a new duck arrives in. */
    val tub = Color(0xFFFFFFFF)
    val tubRim = Color(0xFFCBD3D9)

    /** Between the floor boards. */
    val floorGap = Color(0xFFB99775)

    /** The light on the top of the mirror. */
    val mirrorShine = Color(0xFFDCE7EB)
    val towel = Color(0xFFC4604E)

    /** The tiers S to F, and the box of a place without a rank. The ink on them is the light one in both themes. */
    val tiers =
        listOf(
            Color(0xFFEFA08F),
            Color(0xFFF4C86A),
            Color(0xFFF0E28A),
            Color(0xFFB7D3A4),
            Color(0xFFA9C6E0),
            Color(0xFFC9BCE6),
        )
    val unranked = Color(0xFFD5DEE3)

    /** Common, rare, epic, legendary and cursed. The ink on them is the light one, and white on legendary. */
    val rarities =
        listOf(
            Color(0xFFA9BFC8),
            Color(0xFF7FB0D0),
            Color(0xFFBBA5E3),
            Color(0xFF3D5468),
            Color(0xFF9CC08D),
        )
    val onRarity = Color(0xFF24303A)
    val onLegendary = Color(0xFFFFFFFF)

    /** Under a trophy that isn't found. */
    val emptyStand = Color(0xFF93A5AE)

    /** The names on the wood of the cabinet. */
    val onShelf = Color(0xFFFFFFFF)

    /** What the rolls of the stats and the trophies stand on, and the ring on the end of a roll. */
    val shelf = Color(0xFF8A5A3B)
    val rollEndRing = Color(0xFF8FB0B3)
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
        mirrorGlass = Color(0xFFB9CDD6),
        money = Color(0xFFF6E3BC),
        moneyNote = Color(0xFF5E4A20),
        chip = Color(0xFFF1F6F6),
        keptNote = Color(0xFFD3E6E6),
        dayNone = Color(0xFFFFFFFF),
        dayOne = Color(0xFFA9CDCD),
        dayTwo = Color(0xFF7DB0B2),
        dayMany = Color(0xFF24575A),
        onDayMany = Color(0xFFFFFFFF),
        dayLater = Color(0xFFD9E6E6),
        notFound = Color(0x36000000),
        cabinet = Color(0xFFC6D6DD),
        cabinetPicked = Color(0xFFE9F2F2),
        water = Color(0xFF8DBBD3),
        emptyTile = Color(0xFFD5DEE3),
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
        floor = Color(0xFF7A6149),
        mirrorGlass = Color(0xFF3F5568),
        money = Color(0xFF3F3117),
        moneyNote = Color(0xFFD9C28E),
        chip = Color(0xFF141A20),
        keptNote = Color(0xFFBDD3D4),
        dayNone = Color(0xFF1E262E),
        dayOne = Color(0xFF2C5558),
        dayTwo = Color(0xFF4A8083),
        dayMany = Color(0xFF8FCFD1),
        onDayMany = Color(0xFF141A20),
        dayLater = Color(0xFF1C2D32),
        notFound = Color(0x47FFFFFF),
        cabinet = Color(0xFF3F5568),
        cabinetPicked = Color(0xFF566D80),
        water = Color(0xFF2E5368),
        emptyTile = Color(0xFF2F404F),
    )

internal val bathroomColors: BathroomColors
    @Composable get() = if (isSystemInDarkTheme()) dark else light
