package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performTextInput
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_all_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_sheet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_keep_editing
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_it
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_set_it
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_they
import com.konolin.idontknow.addons.leavinghome.resources.leaving_remove
import com.konolin.idontknow.addons.leavinghome.resources.leaving_removed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_rest_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_kitchen
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_sheet_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should_set
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skipped_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay_off
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay_on
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_add
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_mark
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_hob
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_kettle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_phone
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ticked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ticked_set
import com.konolin.idontknow.addons.leavinghome.resources.leaving_undo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_unskip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_untick
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_closed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_off
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_on
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.databaseNumber
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import java.util.TimeZone as PhoneZone

/** 13:56 on the phones of these tests. */
private val LEAVING = Instant.parse("2026-12-29T12:56:00Z")

private const val HOME_ZONE = "Europe/Berlin"

private const val CHECKS = "SELECT COUNT(*) FROM leaving_check"
private const val CHECKED_THINGS = "SELECT COUNT(*) FROM leaving_check_item"

/** Runs [test] with the phone in the time zone [id]. */
private fun inZone(
    id: String,
    test: () -> Unit,
) {
    val before = PhoneZone.getDefault()
    PhoneZone.setDefault(PhoneZone.getTimeZone(id))
    try {
        test()
    } finally {
        PhoneZone.setDefault(before)
    }
}

/** Checking a list, from a tap to the database file (004 T5). */
@OptIn(ExperimentalTestApi::class)
class CheckFlowTest {
    private val addon = LeavingHomeAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    @Test
    fun `AC-9 AC-37 AC-38 the list's start button opens the check and looking at it stores nothing`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                waitUntilShown(left(7, of = 7))
                waitUntilShown("Everyday")
                waitUntilShown(Res.string.leaving_stay_off)
                waitUntilShown(Res.string.leaving_take)
                waitUntilShown(getString(Res.string.leaving_take_count, 0, 3))
                val (oven, hob, window, lights) = names()
                waitUntilRow(oven, should(Res.string.leaving_word_off))
                waitUntilRow(window, should(Res.string.leaving_word_closed))
                onNode(thingCalled(oven)).assertIsOff()

                // In walking order, with a heading wherever the room changes, then what to take.
                val tops =
                    listOf(
                        hasText(getString(Res.string.leaving_room_kitchen)),
                        thingCalled(oven),
                        thingCalled(hob),
                        hasText(getString(Res.string.leaving_room_none)),
                        thingCalled(window),
                        thingCalled(lights),
                        hasText(getString(Res.string.leaving_take)),
                        thingCalled(getString(Res.string.leaving_thing_keys)),
                    ).map { thing -> topOf(thing) }
                assertEquals(tops.sorted(), tops)
                assertEquals(tops.distinct(), tops)

                assertEquals(1, glass(left(7, of = 7)).distinct().size, "A window is lit before anything is ticked")
                openSheet("$oven, ${getString(Res.string.leaving_room_kitchen)}")
                tapDescription(getString(Res.string.leaving_close_sheet))
                waitUntilGone(getString(Res.string.leaving_skip))
            }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
            assertEquals(0, databaseNumber(addon.id, CHECKED_THINGS))
        }

    @Test
    fun `AC-39 AC-41 AC-42 a half-done check comes back as it was after a restart`() =
        flow {
            val dark = mutableListOf<Int>()
            launchApp {
                openEveryday()
                startCheck()
                val (oven, hob) = names()
                val keys = getString(Res.string.leaving_thing_keys)
                dark += glass(left(7, of = 7)).first()

                tapThing(oven)
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "13:56"))
                onNode(thingCalled(oven)).assertIsOn()
                waitUntilShown(left(6, of = 7))
                assertLitWindows(1, left(6, of = 7), dark.single())

                tapThing(keys)
                waitUntilShown(getString(Res.string.leaving_take_count, 1, 3))
                waitUntilShown(left(5, of = 7))
                assertLitWindows(2, left(5, of = 7), dark.single())

                // A second tap takes the tick away.
                tapThing(oven)
                waitUntilRow(oven, should(Res.string.leaving_word_off))
                onNode(thingCalled(oven)).assertIsOff()
                waitUntilShown(left(6, of = 7))

                clock.time = LEAVING + 4.minutes
                tapThing(oven)
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "14:00"))
                tapThing(hob)
                waitUntilShown(left(4, of = 7))
                assertTapTargetsAreAccessible()
            }
            // The phone is in another country by now: the check keeps the time of the zone it was started in (AC-68).
            inZone("Asia/Tokyo") {
                launchApp {
                    openEveryday()
                    startCheck()
                    val (oven, hob, window) = names()
                    waitUntilShown(left(4, of = 7))
                    waitUntilShown(getString(Res.string.leaving_take_count, 1, 3))
                    waitUntilRow(oven, ticked(Res.string.leaving_word_off, "14:00"))
                    waitUntilRow(hob, ticked(Res.string.leaving_word_off, "14:00"))
                    waitUntilRow(window, should(Res.string.leaving_word_closed))
                    onNode(thingCalled(getString(Res.string.leaving_thing_keys))).assertIsOn()
                    onNode(thingCalled(getString(Res.string.leaving_thing_wallet))).assertIsOff()
                    assertLitWindows(3, left(4, of = 7), dark.single())
                }
            }
        }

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
    fun `AC-50 AC-38 someone who stays home hides what only matters in an empty home`() =
        flow {
            val dark = mutableListOf<Int>()
            launchApp {
                openEveryday()
                startCheck()
                onNode(staySwitch()).assertIsOff()
                dark += glass(left(7, of = 7)).first()
                tap(staySwitch())
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 2, 2))
                waitUntilShown(left(5, of = 5))
                waitUntilGone(getString(Res.string.leaving_thing_window))
                waitUntilGone(getString(Res.string.leaving_thing_lights))
                // Nothing without a room is left, so its heading is gone too.
                waitUntilGone(getString(Res.string.leaving_room_none))
            }
            // The switch alone stored the check.
            assertEquals(1, databaseNumber(addon.id, CHECKS))
            launchApp {
                openEveryday()
                startCheck()
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 2, 2))
                onNode(staySwitch()).assertIsOn()
                tap(staySwitch())
                waitUntilShown(Res.string.leaving_stay_off)
                waitUntilShown(left(7, of = 7))

                // What is ticked or has a note stays in sight.
                val window = getString(Res.string.leaving_thing_window)
                tapThing(window)
                waitUntilShown(left(6, of = 7))
                openSheet(getString(Res.string.leaving_thing_lights))
                tapText(Res.string.leaving_note)
                typeIntoTheField("Test note")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_note_edit)
                tapDescription(getString(Res.string.leaving_close_sheet))
                waitUntilGone(getString(Res.string.leaving_note_sub))
                tap(staySwitch())
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 0, 0))
                waitUntilRow(window, ticked(Res.string.leaving_word_closed, "13:56"))
                waitUntilShown(left(6, of = 7))

                // Without its note, the other one is hidden and no longer counted.
                openSheet(getString(Res.string.leaving_thing_lights))
                tapText(Res.string.leaving_note_edit)
                typeIntoTheField("")
                tapText(Res.string.leaving_save)
                waitUntilGone(getString(Res.string.leaving_thing_lights))
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 1, 1))
                waitUntilShown(left(5, of = 6))
                assertLitWindows(1, left(5, of = 6), dark.single())
            }
            launchApp {
                openEveryday()
                startCheck()
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 1, 1))
                waitUntilShown(left(5, of = 6))
                onNode(thingCalled(getString(Res.string.leaving_thing_window))).assertIsOn()
                waitUntilGone(getString(Res.string.leaving_thing_lights))
            }
        }

    @Test
    fun `AC-47 AC-48 all five windows are lit only when everything counted is ticked`() =
        flow {
            val dark = mutableListOf<Int>()
            val rest = suspend { getString(Res.string.leaving_rest_checked, 1) }
            launchApp {
                openEveryday()
                startCheck()
                dark += glass(left(7, of = 7)).first()
                tickAll()
                waitUntilShown(Res.string.leaving_all_checked)
                assertLitWindows(5, getString(Res.string.leaving_all_checked), dark.single())

                val hob = getString(Res.string.leaving_thing_hob)
                skip("$hob, ${getString(Res.string.leaving_room_kitchen)}")
                waitUntilShown(rest())
                assertLitWindows(4, rest(), dark.single())
            }
            launchApp {
                openEveryday()
                startCheck()
                waitUntilShown(rest())
                assertLitWindows(4, rest(), dark.single())
            }
        }

    @Test
    fun `AC-49 a check of nothing lights no window and says that there is nothing to check`() =
        flow {
            val nothing = suspend { getString(Res.string.leaving_list_empty) }
            launchApp {
                tapText(Res.string.leaving_list_new)
                typeIntoTheField("Test list")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_add_items)
                startCheck()
                waitUntilOne(hasContentDescription(nothing()))
                assertEquals(1, glass(nothing()).distinct().size)

                // Everything hidden is nothing too.
                pressBack()
                tapText(Res.string.leaving_add_items)
                tapDescription(getString(Res.string.leaving_thing_window))
                tapText(getString(Res.string.leaving_coll_done_added, 1))
                startCheck()
                waitUntilShown(left(1, of = 1))
                val dark = glass(left(1, of = 1)).first()
                tap(staySwitch())
                waitUntilOne(hasContentDescription(nothing()))
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 1, 1))
                assertLitWindows(0, nothing(), dark)
            }
        }

    @Test
    fun `AC-51 an open check follows what is changed on its list`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                val (oven, hob) = names()
                tapThing(oven)
                tapThing(hob)
                waitUntilShown(left(5, of = 7))
                pressBack()

                // The oven should be on now, and a kettle joins the list.
                tapText(oven)
                tapText(getString(Res.string.leaving_word_on).replaceFirstChar(Char::uppercase))
                tapText(Res.string.leaving_item_save)
                waitUntilShown(Res.string.leaving_add_items)
                tapText(Res.string.leaving_add_items)
                tapDescription(getString(Res.string.leaving_thing_kettle))
                tapText(getString(Res.string.leaving_coll_done_added, 1))

                startCheck()
                waitUntilShown(left(7, of = 8))
                waitUntilRow(oven, should(Res.string.leaving_word_on))
                onNode(thingCalled(oven)).assertIsOff()
                waitUntilRow(hob, ticked(Res.string.leaving_word_off, "13:56"))
                waitUntilRow(getString(Res.string.leaving_thing_kettle), should(Res.string.leaving_word_off))
            }
            launchApp {
                openEveryday()
                startCheck()
                waitUntilShown(left(7, of = 8))
                waitUntilRow(getString(Res.string.leaving_thing_oven), should(Res.string.leaving_word_on))
            }
        }

    @Test
    fun `AC-52 a removed thing comes back with its tick and note and is forgotten without Undo`() =
        flow {
            val ofTheHob =
                "SELECT COUNT(*) FROM leaving_check_item WHERE itemId = '00000000-0000-4000-8000-000000001002'"
            launchApp {
                openEveryday()
                startCheck()
                val (oven, hob) = names()
                tapThing(oven)
                openSheet("$hob, ${getString(Res.string.leaving_room_kitchen)}")
                tapText(Res.string.leaving_note)
                typeIntoTheField("Test note")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_note_edit)
                tapDescription(getString(Res.string.leaving_close_sheet))
                waitUntilRow(hob, "Test note")
                pressBack()

                tapDescription(getString(Res.string.leaving_remove, oven))
                waitUntilShown(getString(Res.string.leaving_removed, oven))
                tapText(Res.string.leaving_undo)
                waitUntilShown(oven)
                startCheck()
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "13:56"))
                pressBack()

                tapDescription(getString(Res.string.leaving_remove, hob))
                waitUntilShown(getString(Res.string.leaving_removed, hob))
                startCheck()
                waitUntilShown(left(5, of = 6))
                waitUntilGone(hob)
                waitUntilGone("Test note")
            }
            assertEquals(0, databaseNumber(addon.id, ofTheHob))
            assertEquals(1, databaseNumber(addon.id, CHECKED_THINGS))
        }

    @Test
    fun `AC-37 AC-20 the tile after what to take adds a thing only for today`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                tapDescription(getString(Res.string.leaving_take_today_add))
                waitUntilShown(getString(Res.string.leaving_coll_sub_today, "Everyday"))
                onNode(hasText(getString(Res.string.leaving_tab_take)) and hasClickAction()).assertIsSelected()
                tapDescription(getString(Res.string.leaving_thing_umbrella))
                tapText(getString(Res.string.leaving_coll_done_added, 1))

                val umbrella = getString(Res.string.leaving_thing_umbrella)
                waitUntilRow(umbrella, getString(Res.string.leaving_take_today_mark))
                waitUntilShown(getString(Res.string.leaving_take_count, 0, 4))
                waitUntilShown(left(8, of = 8))
                // Only that one is marked.
                waitUntilShown(Res.string.leaving_take_today_mark)
                waitUntilShown(Res.string.leaving_take_today)
                tapThing(umbrella)
                waitUntilShown(getString(Res.string.leaving_take_count, 1, 4))
            }
            launchApp {
                openEveryday()
                startCheck()
                val umbrella = getString(Res.string.leaving_thing_umbrella)
                waitUntilRow(umbrella, getString(Res.string.leaving_take_today_mark))
                onNode(thingCalled(umbrella)).assertIsOn()
                waitUntilShown(getString(Res.string.leaving_take_count, 1, 4))
            }
        }

    @Test
    fun `AC-109 a change of the check that can't be stored is said and the stored state stays`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_check BEFORE INSERT ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openEveryday()
                startCheck()
                val oven = getString(Res.string.leaving_thing_oven)
                tapThing(oven)
                waitUntilShown(Res.string.leaving_save_failed)
                onNode(thingCalled(oven)).assertIsOff()
                waitUntilShown(left(7, of = 7))
                waitUntilGone(getString(Res.string.leaving_save_failed))

                tap(staySwitch())
                waitUntilShown(Res.string.leaving_save_failed)
                onNode(staySwitch()).assertIsOff()
                waitUntilGone(getString(Res.string.leaving_save_failed))

                skip(ovenInKitchen())
                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilRow(oven, should(Res.string.leaving_word_off))
            }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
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

    @Test
    fun `AC-108 a check that can't be read says so and shows nothing to tick`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(addon.id, "DROP TABLE leaving_check_item")
            launchApp {
                openEveryday()
                tapText(getString(Res.string.leaving_start))
                waitUntilShown(Res.string.leaving_load_failed)
                val rows = onAllNodes(thingCalled(getString(Res.string.leaving_thing_oven)))
                assertEquals(0, rows.fetchSemanticsNodes().size)
            }
        }

    @Test
    fun `AC-126 AC-127 the check and its sheet work with text twice as large`() =
        flow(fontScale = 2f) {
            launchApp {
                openEveryday()
                startCheck()
                waitUntilOne(hasContentDescription(left(7, of = 7)))
                val (oven, hob) = names()
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()

                tapThing(oven)
                waitUntilRow(oven, ticked(Res.string.leaving_word_off, "13:56"))
                onNode(thingCalled(oven)).assertIsOn()
                skip("$hob, ${getString(Res.string.leaving_room_kitchen)}")
                waitUntilRow(hob, getString(Res.string.leaving_skipped_line))
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()

                openSheet(ovenInKitchen())
                waitUntilShown(Res.string.leaving_note_sub)
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_untick)
                waitUntilRow(oven, should(Res.string.leaving_word_off))

                tapThing(getString(Res.string.leaving_thing_phone))
                waitUntilShown(getString(Res.string.leaving_take_count, 1, 3))
                assertTapTargetsAreAccessible()
            }
        }

    private suspend fun names(): List<String> =
        listOf(
            Res.string.leaving_thing_oven,
            Res.string.leaving_thing_hob,
            Res.string.leaving_thing_window,
            Res.string.leaving_thing_lights,
        ).map { getString(it) }

    private suspend fun ovenInKitchen(): String =
        "${getString(Res.string.leaving_thing_oven)}, ${getString(Res.string.leaving_room_kitchen)}"

    private suspend fun should(word: StringResource): String = getString(Res.string.leaving_should, getString(word))

    private suspend fun sheetLine(word: StringResource): String =
        getString(Res.string.leaving_sheet_line, getString(Res.string.leaving_room_kitchen), getString(word))

    private suspend fun nowIt(word: StringResource): String = getString(Res.string.leaving_now_it, getString(word))

    /** Such as "Off, 13:56". */
    private suspend fun ticked(
        word: StringResource,
        time: String,
    ): String = getString(Res.string.leaving_ticked, getString(word).replaceFirstChar(Char::uppercase), time)

    private suspend fun ComposeUiTest.skip(named: String) {
        openSheet(named)
        tapText(Res.string.leaving_skip)
        waitUntilGone(getString(Res.string.leaving_note_sub))
    }

    private suspend fun ComposeUiTest.closeSheet() {
        tapDescription(getString(Res.string.leaving_close_sheet))
        waitUntilGone(getString(Res.string.leaving_note_sub))
    }

    /** Writes the first note of the oven and returns to the check. */
    private suspend fun ComposeUiTest.writeNote(note: String) {
        openSheet(ovenInKitchen())
        tapText(Res.string.leaving_note)
        typeIntoTheField(note)
        tapText(Res.string.leaving_save)
        waitUntilShown(Res.string.leaving_note_edit)
        closeSheet()
        waitUntilRow(getString(Res.string.leaving_thing_oven), note)
    }

    private suspend fun ComposeUiTest.openNote() {
        openSheet(ovenInKitchen())
        tapText(Res.string.leaving_note_edit)
        waitUntilShown(Res.string.leaving_save)
    }

    private suspend fun ComposeUiTest.tickAll() {
        val things =
            names() +
                listOf(Res.string.leaving_thing_keys, Res.string.leaving_thing_wallet, Res.string.leaving_thing_phone)
                    .map { getString(it) }
        things.forEach {
            tapThing(it)
            waitUntilOne(thingCalled(it) and isOn())
        }
    }
}
