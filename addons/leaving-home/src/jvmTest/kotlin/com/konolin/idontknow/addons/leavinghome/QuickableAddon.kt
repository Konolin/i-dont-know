package com.konolin.idontknow.addons.leavinghome

import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.core.addonapi.Addon

/** The addon as a flow test opens it: on its start screen, or as its quick action opens it. */
internal class QuickableAddon(
    private val addon: LeavingHomeAddon = LeavingHomeAddon(),
) : Addon by addon {
    var isQuick = false

    override val startRoute: NavKey
        get() = if (isQuick) addon.quickAction.route else addon.startRoute
}
