package com.konolin.idontknow

import androidx.compose.ui.test.ExperimentalTestApi
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_list_reset
import okio.FileSystem
import okio.SYSTEM
import kotlin.test.Test
import kotlin.test.assertEquals

/** Starting the app on what an earlier start left behind. */
@OptIn(ExperimentalTestApi::class)
class StartFlowTest {
    private val addon = FakeAddon()

    @Test
    fun `AC-44 a corrupt list starts an empty house, says so and leaves the addon's data alone`() =
        runShellTest(addon) {
            val database = root / "databases" / "fake-addon-1.db"
            launchApp { koin ->
                koin.addToHouse(addon)
                waitUntilShown(addon.displayName)
            }
            FileSystem.SYSTEM.write(database) { writeUtf8("Test record 1") }
            FileSystem.SYSTEM.write(root / "added-addons.json") { writeUtf8("[\"fake-") }

            launchApp {
                waitUntilShown(Res.string.home_list_reset)
                waitUntilShown(Res.string.home_empty)
            }

            assertEquals("Test record 1", FileSystem.SYSTEM.read(database) { readUtf8() })
        }
}
