package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilNodeCount
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_add
import com.konolin.idontknow.addons.boweltracker.resources.bowel_capability_location
import com.konolin.idontknow.addons.boweltracker.resources.bowel_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_ask
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_10
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_room
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.nav_add
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.quick_add_title
import com.konolin.idontknow.resources.remove_delete
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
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
                onNodeWithText(getString(BowelRes.string.bowel_capability_location)).assertIsDisplayed()
                // Every addon's card has an "Add"; the bowel tracker is registered first, so its card is on top.
                val add = getString(Res.string.addons_add)
                waitUntilNodeCount(hasText(add), registeredAddons.size)
                onAllNodesWithText(add).onFirst().performClick()
                waitUntilShown(Res.string.addons_added)
            }

            launchApp { koin ->
                waitUntilShown(BowelRes.string.bowel_room)
                tap(BowelRes.string.bowel_name)
                waitUntilShown(BowelRes.string.bowel_list_empty)
                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                waitUntilShown(BowelRes.string.bowel_room)

                // The data is made without the form, which has its own tests below.
                val draft = EntryDraft(occurredAt = Clock.System.now(), rating = checkNotNull(Rating.ofHalfPoints(6)))
                assertIs<Outcome.Success<*>>(koin.get<BowelEntryRepository>().add(draft, TimeZone.UTC))
            }
            assertContains(FileSystem.SYSTEM.list(databases).map { it.name }, "bowel-tracker.db")

            launchApp {
                openTab(Res.string.nav_addons)
                tap(Res.string.addons_remove)
                tap(Res.string.remove_delete)
                waitUntilNodeCount(hasText(getString(Res.string.addons_add)), registeredAddons.size)
                openTab(Res.string.nav_home)
                waitUntilShown(Res.string.home_empty)
            }
            assertEquals(emptyList(), FileSystem.SYSTEM.list(databases))
        }

    @Test
    fun `AC-52 and AC-22 quick add opens a new entry, and saving returns to where it was asked for`() =
        runShellTest(*registeredAddons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(*registeredAddons.toTypedArray())
                openTab(Res.string.nav_settings)

                // Twice: the second form starts empty again. The first full roll brings a trophy (001 AC-74).
                repeat(2) { time ->
                    openNewEntry()
                    onNodeWithContentDescription(getString(BowelRes.string.bowel_rating_more)).performClick()
                    tap(BowelRes.string.bowel_save)
                    waitUntilGone(BowelRes.string.bowel_save)
                    if (time == 0) {
                        waitUntilShown(BowelRes.string.bowel_trophy_ghost_wipe)
                        tap(BowelRes.string.bowel_found_done)
                        waitUntilGone(BowelRes.string.bowel_found_done)
                    }
                    onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsSelected()
                }
            }

            launchApp { koin -> assertEquals(2, koin.entryCount()) }
        }

    @Test
    fun `AC-91 the drawing and the save button stay while the fields scroll`() =
        runShellTest(*registeredAddons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(*registeredAddons.toTypedArray())
                openNewEntry()
                val save = onNodeWithText(getString(BowelRes.string.bowel_save))
                val duckLine = onNodeWithText(getString(BowelRes.string.bowel_line_ask))
                val before = listOf(save, duckLine).map { it.fetchSemanticsNode().positionInRoot }
                onNode(hasSetTextAction()).assertIsNotDisplayed()

                onNode(hasSetTextAction()).performScrollTo().assertIsDisplayed()

                save.assertIsDisplayed()
                duckLine.assertIsDisplayed()
                assertEquals(before, listOf(save, duckLine).map { it.fetchSemanticsNode().positionInRoot })
            }
        }

    @Test
    fun `AC-91 with large text the whole form scrolls and can still be saved`() =
        runShellTest(*registeredAddons.toTypedArray(), fontScale = 2f) {
            launchApp { koin ->
                koin.addToHouse(*registeredAddons.toTypedArray())
                openNewEntry()
                val save = onNodeWithText(getString(BowelRes.string.bowel_save))
                save.assertIsNotDisplayed()
                onNodeWithContentDescription(getString(BowelRes.string.bowel_rating_more))
                    .performScrollTo()
                    .performClick()

                save.performScrollTo().assertIsDisplayed()
                onNodeWithText(getString(BowelRes.string.bowel_rating_10)).assertIsNotDisplayed()
                save.performClick()
                waitUntilGone(BowelRes.string.bowel_save)
            }

            launchApp { koin -> assertEquals(1, koin.entryCount()) }
        }

    /** Opens the form with the quick action, as Home's button does. */
    private suspend fun ComposeUiTest.openNewEntry() {
        onNodeWithContentDescription(getString(Res.string.nav_add)).performClick()
        waitUntilShown(Res.string.quick_add_title)
        waitForIdle()
        tap(BowelRes.string.bowel_add)
        waitUntilShown(BowelRes.string.bowel_rating_none)
    }

    private suspend fun ComposeUiTest.waitUntilGone(text: StringResource) {
        val shown = hasText(getString(text))
        waitUntil(timeoutMillis = 5_000) { onAllNodes(shown).fetchSemanticsNodes().isEmpty() }
    }

    private suspend fun Koin.entryCount(): Int {
        val entries = get<BowelEntryRepository>().entries.first()
        return assertIs<Outcome.Success<List<*>>>(entries).value.size
    }
}
