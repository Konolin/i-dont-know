package com.konolin.idontknow.shell

import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.app_title
import com.konolin.idontknow.resources.ic_addons
import com.konolin.idontknow.resources.ic_home
import com.konolin.idontknow.resources.ic_settings
import com.konolin.idontknow.resources.ic_today
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.nav_today
import com.konolin.idontknow.resources.today_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data object HomeRoute : NavKey

data object TodayRoute : NavKey

data object AddonsRoute : NavKey

data object SettingsRoute : NavKey

data object ExportRoute : NavKey

data object RearrangeRoute : NavKey

data object PrivacyRoute : NavKey

data object AboutRoute : NavKey

data object FontLicenceRoute : NavKey

/**
 * A screen of an addon. Naming the addon lets the shell show it in the addon's colour, and means that [route] is only
 * looked up in that addon: no addon can open another one's screens.
 */
data class AddonRoute(
    val addon: AddonId,
    val route: NavKey,
) : NavKey

/** The items of the bottom bar that are a screen, in order (AC-2). */
enum class Tab(
    val route: NavKey,
    val label: StringResource,
    val icon: DrawableResource,
    val title: StringResource,
) {
    HOME(HomeRoute, Res.string.nav_home, Res.drawable.ic_home, title = Res.string.app_title),
    TODAY(TodayRoute, Res.string.nav_today, Res.drawable.ic_today, title = Res.string.today_title),
    ADDONS(AddonsRoute, Res.string.nav_addons, Res.drawable.ic_addons, title = Res.string.app_title),
    SETTINGS(SettingsRoute, Res.string.nav_settings, Res.drawable.ic_settings, title = Res.string.app_title),
}
