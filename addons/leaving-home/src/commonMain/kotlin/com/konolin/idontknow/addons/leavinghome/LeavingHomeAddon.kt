package com.konolin.idontknow.addons.leavinghome

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.leavinghome.di.leavingHomeModule
import com.konolin.idontknow.addons.leavinghome.navigation.HallRoute
import com.konolin.idontknow.addons.leavinghome.navigation.QuickCheckRoute
import com.konolin.idontknow.addons.leavinghome.navigation.leavingHomeEntries
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cap_camera
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cap_camera_why
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cap_notifications
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cap_notifications_why
import com.konolin.idontknow.addons.leavinghome.resources.leaving_description
import com.konolin.idontknow.addons.leavinghome.resources.leaving_hall_room
import com.konolin.idontknow.addons.leavinghome.resources.leaving_icon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonCapability
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.AddonNavigator
import com.konolin.idontknow.core.addonapi.QuickAction
import com.konolin.idontknow.core.addonapi.RoomColor

/** What to check and take before leaving home (spec 004). */
class LeavingHomeAddon : Addon {
    override val id = AddonId("leaving-home")
    override val displayName = Res.string.leaving_name
    override val description = Res.string.leaving_description
    override val icon = Res.drawable.leaving_icon
    override val roomName = Res.string.leaving_room_name
    override val roomArt = Res.drawable.leaving_hall_room
    override val roomColor = RoomColor.SAGE
    override val quickAction = QuickAction(Res.string.leaving_start, QuickCheckRoute)
    override val capabilities =
        listOf(
            AddonCapability(Res.string.leaving_cap_camera, Res.string.leaving_cap_camera_why),
            AddonCapability(Res.string.leaving_cap_notifications, Res.string.leaving_cap_notifications_why),
        )
    override val koinModule = leavingHomeModule(id)
    override val startRoute = HallRoute

    override fun EntryProviderScope<NavKey>.entries(navigator: AddonNavigator) = leavingHomeEntries(navigator)
}
