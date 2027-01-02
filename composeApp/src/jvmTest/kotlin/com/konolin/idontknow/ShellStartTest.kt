package com.konolin.idontknow

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.location.LocationProvider
import com.konolin.idontknow.core.storage.AddedAddonsRepository
import com.konolin.idontknow.core.storage.ProtectedFiles
import com.konolin.idontknow.core.storage.SaveResult
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FakeLocationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.koin.core.error.DefinitionOverrideException
import org.koin.core.qualifier.named
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ShellStartTest {
    @get:Rule
    val directory = TemporaryFolder()

    @Test
    fun `each addon gets its own data`() {
        val first = FakeAddon(1)
        val second = FakeAddon(2)

        val koin = start(first, second).koin

        assertSame(first.data, koin.get<AddonData>(named("fake-addon-1")))
        assertSame(second.data, koin.get<AddonData>(named("fake-addon-2")))
    }

    @Test
    fun `two addons with the same id stop the app at start`() {
        assertFailsWith<DefinitionOverrideException> {
            start(FakeAddon(1), FakeAddon(number = 2, id = FakeAddon(1).id))
        }
    }

    @Test
    fun `the first message reaches the log file on a new phone`() {
        start(FakeAddon(1)).koin.get<Logger>().i { "added: fake-addon-1" }

        val log = (root / "logs" / "app.log").toFile().readText()
        assertTrue(log.endsWith("Info app added: fake-addon-1\n"), log)
    }

    @Test
    fun `the app starts when its directory can't be created and works once it can`() =
        runTest {
            val inTheWay = root.toFile().apply { writeText("not a directory") }
            val addedAddons = start(FakeAddon(1)).koin.get<AddedAddonsRepository>()
            assertEquals(SaveResult.FAILED, addedAddons.add(AddonId("fake-addon-1")))

            inTheWay.delete()

            assertEquals(SaveResult.SAVED, addedAddons.add(AddonId("fake-addon-1")))
        }

    private val root get() = directory.root.toOkioPath() / "app"

    @Test
    fun `the app reads the location that it is started with`() {
        val phone = FakeLocationProvider()

        val app = startShell(ProtectedFiles(root, Dispatchers.IO), location = phone.module())

        assertSame(phone, app.koin.get<LocationProvider>())
        app.close()
    }

    private fun start(vararg addons: FakeAddon) = startShell(ProtectedFiles(root, Dispatchers.IO), addons.toList())
}
