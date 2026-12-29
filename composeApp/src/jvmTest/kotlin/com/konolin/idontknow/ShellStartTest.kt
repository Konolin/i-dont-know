package com.konolin.idontknow

import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.storage.ProtectedFiles
import com.konolin.idontknow.core.testing.FakeAddon
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.koin.core.error.DefinitionOverrideException
import org.koin.core.qualifier.named
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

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

    private fun start(vararg addons: FakeAddon) =
        startShell(ProtectedFiles(directory.root.toOkioPath()), Dispatchers.IO, addons.toList())
}
