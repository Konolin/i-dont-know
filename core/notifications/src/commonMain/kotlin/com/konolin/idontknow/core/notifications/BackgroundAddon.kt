package com.konolin.idontknow.core.notifications

import androidx.navigation3.runtime.NavKey

/**
 * What an addon with alarms or notifications does on top of `Addon` (ADR-0031). The addon binds it in its Koin module
 * with its id as the name, like `AddonData`. An addon without reminders binds nothing.
 *
 * Every call may come while the app has no screen.
 */
public interface BackgroundAddon {
    /**
     * Sets every alarm that what is stored asks for and takes the others back. While the addon isn't added, [isAdded]
     * is false: it then shows nothing, and keeps only what it must do also then.
     */
    public suspend fun reschedule(isAdded: Boolean)

    /** An alarm that the addon set has gone off. */
    public suspend fun alarm(key: BackgroundKey)

    /** The user tapped a button that leaves the app closed. */
    public suspend fun button(key: BackgroundKey)

    /**
     * The screens to open for a tap on a notification, the one underneath first. [key] comes from a notification the
     * addon showed, but its record may be gone by now.
     */
    public suspend fun screensFor(key: BackgroundKey): List<NavKey>
}
