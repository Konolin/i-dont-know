package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.leavinghome.ui.check.CheckNavigation
import com.konolin.idontknow.addons.leavinghome.ui.check.CheckScreen
import com.konolin.idontknow.addons.leavinghome.ui.collection.CollectionScreen
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import com.konolin.idontknow.addons.leavinghome.ui.form.ItemFormScreen
import com.konolin.idontknow.addons.leavinghome.ui.hall.HallScreen
import com.konolin.idontknow.addons.leavinghome.ui.list.ListScreen
import com.konolin.idontknow.addons.leavinghome.ui.summary.StampScreen
import com.konolin.idontknow.addons.leavinghome.ui.take.TakeNavigation
import com.konolin.idontknow.addons.leavinghome.ui.take.TakeScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.leavingHomeEntries(navigator: AddonNavigator) {
    hallEntries(navigator)
    entry<ListRoute> { route ->
        ListScreen(
            route.id,
            onBack = navigator::back,
            onAddItems = { navigator.open(CollectionRoute(route.id)) },
            onOpenItem = { navigator.open(ItemFormRoute(route.id, FormTarget.OnList(it))) },
            onStart = { navigator.open(CheckRoute(route.id)) },
            onTake = { navigator.open(TakeRoute(route.id)) },
        )
    }
    entry<CheckRoute> { route ->
        CheckScreen(
            route.listId,
            CheckNavigation(
                onBack = navigator::back,
                onTakeToday = { navigator.open(CollectionRoute(route.listId, isTake = true, onlyToday = true)) },
                onOtherCheck = { other ->
                    navigator.back()
                    navigator.open(CheckRoute(other))
                },
                // Back to the hall, past the list the check was started from. The stamp lies in front of it.
                onLeft = { stamped ->
                    navigator.back()
                    navigator.back()
                    stamped?.let { navigator.open(StampRoute(it)) }
                },
            ),
        )
    }
    entry<TakeRoute> { route ->
        TakeScreen(
            route.listId,
            TakeNavigation(
                onBack = navigator::back,
                onAdd = { id, onlyToday -> navigator.open(CollectionRoute(id, isTake = true, onlyToday = onlyToday)) },
                onOpenItem = { id, item -> navigator.open(ItemFormRoute(id, FormTarget.OnList(item))) },
            ),
        )
    }
    entry<CollectionRoute> { route ->
        CollectionScreen(
            route.listId,
            route.isTake,
            route.onlyToday,
            onBack = navigator::back,
            onOpenForm = { navigator.open(ItemFormRoute(route.listId, it)) },
        )
    }
    entry<ItemFormRoute> { ItemFormScreen(it.listId, it.target, onClose = navigator::back) }
}

/** The hall, and the stamp that lies in front of it after leaving. */
private fun EntryProviderScope<NavKey>.hallEntries(navigator: AddonNavigator) {
    entry<HallRoute> {
        HallScreen(
            onBack = navigator::back,
            onOpen = { id -> navigator.open(ListRoute(id)) },
            // The list lies under its check, as when the check is started from it.
            onNewCheck = { id ->
                navigator.open(ListRoute(id))
                navigator.open(CheckRoute(id))
            },
        )
    }
    entry<StampRoute> { StampScreen(it.checkId, onDone = navigator::back) }
}
