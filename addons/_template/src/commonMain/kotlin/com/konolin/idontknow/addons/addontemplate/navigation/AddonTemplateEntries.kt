package com.konolin.idontknow.addons.addontemplate.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.addontemplate.ui.notelist.NoteListScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.addonTemplateEntries(navigator: AddonNavigator) {
    entry<NoteListRoute> { NoteListScreen(onBack = navigator::back) }
}
