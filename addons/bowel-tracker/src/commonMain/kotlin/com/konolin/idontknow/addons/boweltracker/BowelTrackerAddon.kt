package com.konolin.idontknow.addons.boweltracker

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.boweltracker.di.bowelTrackerModule
import com.konolin.idontknow.addons.boweltracker.navigation.EntryFormRoute
import com.konolin.idontknow.addons.boweltracker.navigation.EntryListRoute
import com.konolin.idontknow.addons.boweltracker.navigation.bowelTrackerEntries
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_add
import com.konolin.idontknow.addons.boweltracker.resources.bowel_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_icon
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_room
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonCapability
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.AddonNavigator
import com.konolin.idontknow.core.addonapi.QuickAction
import com.konolin.idontknow.core.addonapi.RoomColor

/** A private log of bowel movements: when, how it went, and optionally where (spec 001). */
class BowelTrackerAddon : Addon {
    override val id = AddonId("bowel-tracker")
    override val displayName = Res.string.bowel_name
    override val description = Res.string.bowel_description
    override val icon = Res.drawable.bowel_icon
    override val roomName = Res.string.bowel_room
    override val roomArt = Res.drawable.bowel_room
    override val roomColor = RoomColor.TEAL
    override val capabilities = emptyList<AddonCapability>()
    override val koinModule = bowelTrackerModule(id)
    override val startRoute = EntryListRoute
    override val quickAction = QuickAction(Res.string.bowel_add, EntryFormRoute())

    override fun EntryProviderScope<NavKey>.entries(navigator: AddonNavigator) = bowelTrackerEntries(navigator)
}
