package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.leavinghome.ui.collection.CollectionScreen
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import com.konolin.idontknow.addons.leavinghome.ui.form.ItemFormScreen
import com.konolin.idontknow.addons.leavinghome.ui.hall.HallScreen
import com.konolin.idontknow.addons.leavinghome.ui.list.ListScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.leavingHomeEntries(navigator: AddonNavigator) {
    entry<HallRoute> { HallScreen(onBack = navigator::back, onOpen = { id -> navigator.open(ListRoute(id)) }) }
    entry<ListRoute> { route ->
        ListScreen(
            route.id,
            onBack = navigator::back,
            onAddItems = { navigator.open(CollectionRoute(route.id)) },
            onOpenItem = { navigator.open(ItemFormRoute(route.id, FormTarget.OnList(it))) },
        )
    }
    entry<CollectionRoute> { route ->
        CollectionScreen(
            route.listId,
            onBack = navigator::back,
            onOpenForm = { navigator.open(ItemFormRoute(route.listId, it)) },
        )
    }
    entry<ItemFormRoute> { ItemFormScreen(it.listId, it.target, onClose = navigator::back) }
}
