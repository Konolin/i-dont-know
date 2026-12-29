package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_guess
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_10
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_unset
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_ask
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_number
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** How long the user sat and what came out, from the form to the database file and back onto the detail screen. */
@OptIn(ExperimentalTestApi::class)
class SittingFlowTest {
    private val addon = BowelTrackerAddon()

    private class Type(
        val name: StringResource,
        val looks: StringResource,
        val line: StringResource,
    )

    /** In the order of the scale, as the spec's table of the types has them. */
    private val types =
        listOf(
            Type(Res.string.bowel_type_1, Res.string.bowel_type_1_looks, Res.string.bowel_type_1_line),
            Type(Res.string.bowel_type_2, Res.string.bowel_type_2_looks, Res.string.bowel_type_2_line),
            Type(Res.string.bowel_type_3, Res.string.bowel_type_3_looks, Res.string.bowel_type_3_line),
            Type(Res.string.bowel_type_4, Res.string.bowel_type_4_looks, Res.string.bowel_type_4_line),
            Type(Res.string.bowel_type_5, Res.string.bowel_type_5_looks, Res.string.bowel_type_5_line),
            Type(Res.string.bowel_type_6, Res.string.bowel_type_6_looks, Res.string.bowel_type_6_line),
            Type(Res.string.bowel_type_7, Res.string.bowel_type_7_looks, Res.string.bowel_type_7_line),
        )

    @Test
    fun `AC-84 AC-86 and AC-89 the guess follows the kinds and is saved with the type that was picked`() =
        runFlow {
            launchApp {
                openForm()
                minutes(8)
                shown(Res.string.bowel_sat_guess)
                tap(Res.string.bowel_kind_long)
                minutes(20)
                tap(Res.string.bowel_kind_easy)
                minutes(14)
                queue(5)

                openTypes()
                shown(Res.string.bowel_type_ask)
                onNode(typeRow(Res.string.bowel_type_4)).performScrollTo().performClick()
                // AC-90: picking closes it, and the button says what was picked.
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_type_1)), timeoutMillis = 5_000)
                shown(Res.string.bowel_type_4)
                assertTapTargetsAreAccessible()

                // Open again, it has the picked one marked and says its line.
                openTypes()
                shown(Res.string.bowel_type_4_line)
                onNode(typeRow(Res.string.bowel_type_4)).assertIsSelected()
                pressBack()
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_type_1)), timeoutMillis = 5_000)
                save()
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertEquals(Minutes.of(14), entry.minutes)
                assertEquals(StoolType.SOFT_SERVE, entry.stoolType)

                openDetail()
                waitUntilExactlyOneExists(hasText("Sat for") and hasText("14 min"), timeoutMillis = 5_000)
                onNode(hasText("What came out") and hasText("Soft serve, type 4")).assertExists()
            }
        }

    @Test
    fun `AC-83 and AC-87 minutes the user set stay theirs, and can be taken away again`() =
        runFlow {
            launchApp {
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_sat_more)).performScrollTo().performClick()
                minutes(9)
                shown(Res.string.bowel_sat_line_10)
                shown(Res.string.bowel_sat_hint)
                // AC-86: no more guessing.
                tap(Res.string.bowel_kind_long)
                minutes(9)

                repeat(7) { less() }
                minutes(2)
                shown(Res.string.bowel_sat_line_2)
                queue(1)
                less()
                less()
                shown(Res.string.bowel_sat_unset)
                queue(0)
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_sat_unset)
                less()
                minutes(8)
                repeat(8) { less() }
                shown(Res.string.bowel_sat_unset)
                save()
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertNull(entry.minutes)
                assertNull(entry.stoolType)

                openDetail()
                waitUntilExactlyOneExists(hasText("Sat for") and hasText("Not noted"), timeoutMillis = 5_000)
                onNode(hasText("What came out") and hasText("Didn't look")).assertExists()
            }
        }

    @Test
    fun `AC-83 holding a button goes on until it is let go`() =
        runFlow {
            launchApp {
                openForm()
                val more = onNodeWithContentDescription(getString(Res.string.bowel_sat_more))
                more.performScrollTo()
                more.performTouchInput { down(center) }
                mainClock.advanceTimeBy(2_000)
                more.performTouchInput { up() }
                waitForIdle()
                save()
            }

            launchApp { koin ->
                // From 8, about twenty steps in two seconds.
                val saved = checkNotNull(koin.entries().single().minutes).value
                assertTrue(saved in 20..32, "was $saved")
            }
        }

    @Test
    fun `AC-83 a held minus stops once the minutes are gone`() =
        runFlow {
            launchApp {
                openForm()
                val less = onNodeWithContentDescription(getString(Res.string.bowel_sat_less))
                less.performScrollTo()
                less.performTouchInput { down(center) }
                mainClock.advanceTimeBy(3_000)
                less.performTouchInput { up() }
                waitForIdle()
                shown(Res.string.bowel_sat_unset)
                onNodeWithText(getString(Res.string.bowel_sat_unset)).assertExists()
                // The next tap counts as usual.
                less()
                minutes(8)
            }
        }

    @Test
    fun `AC-90 a tap beside the list closes it`() =
        runFlow {
            launchApp {
                openForm()
                openTypes()
                val row = onNode(typeRow(Res.string.bowel_type_1))
                row.performScrollTo()
                row.performTouchInput { click(Offset(-10f, centerY)) }
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_type_1)), timeoutMillis = 5_000)
                // The list is gone and the form is still there.
                onNodeWithText(getString(Res.string.bowel_rating_none)).assertExists()
            }
        }

    @Test
    fun `AC-86 an edited entry keeps what it has and is not guessed again`() =
        runFlow {
            launchApp { koin ->
                koin.add(EntryDraft(occurredAt = NOW, rating = rating(8), stoolType = StoolType.SOUP))
            }

            launchApp {
                openDetail()
                tap(Res.string.bowel_edit)
                shown(Res.string.bowel_form_edit_title)
                waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
                shown(Res.string.bowel_sat_unset)
                tap(Res.string.bowel_kind_long)
                shown(Res.string.bowel_sat_unset)
                // AC-90: "Didn't look" takes the type away.
                openTypes()
                onNode(
                    hasText(getString(Res.string.bowel_type_none)) and hasClickAction(),
                ).performScrollTo().performClick()
                shown(Res.string.bowel_type_none)
                save()
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertNull(entry.minutes)
                assertNull(entry.stoolType)
            }
        }

    @Test
    fun `AC-86 an edited entry shows its own minutes and type`() =
        runFlow {
            launchApp { koin ->
                val minutes = Minutes.of(40)
                koin.add(EntryDraft(NOW, rating(8), stoolType = StoolType.GRAVEL, minutes = minutes))
            }

            launchApp {
                openDetail()
                tap(Res.string.bowel_edit)
                shown(Res.string.bowel_form_edit_title)
                waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
                minutes(40)
                shown(Res.string.bowel_sat_hint)
                shown(Res.string.bowel_type_1)
                tap(Res.string.bowel_kind_long)
                minutes(40)
            }
        }

    @Test
    fun `AC-86 with the guess turned off a new entry starts without minutes`() =
        runFlow {
            launchApp { koin ->
                assertNull(koin.get<BowelSettingsRepository>().change { it.copy(guessMinutes = false) })
            }

            launchApp {
                openForm()
                shown(Res.string.bowel_sat_unset)
                shown(Res.string.bowel_sat_hint)
                tap(Res.string.bowel_kind_long)
                shown(Res.string.bowel_sat_unset)
            }
        }

    @Test
    fun `AC-89 the seven types stand in order with their words, and the waiter says the line of the picked one`() =
        runFlow {
            launchApp {
                openForm()
                openTypes()
                assertEquals(
                    types.mapIndexed { index, type ->
                        listOf(
                            getString(type.name),
                            getString(type.looks),
                            getString(Res.string.bowel_type_number, index + 1),
                        )
                    } + listOf(listOf(getString(Res.string.bowel_type_none))),
                    typeRows(),
                )
                assertTapTargetsAreAccessible()
                pressBack()
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_type_1)), timeoutMillis = 5_000)

                types.forEach { type ->
                    openTypes()
                    onNode(typeRow(type.name)).performScrollTo().performClick()
                    waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                    shown(type.name)

                    openTypes()
                    shown(type.line)
                    onNode(typeRow(type.name)).assertIsSelected()
                    pressBack()
                    waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                }

                openTypes()
                val none = hasText(getString(Res.string.bowel_type_none)) and isSelectable()
                onNode(none).performScrollTo().performClick()
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                openTypes()
                shown(Res.string.bowel_type_ask)
                onNode(none).assertIsSelected()
            }
        }

    @Test
    fun `AC-26 changed minutes alone or a changed type alone ask before leaving`() =
        runFlow {
            launchApp { koin -> koin.add(EntryDraft(occurredAt = NOW, rating = rating(8))) }

            launchApp {
                openDetail()
                tap(Res.string.bowel_edit)
                shown(Res.string.bowel_form_edit_title)
                waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
                openTypes()
                onNode(typeRow(Res.string.bowel_type_4)).performScrollTo().performClick()
                shown(Res.string.bowel_type_4)
                // Back goes by what the screen shows, so the screen has to have caught up with the taps.
                waitForIdle()
                pressBack()
                shown(Res.string.bowel_discard_title)
                onNodeWithText(getString(Res.string.bowel_discard)).performClick()
                shown(Res.string.bowel_edit)

                tap(Res.string.bowel_edit)
                shown(Res.string.bowel_form_edit_title)
                waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
                onNodeWithContentDescription(getString(Res.string.bowel_sat_more)).performScrollTo().performClick()
                minutes(8)
                waitForIdle()
                pressBack()
                shown(Res.string.bowel_discard_title)
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private suspend fun Koin.add(draft: EntryDraft) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, TimeZone.UTC))
    }

    private suspend fun Koin.entries(): List<BowelEntry> {
        val entries = get<BowelEntryRepository>().entries.first()
        return assertIs<Outcome.Success<List<BowelEntry>>>(entries).value
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(Res.string.bowel_pull)
        shown(Res.string.bowel_rating_none)
    }

    private suspend fun ComposeUiTest.openDetail() {
        openList()
        val row = hasText("Today") and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        onNode(row).performClick()
    }

    private suspend fun ComposeUiTest.openTypes() {
        val button = hasText("What came out", substring = true) and hasClickAction()
        onNode(button).performScrollTo().performClick()
        // The row, because the button says "Gravel" too once that is picked.
        waitUntilExactlyOneExists(typeRow(Res.string.bowel_type_1), timeoutMillis = 5_000)
    }

    /** What the popover offers, from top to bottom, each with all that is written on it. */
    private fun ComposeUiTest.typeRows(): List<List<String>> =
        onAllNodes(isSelectable() and hasAnyAncestor(isDialog()))
            .fetchSemanticsNodes()
            .sortedBy { it.positionInRoot.y }
            .map { node -> node.config[SemanticsProperties.Text].map { it.text } }

    private suspend fun typeRow(name: StringResource) = hasText(getString(name)) and hasText("Type ", substring = true)

    private fun ComposeUiTest.minutes(value: Int) =
        waitUntilExactlyOneExists(hasText("Sat for $value min"), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.less() =
        onNodeWithContentDescription(getString(Res.string.bowel_sat_less)).performScrollTo().performClick()

    private fun ComposeUiTest.queue(ducks: Int) =
        waitUntilExactlyOneExists(hasContentDescription("The queue outside the door: $ducks"), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.shown(text: StringResource) =
        waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.tap(text: StringResource) {
        val button = hasText(getString(text)) and hasClickAction()
        waitUntilExactlyOneExists(button, timeoutMillis = 5_000)
        val node = onNode(button)
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    /** Rates the entry if it has no rating yet, saves it and waits for the form to be gone. */
    private suspend fun ComposeUiTest.save() {
        val notRated = hasText(getString(Res.string.bowel_rating_none))
        if (onAllNodes(notRated).fetchSemanticsNodes().isNotEmpty()) {
            val more = onNodeWithContentDescription(getString(Res.string.bowel_rating_more))
            more.performScrollTo().performClick()
        }
        tap(Res.string.bowel_save)
        waitUntilDoesNotExist(hasText(getString(Res.string.bowel_save)), timeoutMillis = 5_000)
    }
}
