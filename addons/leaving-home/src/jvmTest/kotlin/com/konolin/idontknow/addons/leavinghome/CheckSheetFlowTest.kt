package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performTextInput
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_sheet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_keep_editing
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_set_it
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_they
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_sheet_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should_set
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skipped_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ticked_set
import com.konolin.idontknow.addons.leavinghome.resources.leaving_unskip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_untick
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_closed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_off
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.databaseNumber
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

/** The sheet of a thing and its note, from a tap to the database file (004 T5). */
@OptIn(ExperimentalTestApi::class)
class CheckSheetFlowTest {
    private val addon = LeavingHomeAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    @Test
    fun `AC-44 AC-45 a thing is skipped and unskipped from its sheet`() =
        flow {
            val skippedLeft = suspend { getString(Res.string.leaving_left_skipped, left(6, of = 7), 1) }
            launchApp {
                openEveryday()
                startCheck()
                val oven = getString(Res.string.leaving_thing_oven)
                openSheet(ovenInKitchen())
                waitUntilShown(sheetLine(Res.string.leaving_word_off))
                waitUntilShown(Res.string.leaving_note_sub)
                waitUntilShown(Res.string.leaving_skip_sub)
                waitUntilShown(nowIt(Res.string.leaving_word_off))
                assertTapTargetsAreAccessible()

                tapText(Res.string.leaving_skip)
                waitUntilGone(getString(Res.string.leaving_note_sub))
                waitUntilRow(oven, getString(Res.string.leaving_skipped_line))
                onNode(thingCalled(oven)).assertIsOff()
                waitUntilShown(skippedLeft())
            }
            launchApp {
                openEveryday()
                startCheck()
                val oven = getString(Res.string.leaving_thing_oven)
                waitUntilRow(oven, getString(Res.string.leaving_skipped_line))
                waitUntilShown(skippedLeft())

                openSheet(ovenInKitchen())
                waitUntilOne(hasText(getString(Res.string.leaving_unskip)) and hasClickAction())
                assertEquals(0, onAllNodes(hasText(getString(Res.string.leaving_skip))).fetchSemanticsNodes().size)
                tapText(Res.string.leaving_unskip)
                // The sheet stays, and offers to skip again.
                waitUntilShown(Res.string.leaving_skip)
                tapDescription(getString(Res.string.leaving_close_sheet))
                waitUntilRow(oven, should(Res.string.leaving_word_off))
                waitUntilShown(left(7, of = 7))

                // A tap on a skipped thing ticks it (AC-42).
                skip(ovenInKitchen())
                waitUntilRow(oven, getString(Res.string.leaving_skipped_line))
                tapThing(oven)
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "13:56"))

                openSheet(ovenInKitchen())
                tapText(Res.string.leaving_untick)
                waitUntilGone(getString(Res.string.leaving_note_sub))
                waitUntilRow(oven, should(Res.string.leaving_word_off))

                openSheet(ovenInKitchen())
                tapText(nowIt(Res.string.leaving_word_off))
                waitUntilGone(getString(Res.string.leaving_note_sub))
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "13:56"))

                // Skipping a ticked thing takes its tick away.
                skip(ovenInKitchen())
                waitUntilRow(oven, getString(Res.string.leaving_skipped_line))
                onNode(thingCalled(oven)).assertIsOff()
            }
            launchApp {
                openEveryday()
                startCheck()
                waitUntilRow(getString(Res.string.leaving_thing_oven), getString(Res.string.leaving_skipped_line))
                waitUntilShown(skippedLeft())
            }
        }

    @Test
    fun `AC-41 AC-44 the sheet's button and the row speak of several things and of a temperature`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                openSheet(getString(Res.string.leaving_thing_lights))
                // Without a room only the state.
                waitUntilOne(hasText(should(Res.string.leaving_word_off)) and !isToggleable())
                tapText(getString(Res.string.leaving_now_they, getString(Res.string.leaving_word_off)))
                waitUntilRow(getString(Res.string.leaving_thing_lights), ticked(Res.string.leaving_word_off, "13:56"))

                openSheet(getString(Res.string.leaving_thing_window))
                tapText(nowIt(Res.string.leaving_word_closed))
                waitUntilRow(
                    getString(Res.string.leaving_thing_window),
                    ticked(Res.string.leaving_word_closed, "13:56"),
                )

                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
                pressBack()
                tapText(Res.string.leaving_list_away)
                startCheck()
                // The first check isn't finished: it is closed, and this one starts.
                val away = getString(Res.string.leaving_list_away)
                tapText(getString(Res.string.leaving_other_start, away))
                val thermostat = getString(Res.string.leaving_thing_thermostat)
                val degrees = "16\u00A0°C"
                waitUntilRow(thermostat, getString(Res.string.leaving_should_set, degrees))
                openSheet("$thermostat, Living room")
                waitUntilShown(getString(Res.string.leaving_sheet_line, "Living room", degrees))
                tapText(getString(Res.string.leaving_now_set_it, degrees))
                waitUntilRow(thermostat, getString(Res.string.leaving_ticked_set, degrees, "13:56"))
            }
            assertEquals(2, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-46 AC-42 a note is written for a check and stays when the thing is ticked and unticked`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                openSheet(ovenInKitchen())
                tapText(Res.string.leaving_note)
                waitUntilShown(Res.string.leaving_save)
                typeIntoTheField("  Test note  ")
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_save)
                // Back on the sheet, which now offers to change it.
                waitUntilShown(Res.string.leaving_note_edit)
                closeSheet()
                val oven = getString(Res.string.leaving_thing_oven)
                waitUntilRow(oven, "Test note")
                // A note ticks nothing.
                onNode(thingCalled(oven)).assertIsOff()
                waitUntilShown(left(7, of = 7))
            }
            launchApp {
                openEveryday()
                startCheck()
                val oven = getString(Res.string.leaving_thing_oven)
                waitUntilRow(oven, "Test note")
                // Ticking and unticking keep the note (AC-42).
                tapThing(oven)
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "13:56"))
                onNode(thingCalled(oven)).assertTextContains("Test note")
                tapThing(oven)
                waitUntilRow(oven, should(Res.string.leaving_word_off))
                onNode(thingCalled(oven)).assertTextContains("Test note")
            }
        }

    @Test
    fun `AC-46 AC-33 a changed note asks before it is thrown away and an empty one removes it`() =
        flow {
            val longest = "a".repeat(200)
            launchApp {
                openEveryday()
                startCheck()
                writeNote("Test note")

                openNote()
                onNode(hasSetTextAction()).assertTextContains("Test note")
                tapText(Res.string.leaving_cancel)
                // Nothing was changed, so nothing is asked.
                waitUntilShown(Res.string.leaving_note_edit)
                assertEquals(0, onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size)

                tapText(Res.string.leaving_note_edit)
                typeIntoTheField("Test other note")
                waitForIdle()
                tapText(Res.string.leaving_cancel)
                waitUntilShown(Res.string.leaving_discard_title)
                tapText(Res.string.leaving_keep_editing)
                onNode(hasSetTextAction()).assertTextContains("Test other note")
                tapText(Res.string.leaving_cancel)
                tapText(Res.string.leaving_discard)
                waitUntilShown(Res.string.leaving_note_edit)

                // Saved empty, the note is gone.
                tapText(Res.string.leaving_note_edit)
                typeIntoTheField("")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_note)
                closeSheet()
                waitUntilGone("Test note")

                // Typing stops at the longest note there may be.
                openSheet(ovenInKitchen())
                tapText(Res.string.leaving_note)
                typeIntoTheField(longest)
                onNode(hasSetTextAction()).performTextInput("b")
                onNode(hasSetTextAction()).assertTextContains(longest)
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_note_edit)
            }
            launchApp {
                openEveryday()
                startCheck()
                waitUntilRow(getString(Res.string.leaving_thing_oven), longest)
                assertEquals(0, onAllNodes(hasText("Test note")).fetchSemanticsNodes().size)
            }
        }

    @Test
    fun `AC-109 a note that can't be stored stays in its dialog`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_note BEFORE INSERT ON leaving_check_item BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openEveryday()
                startCheck()
                openSheet(ovenInKitchen())
                tapText(Res.string.leaving_note)
                typeIntoTheField("Test note")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_save_failed)
                waitForIdle()
                // The dialog is still there, with what was typed.
                assertEquals(1, onAllNodes(hasSetTextAction() and hasText("Test note")).fetchSemanticsNodes().size)
            }
        }
}
