package com.konolin.idontknow.core.addonapi

import androidx.navigation3.runtime.NavKey

/** The only way an addon moves between its own screens. The shell owns the back stack (ADR-0006). */
public interface AddonNavigator {
    /** Shows the screen of [route], one of the addon's own routes, on top of the current one. */
    public fun open(route: NavKey)

    /** Returns to the screen before the current one. */
    public fun back()
}
