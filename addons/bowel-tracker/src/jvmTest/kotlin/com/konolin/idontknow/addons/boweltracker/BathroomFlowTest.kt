package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.Dp
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_never
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

/** The room, on entries that are really stored. It is Monday 7 Dec 2026, 10:00 UTC. */
@OptIn(ExperimentalTestApi::class)
class BathroomFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-5 AC-54 AC-56 and AC-59 without entries the room says so and the duck says hello`() =
        runFlow {
            launchApp {
                shown(Res.string.bowel_list_empty)
                shown(Res.string.bowel_last_seen_never)
                shown(Res.string.bowel_duck_classic_hello)
                shown(Res.string.bowel_pull)
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-4 AC-56 and AC-57 the room shows the newest entry, without its notes, and leads to the list`() =
        runFlow {
            launchApp { koin ->
                koin.add(draft(2, minusDays = 1))
                koin.add(
                    draft(7).copy(
                        place = AT_WORK,
                        description = checkNotNull(EntryDescription.of("Test note")),
                    ),
                )
            }

            launchApp {
                waitUntilExactlyOneExists(hasText("Last seen today, 10:00"), timeoutMillis = 5_000)
                val card = hasContentDescription("3.5 of 5") and hasClickAction()
                waitUntilExactlyOneExists(card, timeoutMillis = 5_000)
                onNode(card).assertTextContains("Today").assertTextContains("Morning, Work")
                onNode(hasText("Test note", substring = true)).assertDoesNotExist()
                // The duck talks about an entry only when it is saved in this visit.
                shown(Res.string.bowel_duck_classic_hello)
                openList()
                waitUntilExactlyOneExists(hasText("Yesterday"), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-56 an older entry is dated`() =
        runFlow {
            launchApp { koin -> koin.add(draft(6, minusDays = 3)) }

            launchApp {
                waitUntilExactlyOneExists(hasText("Last seen Fri 4 Dec"), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-55 and AC-59 the paper opens the form and the duck answers the entry saved from it`() =
        runFlow {
            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                pull(dp = 40)
                onNodeWithText(getString(Res.string.bowel_form_add_title)).assertDoesNotExist()

                pull(dp = 61)
                shown(Res.string.bowel_form_add_title)
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performClick()
                val easy = hasText(getString(Res.string.bowel_kind_easy)) and hasClickAction()
                onNode(easy).performClick()
                waitForIdle()
                onNode(hasText(getString(Res.string.bowel_save)) and hasClickAction()).performClick()

                // The form's duck says the same line, so the form has to be gone first.
                waitUntilExactlyOneExists(hasText("Last seen today, 10:00"), timeoutMillis = 5_000)
                shown(Res.string.bowel_line_easy)
            }

            // A new visit greets again.
            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                onNodeWithText(getString(Res.string.bowel_pull)).performClick()
                shown(Res.string.bowel_form_add_title)
                waitForIdle()
                pressBack()
                shown(Res.string.bowel_duck_classic_hello)
            }
        }

    @Test
    fun `AC-56 back in the app the next day the entry is yesterday's, at the time where it was entered`() {
        val clock = FakeClock(NOW)
        runFlow(clock) {
            // 10:00 UTC is 19:00 in Tokyo.
            launchApp { koin -> koin.add(draft(6), TimeZoneContext.System.get("Asia/Tokyo")) }

            launchApp {
                waitUntilExactlyOneExists(hasText("Last seen today, 19:00"), timeoutMillis = 5_000)
                leaveApp()
                stayAway()
                clock.time += 1.days
                returnToApp()
                waitUntilExactlyOneExists(hasText("Last seen yesterday, 19:00"), timeoutMillis = 5_000)
            }
        }
    }

    @Test
    fun `AC-59 the duck still answers an entry saved after more than 5 seconds on the form`() =
        runFlow {
            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                onNodeWithText(getString(Res.string.bowel_pull)).performClick()
                shown(Res.string.bowel_form_add_title)
                stayAway()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performClick()
                waitForIdle()
                onNode(hasText(getString(Res.string.bowel_save)) and hasClickAction()).performClick()

                shown(Res.string.bowel_line_none)
                onNodeWithText(getString(Res.string.bowel_duck_classic_hello)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-57 and AC-59 the duck answers the entry saved last, older as it is, until that one is deleted`() =
        runFlow {
            launchApp { koin -> koin.add(draft(4)) }

            launchApp { koin ->
                val card = hasContentDescription("2 of 5") and hasClickAction()
                shown(Res.string.bowel_duck_classic_hello)
                koin.add(draft(8, minusDays = 3).copy(kinds = setOf(EntryKind.EASY)))
                shown(Res.string.bowel_line_easy)
                val last = koin.add(draft(8, minusDays = 2).copy(kinds = setOf(EntryKind.HARD)))
                shown(Res.string.bowel_line_hard)
                // Neither of them is the latest entry.
                waitUntilExactlyOneExists(card, timeoutMillis = 5_000)

                assertNull(koin.get<BowelEntryRepository>().delete(last))
                shown(Res.string.bowel_duck_classic_hello)
                waitUntilExactlyOneExists(card, timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-58 the wall roll has the size of the latest entry's rating, and is full without one`() =
        runFlow {
            // A smaller roll is narrower, so its paper hangs further to the right.
            var full: Dp? = null
            launchApp { koin ->
                shown(Res.string.bowel_list_empty)
                val withoutEntries = paperLeft()
                full = withoutEntries

                koin.add(draft(0, minusDays = 1))
                waitUntilExactlyOneExists(hasContentDescription("0 of 5"), timeoutMillis = 5_000)
                assertTrue(paperLeft() > withoutEntries)

                koin.add(draft(10))
                waitUntilExactlyOneExists(hasContentDescription("5 of 5"), timeoutMillis = 5_000)
                assertEquals(withoutEntries, paperLeft())

                // Saved last, but not the latest entry.
                koin.add(draft(0, minusDays = 3))
                waitForIdle()
                assertEquals(withoutEntries, paperLeft())
                koin.add(draft(0))
            }
            changeDatabase(addon.id, "UPDATE bowel_entry SET tag = 'MOON'")

            launchApp {
                shown(Res.string.bowel_load_failed)
                assertEquals(full, paperLeft())
            }
        }

    @Test
    fun `AC-50 entries that can't be read are not called none`() =
        runFlow {
            launchApp { koin -> koin.add(draft(6)) }
            changeDatabase(addon.id, "UPDATE bowel_entry SET tag = 'MOON'")

            launchApp {
                shown(Res.string.bowel_load_failed)
                shown(Res.string.bowel_duck_classic_hello)
                onNodeWithText(getString(Res.string.bowel_list_empty)).assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_last_seen_never)).assertDoesNotExist()
            }
        }

    private fun runFlow(
        clock: FakeClock = FakeClock(NOW),
        test: FlowTest.() -> Unit,
    ) = withPhoneIn("UTC") { runAddonFlowTest(addon, clock, test) }

    private fun draft(
        halfPoints: Int,
        minusDays: Int = 0,
    ) = EntryDraft(occurredAt = NOW - minusDays.days, rating = rating(halfPoints))

    private suspend fun Koin.add(
        draft: EntryDraft,
        zone: TimeZone = TimeZone.UTC,
    ): Uuid = assertIs<Outcome.Success<Uuid>>(get<BowelEntryRepository>().add(draft, zone)).value

    /** More than the 5 seconds after which a screen that isn't shown stops reading, on the main dispatcher's time. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun ComposeUiTest.stayAway() {
        waitForIdle()
        // A new test dispatcher shares the time of the one that stands in for the main dispatcher.
        val main = UnconfinedTestDispatcher().scheduler
        runOnIdle {
            main.advanceTimeBy(6.seconds)
            main.runCurrent()
        }
    }

    private suspend fun ComposeUiTest.paperLeft(): Dp {
        waitForIdle()
        return onNodeWithText(getString(Res.string.bowel_pull)).getUnclippedBoundsInRoot().left
    }

    private suspend fun ComposeUiTest.shown(text: StringResource) =
        waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.pull(dp: Int) {
        val label = getString(Res.string.bowel_pull)
        onNodeWithText(label).performTouchInput {
            val start = Offset(centerX, centerY)
            // Plus what the touch needs to count as a drag.
            swipe(start, start + Offset(0f, dp.toFloat() * density + viewConfiguration.touchSlop), 500)
        }
    }
}
