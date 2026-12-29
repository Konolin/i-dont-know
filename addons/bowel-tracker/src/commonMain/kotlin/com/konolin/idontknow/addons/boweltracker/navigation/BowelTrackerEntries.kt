package com.konolin.idontknow.addons.boweltracker.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.boweltracker.ui.placeholder.PlaceholderScreen
import com.konolin.idontknow.addons.boweltracker.ui.trial.FormTrialScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.bowelTrackerEntries(navigator: AddonNavigator) {
    entry<EntryListRoute> {
        PlaceholderScreen(
            onBack = navigator::back,
            onOpenTrial = { navigator.open(FormTrialRoute) },
        )
    }
    entry<FormTrialRoute> { FormTrialScreen(onBack = navigator::back) }
}
