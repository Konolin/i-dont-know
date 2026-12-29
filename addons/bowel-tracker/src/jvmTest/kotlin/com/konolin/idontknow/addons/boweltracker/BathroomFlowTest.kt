package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_last_seen_never
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy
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
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.days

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

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private fun draft(
        halfPoints: Int,
        minusDays: Int = 0,
    ) = EntryDraft(occurredAt = NOW - minusDays.days, rating = rating(halfPoints))

    private suspend fun Koin.add(draft: EntryDraft) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, TimeZone.UTC))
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
