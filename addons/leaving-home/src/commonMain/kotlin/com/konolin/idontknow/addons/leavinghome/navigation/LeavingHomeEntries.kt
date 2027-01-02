package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.leavinghome.ui.check.CheckNavigation
import com.konolin.idontknow.addons.leavinghome.ui.check.CheckScreen
import com.konolin.idontknow.addons.leavinghome.ui.collection.CollectionScreen
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import com.konolin.idontknow.addons.leavinghome.ui.form.ItemFormScreen
import com.konolin.idontknow.addons.leavinghome.ui.hall.HallNavigation
import com.konolin.idontknow.addons.leavinghome.ui.hall.HallScreen
import com.konolin.idontknow.addons.leavinghome.ui.history.HistoryScreen
import com.konolin.idontknow.addons.leavinghome.ui.list.ListScreen
import com.konolin.idontknow.addons.leavinghome.ui.quick.QuickCheckScreen
import com.konolin.idontknow.addons.leavinghome.ui.settings.SettingsScreen
import com.konolin.idontknow.addons.leavinghome.ui.summary.StampScreen
import com.konolin.idontknow.addons.leavinghome.ui.summary.SummaryScreen
import com.konolin.idontknow.addons.leavinghome.ui.take.TakeNavigation
import com.konolin.idontknow.addons.leavinghome.ui.take.TakeScreen
import com.konolin.idontknow.core.addonapi.AddonNavigator
import kotlin.uuid.Uuid

/** A screen for each of the addon's routes. */
internal fun EntryProviderScope<NavKey>.leavingHomeEntries(navigator: AddonNavigator) {
    hallEntries(navigator)
    listEntries(navigator)
    checkEntries(navigator)
}

/** The hall and what is reached from it besides the lists and the checks. */
private fun EntryProviderScope<NavKey>.hallEntries(navigator: AddonNavigator) {
    entry<HallRoute> {
        HallScreen(
            HallNavigation(
                onBack = navigator::back,
                onOpenList = { id -> navigator.open(ListRoute(id)) },
                onCheck = { id -> navigator.open(CheckRoute(id, CheckOrigin.HALL)) },
                onAddItems = { id -> navigator.open(CollectionRoute(id)) },
                onTake = { id -> navigator.open(TakeRoute(id)) },
                onHistory = { navigator.open(HistoryRoute) },
                onOpenCheck = { id -> navigator.open(EarlierCheckRoute(id)) },
                onSettings = { navigator.open(SettingsRoute) },
            ),
        )
    }
    entry<HistoryRoute> {
        HistoryScreen(onBack = navigator::back, onOpen = { id -> navigator.open(EarlierCheckRoute(id)) })
    }
    entry<EarlierCheckRoute> {
        SummaryScreen(it.checkId, onBack = navigator::back, onNewCheck = {}, isEarlier = true)
    }
    entry<StampRoute> { StampScreen(it.checkId, onDone = navigator::back) }
    entry<SettingsRoute> { SettingsScreen(onBack = navigator::back) }
}

/** The lists and what is on them. */
private fun EntryProviderScope<NavKey>.listEntries(navigator: AddonNavigator) {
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

/** The check screen, from inside the addon and from the quick action. */
private fun EntryProviderScope<NavKey>.checkEntries(navigator: AddonNavigator) {
    entry<CheckRoute> { route ->
        CheckScreen(route.listId, checkNavigation(navigator, route.listId, route.origin))
    }
    entry<QuickCheckRoute> {
        QuickCheckScreen(
            onBack = navigator::back,
            check = { listId -> CheckScreen(listId, checkNavigation(navigator, listId, CheckOrigin.OUTSIDE)) },
            collection = { listId ->
                CollectionScreen(
                    listId,
                    opensOnTake = false,
                    onlyToday = false,
                    onBack = navigator::back,
                    onOpenForm = { navigator.open(ItemFormRoute(listId, it)) },
                )
            },
        )
    }
}

private fun checkNavigation(
    navigator: AddonNavigator,
    listId: Uuid,
    origin: CheckOrigin,
) = CheckNavigation(
    onBack = navigator::back,
    onTakeToday = { navigator.open(CollectionRoute(listId, isTake = true, onlyToday = true)) },
    onOtherCheck = { other ->
        navigator.back()
        navigator.open(CheckRoute(other, origin))
    },
    // Back to the hall, which the stamp lies in front of.
    onLeft = { stamped ->
        navigator.back()
        when (origin) {
            CheckOrigin.HALL -> Unit
            CheckOrigin.LIST -> navigator.back()
            CheckOrigin.OUTSIDE -> navigator.open(HallRoute)
        }
        stamped?.let { navigator.open(StampRoute(it)) }
    },
)
