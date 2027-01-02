package com.konolin.idontknow.addons.boweltracker.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.boweltracker.ui.bathroom.BathroomScreen
import com.konolin.idontknow.addons.boweltracker.ui.detail.EntryDetailScreen
import com.konolin.idontknow.addons.boweltracker.ui.ducks.DucksScreen
import com.konolin.idontknow.addons.boweltracker.ui.form.EntryFormScreen
import com.konolin.idontknow.addons.boweltracker.ui.list.EntryListScreen
import com.konolin.idontknow.addons.boweltracker.ui.settings.BowelSettingsScreen
import com.konolin.idontknow.addons.boweltracker.ui.stats.StatsScreen
import com.konolin.idontknow.addons.boweltracker.ui.trophies.TrophiesScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.bowelTrackerEntries(navigator: AddonNavigator) {
    entry<BathroomRoute> {
        BathroomScreen(
            onBack = navigator::back,
            onAdd = { navigator.open(EntryFormRoute()) },
            onList = { navigator.open(EntryListRoute) },
            onSettings = { navigator.open(BowelSettingsRoute) },
            onStats = { navigator.open(StatsRoute) },
            onTrophies = { navigator.open(TrophiesRoute) },
            onDucks = { navigator.open(DucksRoute) },
        )
    }
    entry<TrophiesRoute> { TrophiesScreen(onBack = navigator::back) }
    entry<DucksRoute> { DucksScreen(onBack = navigator::back) }
    entry<BowelSettingsRoute> { BowelSettingsScreen(onBack = navigator::back) }
    entry<StatsRoute> { StatsScreen(onBack = navigator::back) }
    entry<EntryListRoute> {
        EntryListScreen(
            onBack = navigator::back,
            onAdd = { navigator.open(EntryFormRoute()) },
            onOpen = { id -> navigator.open(EntryDetailRoute(id)) },
        )
    }
    entry<EntryDetailRoute> {
        EntryDetailScreen(it.id, onBack = navigator::back, onEdit = { navigator.open(EntryFormRoute(it.id)) })
    }
    entry<EntryFormRoute> { EntryFormScreen(it.id, onClose = navigator::back) }
}
