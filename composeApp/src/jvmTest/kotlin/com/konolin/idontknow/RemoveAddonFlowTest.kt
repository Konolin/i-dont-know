package com.konolin.idontknow

import androidx.compose.ui.test.ExperimentalTestApi
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.remove_delete
import com.konolin.idontknow.resources.remove_delete_failed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RemoveAddonFlowTest {
    @Test
    fun `AC-21 an addon whose data can't be deleted is still added after a restart`() {
        // No real file refuses to be deleted on every system.
        val addon = FakeAddon().apply { data.deleteAnswer = DeleteResult.Failure(AddonDataFailure.STORAGE) }
        runShellTest(addon) {
            launchApp { koin ->
                koin.addToHouse(addon)
                openTab(Res.string.nav_addons)
                waitUntilShown(Res.string.addons_remove)
                tap(Res.string.addons_remove)
                tap(Res.string.remove_delete)
                waitUntilShown(Res.string.remove_delete_failed)
            }

            launchApp { waitUntilShown(addon.displayName) }
        }
    }
}
