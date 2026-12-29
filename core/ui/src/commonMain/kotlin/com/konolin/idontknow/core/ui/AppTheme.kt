package com.konolin.idontknow.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.addonapi.RoomColor

/**
 * The look of the app from `docs/design/direction.md`, in the colour of one room. The shell puts it around everything,
 * and again around an addon's room and screens with the addon's own colour, so screens only use `MaterialTheme`.
 *
 * The phone's wallpaper colours are never used: a room keeps its colour.
 */
@Composable
public fun AppTheme(
    roomColor: RoomColor = RoomColor.SLATE,
    content: @Composable () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalHouseColors provides if (isDark) darkHouse else lightHouse,
    ) {
        MaterialTheme(
            colorScheme = roomColorScheme(roomColor, isDark),
            shapes = appShapes,
            typography = appTypography(),
            content = content,
        )
    }
}

/** The distances between things on a screen. Read them with [spacing]. */
public class Spacing internal constructor(
    /** Between an icon and its own text. */
    public val tiny: Dp = 4.dp,
    /** Between lines that belong together. */
    public val small: Dp = 8.dp,
    /** Inside a room or a small card. */
    public val medium: Dp = 12.dp,
    /** Between cards, and inside a large one. */
    public val large: Dp = 16.dp,
    /** From the edge of the screen. */
    public val screen: Dp = 20.dp,
    /** Between parts of a screen that have nothing to do with each other. */
    public val section: Dp = 24.dp,
)

/** The [Spacing] of the current theme. */
public val MaterialTheme.spacing: Spacing
    @Composable get() = LocalSpacing.current

private val LocalSpacing = staticCompositionLocalOf { Spacing() }

private val appShapes =
    Shapes(
        // A room.
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(8.dp),
        // A row or a card.
        medium = RoundedCornerShape(14.dp),
        // A button.
        large = RoundedCornerShape(16.dp),
        // A bottom sheet or a dialog.
        extraLarge = RoundedCornerShape(28.dp),
    )
