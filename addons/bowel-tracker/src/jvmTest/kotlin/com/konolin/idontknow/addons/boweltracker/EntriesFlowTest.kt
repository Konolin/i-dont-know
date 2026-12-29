package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.AT_HOME
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.BUILT_IN_NAMES
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.placeName
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_kind
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_location_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_kind
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_location
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_tag
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_not_medical_advice
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_label
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import com.konolin.idontknow.core.ui.resources.nav_back
import kotlinx.datetime.TimeZoneContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** The entry list and one entry, on entries that are really stored. It is Monday 7 Dec 2026, 10:00 UTC. */
@OptIn(ExperimentalTestApi::class)
class EntriesFlowTest {
    private val addon = BowelTrackerAddon()

    /** Where it is 01:00 of the same day, so that the entry's own zone shows. */
    private val elsewhere = TimeZoneContext.System.get("America/Anchorage")

    @Test
    fun `AC-1 and AC-2 the list shows what was stored with the newest first`() =
        runFlow {
            launchApp { koin ->
                koin.add(draft(5, minusDays = 400))
                koin.add(draft(10, minusDays = 3).copy(kinds = setOf(EntryKind.LONG, EntryKind.EASY)))
                koin.add(draft(7).copy(place = AT_WORK))
            }

            launchApp {
                val newest = row("Today").assertTextContains("3.5 of 5").assertTextContains("Night, Work")
                val older = row("Fri 4 Dec").assertTextContains("5 of 5").assertTextContains("Easy, Long")
                val oldest = row("2 Nov 2025").assertTextContains("2.5 of 5")
                assertTrue(newest.top() < older.top() && older.top() < oldest.top())
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-4 the list shows neither the description nor the location`() =
        runFlow {
            launchApp { koin ->
                koin.add(everything())
                row("Today")
                onNode(hasText("Test note", substring = true)).assertDoesNotExist()
                onNode(hasText("±", substring = true)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-5 and AC-50 no entries and entries that can't be read are told apart`() =
        runFlow {
            launchApp { koin ->
                waitUntilShown(Res.string.bowel_list_empty)
                assertTapTargetsAreAccessible()
                koin.add(draft(6))
                row("Today")
            }
            changeDatabase(addon.id, "UPDATE bowel_entry SET tag = 'MOON'")

            launchApp {
                waitUntilShown(Res.string.bowel_load_failed)
                onNodeWithText(getString(Res.string.bowel_list_empty)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-7 to AC-11 and AC-61 a tap on an entry shows all of it but the coordinates`() =
        runFlow {
            launchApp { koin ->
                koin.add(everything())
                row("Today").performClick()

                waitUntilShown(Res.string.bowel_line_easy_long)
                onNode(isHeading()).assertTextContains("Today")
                onNodeWithText("01:00, night").assertIsDisplayed()
                listOf("4 of 5", "Easy, Long", "Home", "Saved (±12 m)", "Test note").forEach {
                    onNodeWithText(it).performScrollTo().assertIsDisplayed()
                }
                listOf("41", "2.5").forEach { onNode(hasText(it, substring = true)).assertDoesNotExist() }
                listOf(Res.string.bowel_edit, Res.string.bowel_delete, Res.string.bowel_not_medical_advice).forEach {
                    onNodeWithText(getString(it)).performScrollTo().assertIsDisplayed()
                }
                assertTapTargetsAreAccessible()

                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                waitUntilShown(Res.string.bowel_all_entries)
            }
        }

    @Test
    fun `AC-8 to AC-10 and AC-61 what an entry doesn't have is said`() =
        runFlow {
            launchApp { koin ->
                koin.add(draft(6))
                row("Today").performClick()

                waitUntilShown(Res.string.bowel_line_none)
                waitUntilShown(Res.string.bowel_detail_no_kind)
                waitUntilShown(Res.string.bowel_detail_no_tag)
                waitUntilShown(Res.string.bowel_detail_no_location)
                waitUntilShown(Res.string.bowel_detail_no_description)
            }
        }

    @Test
    fun `AC-7 to AC-10 and AC-61 the tapped one of several entries is shown with each value after its label`() =
        runFlow {
            launchApp { koin ->
                val places = koin.get<PlaceRepository>()
                val gym = assertIs<Outcome.Success<Place.Own>>(places.add(placeName("Test gym"), BUILT_IN_NAMES)).value
                koin.add(
                    draft(5, minusDays = 3).copy(
                        kinds = setOf(EntryKind.QUICK),
                        place = gym,
                        location = EntryLocation.of(latitude = 41.0, longitude = 2.5, accuracyMeters = 30.0),
                        description = checkNotNull(EntryDescription.of("Test note")),
                    ),
                )
                koin.add(draft(10))
            }

            launchApp {
                row("Fri 4 Dec").assertTextContains("Night, Test gym").performClick()
                waitForLine(Res.string.bowel_detail_rating, "2.5 of 5")
                assertLine(Res.string.bowel_detail_kind, "Quick")
                assertLine(Res.string.bowel_tag_label, "Test gym")
                assertLine(Res.string.bowel_detail_location_label, "Saved (±30 m)")
                assertLine(Res.string.bowel_detail_description, "Test note")
                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()

                row("Today").performClick()
                waitForLine(Res.string.bowel_detail_rating, "5 of 5")
                onNodeWithText("Test note").assertDoesNotExist()
                onNodeWithText("Test gym").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-3 and AC-47 an entry keeps its own date while today is the date where the phone is`() =
        // There it is 00:00 on 8 Dec, and where the entry was logged it was 01:00 on 7 Dec.
        runFlow(phoneZone = "Pacific/Kiritimati") {
            launchApp { koin -> koin.add(draft(6)) }

            launchApp {
                row("Yesterday").assertTextContains("Night").performClick()
                waitUntilExactlyOneExists(hasText("01:00, night"), timeoutMillis = 5_000)
                onNode(isHeading()).assertTextContains("Yesterday")
            }
        }

    /** The time zone is a setting of the phone, which the app asks the system for, so no test takes the computer's. */
    private fun runFlow(
        phoneZone: String = "UTC",
        test: FlowTest.() -> Unit,
    ) {
        val before = java.util.TimeZone.getDefault()
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(phoneZone))
        try {
            runAddonFlowTest(addon, FakeClock(NOW), test)
        } finally {
            java.util.TimeZone.setDefault(before)
        }
    }

    private fun draft(
        halfPoints: Int,
        minusDays: Int = 0,
    ) = EntryDraft(occurredAt = NOW - minusDays.days, rating = rating(halfPoints))

    private fun everything() =
        draft(8).copy(
            kinds = setOf(EntryKind.LONG, EntryKind.EASY),
            place = AT_HOME,
            location = EntryLocation.of(latitude = 41.0, longitude = 2.5, accuracyMeters = 12.4),
            description = checkNotNull(EntryDescription.of("Test note")),
        )

    private suspend fun Koin.add(draft: EntryDraft) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, elsewhere))
    }

    /** The row of the only entry with this [date], once it is read. */
    private fun ComposeUiTest.row(date: String): SemanticsNodeInteraction {
        val row = hasText(date) and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        return onNode(row)
    }

    /** A line of the detail screen: what it is and its value, read out together. */
    private suspend fun line(
        label: StringResource,
        value: String,
    ) = hasText(getString(label)) and hasText(value)

    private suspend fun ComposeUiTest.waitForLine(
        label: StringResource,
        value: String,
    ) = waitUntilExactlyOneExists(line(label, value), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.assertLine(
        label: StringResource,
        value: String,
    ) {
        onNode(line(label, value)).assertExists()
    }

    private fun SemanticsNodeInteraction.top() = fetchSemanticsNode().boundsInRoot.top

    private suspend fun ComposeUiTest.waitUntilShown(text: StringResource) =
        waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)
}
