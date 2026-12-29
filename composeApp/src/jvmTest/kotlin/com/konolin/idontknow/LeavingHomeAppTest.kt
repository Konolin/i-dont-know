package com.konolin.idontknow

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.test.waitUntilNodeCount
import com.konolin.idontknow.addons.leavinghome.LeavingHomeAddon
import com.konolin.idontknow.addons.leavinghome.data.LeavingHomeDatabase
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_name
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.nav_addons
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import org.koin.core.qualifier.named
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import com.konolin.idontknow.addons.leavinghome.resources.Res as LeavingRes
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** Leaving home in the app as it ships, with the addons that are really registered. */
@OptIn(ExperimentalTestApi::class)
class LeavingHomeAppTest {
    @Test
    fun `AC-8 opening leaving home for the first time stores the two starter lists`() =
        runShellTest(*registeredAddons.toTypedArray()) {
            val databases = root / "databases"
            launchApp {
                openTab(Res.string.nav_addons)
                waitUntilShown(LeavingRes.string.leaving_name)
                // Every addon's card has an "Add", in the order the addons are registered.
                val add = getString(Res.string.addons_add)
                waitUntilNodeCount(hasText(add), registeredAddons.size)
                onAllNodesWithText(add)[registeredAddons.indexOfFirst { addon -> addon is LeavingHomeAddon }]
                    .performScrollTo()
                    .performClick()
                waitUntilShown(Res.string.addons_added)
            }
            // Adding it is not opening it.
            assertFalse(FileSystem.SYSTEM.exists(databases / "leaving-home.db"))

            launchApp {
                waitUntilShown(LeavingRes.string.leaving_room_name)
                tap(LeavingRes.string.leaving_name)
                // Only an addon's screen has a way back.
                waitUntilExactlyOneExists(hasContentDescription(getString(UiRes.string.nav_back)), 5_000)
            }
            assertContains(FileSystem.SYSTEM.list(databases).map { it.name }, "leaving-home.db")

            launchApp { koin ->
                val database = koin.get<AddonDatabaseHolder<LeavingHomeDatabase>>(named("leaving-home"))
                val lists = database.read(emptyList()) { it.lists().lists() }
                val items = database.read(emptyList()) { it.items().items() }
                assertEquals(listOf("EVERYDAY", "AWAY"), lists.map { it.starterCode })
                assertEquals(listOf(7, 10), lists.map { list -> items.count { item -> item.listId == list.id } })
            }
        }
}
