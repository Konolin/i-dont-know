package com.konolin.idontknow.core.testing

import co.touchlab.kermit.Logger
import co.touchlab.kermit.StaticConfig
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.location.LocationProvider
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.Dispatchers
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toOkioPath
import okio.SYSTEM
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.nio.file.Files
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.time.Clock

/**
 * The part of [AddonUnderTest] that is the same for every addon: its real Koin module on real files in a temporary
 * directory.
 */
@OptIn(ExperimentalPathApi::class)
public abstract class StoredAddonUnderTest(
    final override val addon: Addon,
    clock: Clock,
    extra: List<Module> = emptyList(),
) : AddonUnderTest {
    private val directory = Files.createTempDirectory("addon-test")
    private val storage = ProtectedFiles(directory.toOkioPath(), Dispatchers.IO).apply { prepare() }
    private val app = startAddon(addon, storage, clock, extra)

    /** Where the addon's files are. A test may damage them. */
    public val root: Path = storage.root

    /** Everything the addon's module binds. */
    protected val koin: Koin = app.koin

    final override val data: AddonData = koin.get(named(addon.id.value))

    override fun files(): Set<String> =
        FileSystem.SYSTEM
            .listRecursively(root)
            .filter { FileSystem.SYSTEM.metadata(it).isRegularFile }
            .map { it.relativeTo(root).toString() }
            .toSet()

    override suspend fun close() {
        storage.close()
        app.close()
        directory.deleteRecursively()
    }
}

/** One [addon] with what the shell binds for it, and without the shell. */
internal fun startAddon(
    addon: Addon,
    files: ProtectedFiles,
    clock: Clock,
    extra: List<Module> = emptyList(),
): KoinApplication {
    files.prepare()
    val shell =
        module {
            single { files }
            single { clock }
            single { Logger(StaticConfig(logWriterList = emptyList())) }
        }
    val app =
        koinApplication {
            allowOverride(false)
            modules(listOf(shell, addon.koinModule) + extra)
        }
    // A phone is always there: a test that says nothing about its location gets one that answers yes.
    if (app.koin.getOrNull<LocationProvider>() == null) app.koin.loadModules(listOf(FakeLocationProvider().module()))
    return app
}
