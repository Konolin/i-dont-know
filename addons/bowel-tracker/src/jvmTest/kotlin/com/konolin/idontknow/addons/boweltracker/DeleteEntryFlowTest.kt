package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_confirm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.databaseNumber
import com.konolin.idontknow.core.testing.holdDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.hours

/** Deleting an entry, from the detail screen to the database file. It is 7 Dec 2026, 10:00. */
@OptIn(ExperimentalTestApi::class)
class DeleteEntryFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-39 the question can be answered with no and the entry stays`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours)) }

            launchApp {
                openDetail()
                button(Res.string.bowel_delete).performScrollTo().performClick()
                shown(Res.string.bowel_delete_title)
                assertTapTargetsAreAccessible()
                answer(Res.string.bowel_cancel).performClick()
                waitForIdle()
                onNodeWithText(getString(Res.string.bowel_delete_title)).assertDoesNotExist()
                shown(Res.string.bowel_detail_rating)
            }

            assertEquals(1, entries())
        }

    @Test
    fun `AC-40 a confirmed delete removes the entry and returns to the list`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours)) }

            launchApp {
                openDetail()
                delete()
                // The list, which the detail screen was opened from, and not the room behind it.
                val list = hasText(getString(Res.string.bowel_all_entries)) and isHeading()
                waitUntilExactlyOneExists(list, timeoutMillis = 5_000)
                shown(Res.string.bowel_list_empty)
                onNodeWithText(getString(Res.string.bowel_detail_rating)).assertDoesNotExist()
                assertFalse(hasLeftApp)
            }

            assertEquals(0, entries())
            assertEquals(1, databaseNumber(addon.id, "SELECT COUNT(*) FROM deleted_record"))
            launchApp { shown(Res.string.bowel_list_empty) }
        }

    @Test
    fun `AC-41 a delete that fails says so and keeps the entry`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours)) }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'full'); END",
            )

            launchApp {
                openDetail()
                delete()
                shown(Res.string.bowel_delete_failed)
                answer(Res.string.bowel_cancel).performClick()
                waitForIdle()
                shown(Res.string.bowel_detail_rating)

                // Asked again, it starts without the failure of last time.
                button(Res.string.bowel_delete).performScrollTo().performClick()
                shown(Res.string.bowel_delete_title)
                onNodeWithText(getString(Res.string.bowel_delete_failed)).assertDoesNotExist()
            }

            assertEquals(1, entries())
        }

    @Test
    fun `AC-40 while the entry is being deleted the question stays and takes no answer`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours)) }

            launchApp {
                openDetail()
                // Another writer holds the database, so the entry isn't deleted until it lets go.
                holdDatabase(addon.id).use {
                    delete()
                    waitForIdle()
                    answer(Res.string.bowel_delete_confirm).assertIsNotEnabled()
                    answer(Res.string.bowel_cancel).assertIsNotEnabled()
                }
                shown(Res.string.bowel_list_empty)
            }

            assertEquals(0, entries())
        }

    @Test
    fun `AC-60 with large text the question can be read and answered`() =
        withPhoneIn("UTC") {
            runAddonFlowTest(addon, FakeClock(NOW), fontScale = 2f) {
                launchApp { koin -> koin.add(entry(back = 1.hours)) }

                launchApp {
                    // The room's card leads to the list.
                    val card = hasContentDescription("4 of 5") and hasClickAction()
                    waitUntilExactlyOneExists(card, timeoutMillis = 5_000)
                    onNode(card).performScrollTo().performClick()
                    openRow()
                    button(Res.string.bowel_delete).performScrollTo()
                    assertTapTargetsAreAccessible()
                    button(Res.string.bowel_delete).performClick()
                    shown(Res.string.bowel_delete_title)
                    assertTapTargetsAreAccessible()
                    answer(Res.string.bowel_delete_confirm).performClick()
                    shown(Res.string.bowel_list_empty)
                }
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private fun FlowTest.entries() = databaseNumber(addon.id, "SELECT COUNT(*) FROM bowel_entry")

    /** The only entry, opened from the list of all entries. */
    private suspend fun ComposeUiTest.openDetail() {
        openList()
        openRow()
    }

    private suspend fun ComposeUiTest.openRow() {
        val row = hasText("Today") and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        onNode(row).performClick()
        shown(Res.string.bowel_detail_rating)
    }

    /** Taps "Delete" on the detail screen and again in the question. */
    private suspend fun ComposeUiTest.delete() {
        button(Res.string.bowel_delete).performScrollTo().performClick()
        shown(Res.string.bowel_delete_title)
        answer(Res.string.bowel_delete_confirm).performClick()
    }

    private suspend fun ComposeUiTest.button(label: StringResource) =
        onNode(hasText(getString(label)) and hasClickAction())

    /** A button of the question, which stands over a screen that has a "Delete" too. */
    private suspend fun ComposeUiTest.answer(label: StringResource) =
        onNode(hasText(getString(label)) and hasClickAction() and hasAnyAncestor(isDialog()))
}
