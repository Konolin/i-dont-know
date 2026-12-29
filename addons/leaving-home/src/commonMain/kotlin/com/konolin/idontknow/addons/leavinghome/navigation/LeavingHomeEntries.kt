package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.leavinghome.ui.hall.HallScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.leavingHomeEntries(navigator: AddonNavigator) {
    entry<HallRoute> { HallScreen(onBack = navigator::back) }
}
