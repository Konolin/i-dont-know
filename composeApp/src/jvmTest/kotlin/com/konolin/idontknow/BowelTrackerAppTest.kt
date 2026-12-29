package com.konolin.idontknow

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_room
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.addons_no_permissions
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.remove_delete
import kotlinx.datetime.TimeZone
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Clock
import com.konolin.idontknow.addons.boweltracker.resources.Res as BowelRes
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** The bowel tracker in the app as it ships, with the addons that are really registered. */
@OptIn(ExperimentalTestApi::class)
class BowelTrackerAppTest {
    @Test
    fun `the bowel tracker can be added, opened from Home and removed with its data`() =
        runShellTest(*registeredAddons.toTypedArray()) {
            val databases = root / "databases"
            launchApp {
                openTab(Res.string.nav_addons)
                waitUntilShown(BowelRes.string.bowel_name)
                onNodeWithText(getString(BowelRes.string.bowel_description)).assertIsDisplayed()
                onNodeWithText(getString(Res.string.addons_no_permissions)).assertIsDisplayed()
                tap(Res.string.addons_add)
                waitUntilShown(Res.string.addons_added)
            }

            launchApp { koin ->
                waitUntilShown(BowelRes.string.bowel_room)
                tap(BowelRes.string.bowel_name)
                waitUntilShown(BowelRes.string.bowel_list_empty)
                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                waitUntilShown(BowelRes.string.bowel_room)

                // No screen adds an entry yet, so the data is made where the form will make it.
                val draft = EntryDraft(occurredAt = Clock.System.now(), rating = checkNotNull(Rating.ofHalfPoints(6)))
                assertIs<Outcome.Success<*>>(koin.get<BowelEntryRepository>().add(draft, TimeZone.UTC))
            }
            assertContains(FileSystem.SYSTEM.list(databases).map { it.name }, "bowel-tracker.db")

            launchApp {
                openTab(Res.string.nav_addons)
                tap(Res.string.addons_remove)
                tap(Res.string.remove_delete)
                waitUntilShown(Res.string.addons_add)
                openTab(Res.string.nav_home)
                waitUntilShown(Res.string.home_empty)
            }
            assertEquals(emptyList(), FileSystem.SYSTEM.list(databases))
        }
}
