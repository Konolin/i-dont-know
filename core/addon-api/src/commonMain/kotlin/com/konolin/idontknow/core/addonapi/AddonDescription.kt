package com.konolin.idontknow.core.addonapi

import androidx.navigation3.runtime.NavKey
import org.jetbrains.compose.resources.StringResource

/** Something an addon may ask the phone for, such as the location. */
public data class AddonCapability(
    /** Says in the catalog what the addon may ask for, before the user adds it. */
    val label: StringResource,
    /** Says why, at the moment a feature asks for it. */
    val rationale: StringResource,
)

/** One thing the user can add from anywhere through the Add button. */
public data class QuickAction(
    /** What the button does, such as "Log a visit". */
    val label: StringResource,
    /** One of the addon's own routes. It opens on top of the current screen. */
    val route: NavKey,
)

/**
 * The colours a room can have. Only names: `docs/design/direction.md` defines how each looks and `core/ui` turns it
 * into a colour scheme.
 */
public enum class RoomColor {
    /** The app's own screens. */
    SLATE,

    /** The bathroom. */
    TEAL,

    /** The study. */
    LILAC,

    /** The kitchen. */
    AMBER,

    /** The hall. */
    SAGE,

    /** Not used yet. */
    CLAY,

    /** Not used yet. */
    SKY,
}
