package com.konolin.idontknow.addons.addontemplate

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.addontemplate.di.addonTemplateModule
import com.konolin.idontknow.addons.addontemplate.navigation.NoteListRoute
import com.konolin.idontknow.addons.addontemplate.navigation.addonTemplateEntries
import com.konolin.idontknow.addons.addontemplate.resources.Res
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_description
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_icon
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_name
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_room
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonCapability
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.AddonNavigator
import com.konolin.idontknow.core.addonapi.RoomColor

/** Short notes. */
class AddonTemplateAddon : Addon {
    override val id = AddonId("addon-template")
    override val displayName = Res.string.addon_template_name
    override val description = Res.string.addon_template_description
    override val icon = Res.drawable.addon_template_icon
    override val roomName = Res.string.addon_template_room
    override val roomArt = Res.drawable.addon_template_room
    override val roomColor = RoomColor.SKY
    override val capabilities = emptyList<AddonCapability>()
    override val koinModule = addonTemplateModule(id)
    override val startRoute = NoteListRoute

    override fun EntryProviderScope<NavKey>.entries(navigator: AddonNavigator) = addonTemplateEntries(navigator)
}
