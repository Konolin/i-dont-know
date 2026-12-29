package com.konolin.idontknow.core.addonapi

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.koin.core.module.Module

/**
 * One feature area of the app, described so that the shell can show, open, export and erase it without knowing it
 * (ADR-0020). An addon is one module under `addons/` with exactly one implementation of this interface, listed in
 * `registeredAddons` in `composeApp`.
 *
 * It holds descriptions only and must not need Koin, because the shell reads it before Koin starts. Everything that
 * touches the addon's data is in [AddonData].
 */
public interface Addon {
    /** Names the addon in storage, Koin and export files. It never changes once released. */
    public val id: AddonId

    /** The addon's name in the catalog, on Home and on Today. */
    public val displayName: StringResource

    /** One sentence for the catalog on what the addon is for. */
    public val description: StringResource

    /** Shown beside [displayName] in lists. */
    public val icon: DrawableResource

    /** The room this addon is in the house on Home, such as "Bathroom". */
    public val roomName: StringResource

    /**
     * The furniture in the addon's room, in the furniture colours of `docs/design/direction.md`, which fit light and
     * dark. It stands on the lower edge of the drawing, where the shell draws the floor, and is up to 112 × 72 dp: in a
     * room that is narrower the shell makes it smaller.
     */
    public val roomArt: DrawableResource

    /** Colours the room and every screen of the addon. It has no default, because every addon picks one. */
    public val roomColor: RoomColor

    /** What the Add button offers for this addon, or null if it has nothing to add quickly. */
    public val quickAction: QuickAction? get() = null

    /** What the addon may ask the phone for. Empty if it needs nothing. */
    public val capabilities: List<AddonCapability>

    /** Whether the addon's data may ever be shared with another user. Always false in version 1 (ADR-0017). */
    public val shareable: Boolean get() = false

    /**
     * Everything Koin builds for this addon. It binds [AddonData] and the addon's database holder with
     * `named(id.value)`: Koin ignores type arguments, so without the name one addon's binding could stand in for
     * another's, and erasing one addon would delete the other's data.
     *
     * The shell loads it at every start, also while the addon isn't added, so that data the user kept can be exported.
     */
    public val koinModule: Module

    /** The screen that opens from the addon's room. */
    public val startRoute: NavKey

    /**
     * Registers a screen for each of the addon's routes: [startRoute], the route of [quickAction] and every route the
     * addon opens through [navigator].
     */
    public fun EntryProviderScope<NavKey>.entries(navigator: AddonNavigator)
}
