package com.konolin.idontknow.addons.boweltracker.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.boweltracker.ui.detail.EntryDetailScreen
import com.konolin.idontknow.addons.boweltracker.ui.list.EntryListScreen
import com.konolin.idontknow.addons.boweltracker.ui.trial.FormTrialScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.bowelTrackerEntries(navigator: AddonNavigator) {
    entry<EntryListRoute> {
        EntryListScreen(
            onBack = navigator::back,
            onAdd = { navigator.open(FormTrialRoute) },
            onOpen = { id -> navigator.open(EntryDetailRoute(id)) },
        )
    }
    entry<EntryDetailRoute> { EntryDetailScreen(it.id, onBack = navigator::back) }
    entry<FormTrialRoute> { FormTrialScreen(onBack = navigator::back) }
}
