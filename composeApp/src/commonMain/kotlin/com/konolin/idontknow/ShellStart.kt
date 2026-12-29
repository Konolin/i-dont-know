package com.konolin.idontknow

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.logging.FileLogWriter
import com.konolin.idontknow.core.logging.loggingModule
import com.konolin.idontknow.core.storage.ProtectedFiles
import com.konolin.idontknow.core.storage.storageModule
import kotlinx.coroutines.CoroutineDispatcher
import okio.IOException
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication

/** Every addon in this version of the app, in catalog order. A new addon is one line here and its module dependency. */
val registeredAddons: List<Addon> = emptyList()

/**
 * Builds everything the app needs, once per process and before the first screen. The caller keeps the result; there is
 * no global Koin, so a test can start the app twice.
 *
 * [files] is where everything is stored, and [io] the dispatcher for reading and writing small files.
 *
 * Every addon in [addons] is loaded, added by the user or not (ADR-0020). Overrides are off: two bindings with the same
 * name stop the app here, instead of one addon quietly using another's data.
 */
fun startShell(
    files: ProtectedFiles,
    io: CoroutineDispatcher,
    addons: List<Addon> = registeredAddons,
): KoinApplication {
    val isPrepared = files.tryPrepare()
    val shell =
        koinApplication {
            allowOverride(false)
            modules(loggingModule(listOf(FileLogWriter(files.logs))), storageModule(files, io))
            modules(addons.map { it.koinModule })
        }
    // The app still starts: Home then says that the list can't be read, and everything is tried again on use.
    if (!isPrepared) shell.koin.get<Logger>().e { "start: the app's directory can't be created" }
    return shell
}

private fun ProtectedFiles.tryPrepare(): Boolean =
    try {
        prepare()
        true
    } catch (_: IOException) {
        false
    }
