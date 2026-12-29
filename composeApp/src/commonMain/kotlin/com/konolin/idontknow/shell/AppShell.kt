package com.konolin.idontknow.shell

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.konolin.idontknow.about.AboutScreen
import com.konolin.idontknow.about.FontLicenceScreen
import com.konolin.idontknow.about.PrivacyScreen
import com.konolin.idontknow.catalog.AddonsScreen
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonNavigator
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.export.ExportOutcomeSnackbar
import com.konolin.idontknow.export.ExportScreen
import com.konolin.idontknow.home.HomeScreen
import com.konolin.idontknow.menu.MenuActions
import com.konolin.idontknow.menu.MenuDrawer
import com.konolin.idontknow.quickadd.QuickAddSheet
import com.konolin.idontknow.rearrange.RearrangeScreen
import com.konolin.idontknow.settings.SettingsScreen
import com.konolin.idontknow.today.TodayScreen
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

private const val FADE_MILLIS = 200

/** Every screen of the app, the shell's own and those of [addons]. */
@Composable
fun AppShell(
    addons: List<Addon>,
    version: String,
    shell: ShellViewModel = koinViewModel(),
) {
    val backStack by shell.backStack.collectAsStateWithLifecycle()
    val isQuickAddOpen by shell.isQuickAddOpen.collectAsStateWithLifecycle()
    val menu = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val bars =
        remember(shell, menu) {
            BarActions(
                selectTab = shell::selectTab,
                openQuickAdd = shell::openQuickAdd,
                openMenu = { scope.launch { menu.open() } },
                rearrange = shell::rearrange,
            )
        }
    val menuActions = remember(shell, menu) { shell.menuActions(closeMenu = { scope.launch { menu.close() } }) }
    val entries = remember(addons, version, shell, bars) { shellEntries(addons, version, shell, bars) }
    val fade = fadeIn(tween(FADE_MILLIS)) togetherWith fadeOut(tween(FADE_MILLIS))
    Box {
        MenuDrawer(menu, menuActions) {
            NavDisplay(
                backStack = backStack,
                onBack = shell::back,
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        // Each open screen has its own ViewModels, and closing the screen ends them.
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                transitionSpec = { fade },
                popTransitionSpec = { fade },
                predictivePopTransitionSpec = { fade },
                entryProvider = entries,
            )
        }
        if (isQuickAddOpen) {
            QuickAddSheet(
                onOpen = { shell.open(AddonRoute(it.addon.id, it.action.route)) },
                onBrowseAddons = { shell.selectTab(Tab.ADDONS) },
                onClose = shell::closeQuickAdd,
            )
        }
        ExportOutcomeSnackbar(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                // Above the bottom bar, also on the screens without one: it stays put while the user moves on.
                .padding(bottom = BOTTOM_BAR_HEIGHT + ADD_BUTTON_RISE),
        )
    }
}

private fun ShellViewModel.menuActions(closeMenu: () -> Unit): MenuActions {
    val open = { route: NavKey ->
        closeMenu()
        open(route)
    }
    return MenuActions(
        close = closeMenu,
        showFloor = {
            closeMenu()
            showFloor(it)
        },
        rearrange = {
            closeMenu()
            rearrange()
        },
        openBackup = { open(ExportRoute) },
        openPrivacy = { open(PrivacyRoute) },
        openAbout = { open(AboutRoute) },
    )
}

private fun shellEntries(
    addons: List<Addon>,
    version: String,
    shell: ShellViewModel,
    bars: BarActions,
): (NavKey) -> NavEntry<NavKey> {
    val addonEntries = addons.associate { it.id to it.screens(shell) }
    val openAddon = { addon: Addon -> shell.open(AddonRoute(addon.id, addon.startRoute)) }
    val browseAddons = { shell.selectTab(Tab.ADDONS) }
    return entryProvider(
        fallback = { route ->
            val addonRoute = checkNotNull(route as? AddonRoute) { "The shell has no screen for $route" }
            addonEntries.getValue(addonRoute.addon)(addonRoute)
        },
    ) {
        entry<HomeRoute> {
            val floorToShow by shell.floorToShow.collectAsStateWithLifecycle()
            HomeScreen(openAddon, browseAddons, bars, floorToShow, shell::floorShown)
        }
        entry<TodayRoute> { TodayScreen(openAddon, browseAddons, bars) }
        entry<AddonsRoute> { AddonsScreen(bars) }
        entry<SettingsRoute> { SettingsScreen(onOpenExport = { shell.open(ExportRoute) }, bars) }
        entry<ExportRoute> { ExportScreen(onBack = shell::back) }
        entry<RearrangeRoute> { RearrangeScreen(onDone = shell::back) }
        entry<PrivacyRoute> { PrivacyScreen(onBack = shell::back) }
        entry<AboutRoute> {
            AboutScreen(version, onOpenFontLicence = { shell.open(FontLicenceRoute) }, onBack = shell::back)
        }
        entry<FontLicenceRoute> { FontLicenceScreen(onBack = shell::back) }
    }
}

/** The addon's own screens, each in the colour of its room (AC-50). */
private fun Addon.screens(shell: ShellViewModel): (AddonRoute) -> NavEntry<NavKey> {
    val addon = this
    val navigator =
        object : AddonNavigator {
            override fun open(route: NavKey) = shell.open(AddonRoute(addon.id, route))

            override fun back() = shell.back()
        }
    val screens = entryProvider<NavKey> { with(addon) { entries(navigator) } }
    return { route ->
        val screen = screens(route.route)
        NavEntry(route, metadata = screen.metadata) {
            AppTheme(addon.roomColor) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    screen.Content()
                }
            }
        }
    }
}
