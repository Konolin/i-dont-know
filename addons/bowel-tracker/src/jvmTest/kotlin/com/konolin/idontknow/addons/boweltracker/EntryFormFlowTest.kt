package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_keep_editing
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_ask
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_picker_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_8
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_9
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_in_future
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import com.konolin.idontknow.core.ui.resources.nav_back
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZoneContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** Adding and editing an entry on the form, down to the database file. It is Monday 7 Dec 2026, 10:00 UTC. */
@OptIn(ExperimentalTestApi::class)
class EntryFormFlowTest {
    private val addon = BowelTrackerAddon()
    private val clock = FakeClock(NOW + 37.seconds)

    /** Where it is 01:00 of the same day, so that the entry's own zone shows. */
    private val elsewhere = TimeZoneContext.System.get("America/Anchorage")

    @Test
    fun `AC-12 AC-22 and AC-49 an entry is stored as it was filled in, with the time the form opened at`() =
        runFlow {
            launchApp {
                openForm()
                shown(Res.string.bowel_form_add_title)
                shown(Res.string.bowel_rating_none)
                shown(Res.string.bowel_line_ask)
                button(Res.string.bowel_save).assertIsNotEnabled()

                // AC-16, AC-17 and AC-70: the first step down starts from a full roll.
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                shown(Res.string.bowel_rating_9)
                onNodeWithText("Roll left: 4.5 of 5").assertExists()
                button(Res.string.bowel_save).assertIsEnabled()
                // AC-62 and AC-71.
                tap(Res.string.bowel_kind_long)
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_line_easy_long)
                tap(Res.string.bowel_tag_home)
                onNode(hasSetTextAction()).performScrollTo().performTextInput("Test note")
                assertTapTargetsAreAccessible()

                // Later than the form opened: the entry keeps the time it opened at, and it isn't checked.
                clock.time -= 1.hours
                button(Res.string.bowel_save).performClick()
                shown(Res.string.bowel_all_entries)
                waitUntilExactlyOneExists(hasText("4.5 of 5") and hasClickAction(), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertEquals(NOW + 37.seconds, entry.occurredAt)
                assertEquals(rating(9), entry.rating)
                assertEquals(setOf(EntryKind.EASY, EntryKind.LONG), entry.kinds)
                assertEquals("Test note", entry.description.value)
            }
        }

    @Test
    fun `AC-22 a second tap on save stores nothing more`() =
        runFlow {
            launchApp {
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performClick()
                val save = button(Res.string.bowel_save)
                mainClock.autoAdvance = false
                save.performClick()
                save.performClick()
                mainClock.autoAdvance = true
                shown(Res.string.bowel_all_entries)
            }

            launchApp { koin -> assertEquals(1, koin.entries().size) }
        }

    @Test
    fun `AC-23 a refused write keeps the form with every value`() =
        runFlow {
            launchApp { koin ->
                // So that the database is there.
                val draft = EntryDraft(occurredAt = NOW, rating = rating(2))
                assertIs<Outcome.Success<*>>(koin.get<BowelEntryRepository>().add(draft, elsewhere))
            }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_entry BEGIN SELECT RAISE(ABORT, 'full'); END",
            )

            launchApp {
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                tap(Res.string.bowel_kind_easy)
                button(Res.string.bowel_save).performClick()

                shown(Res.string.bowel_save_failed)
                shown(Res.string.bowel_form_add_title)
                shown(Res.string.bowel_line_easy)
                onNodeWithText("Roll left: 4.5 of 5").assertExists()
                button(Res.string.bowel_save).assertIsEnabled()
            }

            launchApp { koin -> assertEquals(1, koin.entries().size) }
        }

    @Test
    fun `AC-15 a time that is still to come is refused`() =
        runFlow {
            launchApp { koin ->
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performClick()
                tap(Res.string.bowel_date_change)
                waitUntilExactlyOneExists(hasText("December 8, 2026", substring = true), timeoutMillis = 5_000)
                onNode(hasText("December 8, 2026", substring = true)).performClick()
                onNodeWithText(getString(Res.string.bowel_picker_done)).performClick()

                button(Res.string.bowel_save).performClick()

                onNodeWithText(getString(Res.string.bowel_time_in_future)).assertExists()
                shown(Res.string.bowel_form_add_title)
                assertEquals(emptyList(), koin.entries())
            }
        }

    @Test
    fun `AC-26 leaving a changed form asks first`() =
        runFlow {
            launchApp { koin ->
                openForm()
                // Nothing changed: back leaves at once.
                pressBack()
                shown(Res.string.bowel_all_entries)

                openForm()
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_line_easy)
                pressBack()
                shown(Res.string.bowel_discard_title)
                onNodeWithText(getString(Res.string.bowel_keep_editing)).performClick()
                shown(Res.string.bowel_form_add_title)

                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                onNodeWithText(getString(Res.string.bowel_discard)).performClick()
                shown(Res.string.bowel_all_entries)
                assertEquals(emptyList(), koin.entries())

                // AC-71: what was picked on the discarded form is gone.
                openForm()
                shown(Res.string.bowel_line_ask)
                tap(Res.string.bowel_kind_easy)
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_line_none)
                // Back where it started, so there is nothing to discard.
                pressBack()
                shown(Res.string.bowel_all_entries)
            }
        }

    @Test
    fun `AC-21 the notes take no more than 500 characters`() =
        runFlow {
            launchApp {
                openForm()
                onNode(hasSetTextAction()).performScrollTo().performTextInput("a".repeat(510))
                onNodeWithText("500 / 500").assertExists()
                onNode(hasSetTextAction()).performTextInput("b")
                onNode(hasSetTextAction()).assertTextContains("a".repeat(500))
            }
        }

    @Test
    fun `AC-24 AC-25 and AC-72 an entry is edited in its own time zone`() =
        runFlow {
            launchApp { koin ->
                val draft = EntryDraft(occurredAt = NOW, rating = rating(8), kinds = setOf(EntryKind.EASY))
                assertIs<Outcome.Success<*>>(koin.get<BowelEntryRepository>().add(draft, elsewhere))
            }

            launchApp {
                openDetail()
                tap(Res.string.bowel_edit)
                shown(Res.string.bowel_form_edit_title)
                shown(Res.string.bowel_rating_8)
                onNodeWithText("Today, 01:00").assertExists()
                clock.time += 1.hours
                onNode(hasSetTextAction()).performScrollTo().performTextInput("Edited note")

                button(Res.string.bowel_save).performClick()

                waitUntilExactlyOneExists(hasText("Edited note"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertEquals("Edited note", entry.description.value)
                assertEquals(NOW, entry.occurredAt)
                assertEquals(elsewhere.id, entry.timeZoneId)
                assertEquals(setOf(EntryKind.EASY), entry.kinds)
                assertEquals(NOW + 37.seconds + 1.hours, entry.updatedAt)
            }
        }

    @Test
    fun `AC-6 a pull of 60 dp on the list opens the form, a shorter one doesn't`() =
        runFlow {
            launchApp {
                shown(Res.string.bowel_list_empty)
                pull(dp = 40)
                onAllNodesWithText(getString(Res.string.bowel_form_add_title)).assertCountEquals(0)

                pull(dp = 120)
                shown(Res.string.bowel_form_add_title)
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) = withPhoneIn("UTC") { runAddonFlowTest(addon, clock, test) }

    private suspend fun Koin.entries(): List<BowelEntry> {
        val entries = get<BowelEntryRepository>().entries.first()
        return assertIs<Outcome.Success<List<BowelEntry>>>(entries).value
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(Res.string.bowel_pull)
        shown(Res.string.bowel_rating_none)
    }

    private fun ComposeUiTest.openDetail() {
        val row = hasText("Today") and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        onNode(row).performClick()
    }

    private suspend fun ComposeUiTest.shown(text: StringResource) =
        waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.button(text: StringResource) =
        onNode(hasText(getString(text)) and hasClickAction())

    /** Taps a button or a choice, once it is there. */
    private suspend fun ComposeUiTest.tap(text: StringResource) {
        val button = hasText(getString(text)) and hasClickAction()
        waitUntilExactlyOneExists(button, timeoutMillis = 5_000)
        val node = onNode(button)
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    private suspend fun ComposeUiTest.pull(dp: Int) {
        val label = getString(Res.string.bowel_pull)
        onNodeWithText(label).performTouchInput {
            val start = Offset(centerX, centerY)
            // Plus what the touch needs to count as a drag.
            swipe(start, start + Offset(0f, dp.toFloat() * density + viewConfiguration.touchSlop), 500)
        }
    }
}
