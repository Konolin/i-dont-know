package com.konolin.idontknow

import com.konolin.idontknow.addons.boweltracker.BowelTrackerAddon
import com.konolin.idontknow.addons.leavinghome.LeavingHomeAddon
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.location.noLocationModule
import com.konolin.idontknow.core.logging.FileLogWriter
import com.konolin.idontknow.core.logging.loggingModule
import com.konolin.idontknow.core.notifications.noNotificationsModule
import com.konolin.idontknow.core.security.securityModule
import com.konolin.idontknow.core.storage.ProtectedFiles
import com.konolin.idontknow.core.storage.TemporaryExports
import com.konolin.idontknow.core.storage.storageModule
import okio.IOException
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import kotlin.time.Clock

/** Every addon in this version of the app, in catalog order. A new addon is one line here and its module dependency. */
val registeredAddons: List<Addon> = listOf(BowelTrackerAddon(), LeavingHomeAddon())

/**
 * Builds everything the app needs, once per process and before the first screen. The caller keeps the result; there is
 * no global Koin, so a test can start the app twice.
 *
 * [files] is where everything is stored. A test can set the time with [clock].
 *
 * Every addon in [addons] is loaded, added by the user or not (ADR-0020). Overrides are off: two bindings with the same
 * name stop the app here, instead of one addon quietly using another's data.
 */
fun startShell(
    files: ProtectedFiles,
    addons: List<Addon> = registeredAddons,
    clock: Clock = Clock.System,
    location: Module = noLocationModule(),
    notifications: Module = noNotificationsModule(),
): KoinApplication {
    try {
        files.prepare()
    } catch (_: IOException) {
        // smell-ok: the log is in there too. Every write tries again and tells the user if it fails.
    }
    return koinApplication {
        allowOverride(false)
        modules(shellModules(files, addons, clock, location, notifications))
    }.also { it.koin.get<TemporaryExports>().deleteAll() }
}

/** Every Koin module of the app, for [startShell] and the test that checks them. */
internal fun shellModules(
    files: ProtectedFiles,
    addons: List<Addon>,
    clock: Clock = Clock.System,
    location: Module = noLocationModule(),
    notifications: Module = noNotificationsModule(),
): List<Module> =
    listOf(
        loggingModule(listOf(FileLogWriter(files.logs))),
        storageModule(files),
        securityModule(),
        location,
        notifications,
        shellModule(addons, clock),
    ) + addons.map { it.koinModule }
