package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_all_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_sheet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_short
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_12
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_remove
import com.konolin.idontknow.addons.leavinghome.resources.leaving_removed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_rest_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_kitchen
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skipped_line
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
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_undo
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
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

/** Checking a list, from a tap to the database file (004 T5). */
@OptIn(ExperimentalTestApi::class)
class CheckFlowTest {
    private val addon = QuickableAddon()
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
    fun `AC-37 things without a room have their heading also at the top`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(addon.id, "UPDATE leaving_item SET roomCode = NULL WHERE catalogCode = 'oven'")
            launchApp {
                openEveryday()
                startCheck()
                waitUntilShown(Res.string.leaving_room_kitchen)
                val headings = onAllNodes(hasText(getString(Res.string.leaving_room_none))).fetchSemanticsNodes()
                assertEquals(2, headings.size)
                val oven = topOf(thingCalled(getString(Res.string.leaving_thing_oven)))
                val highest = headings.minOf { heading -> heading.positionInRoot.y }
                assertTrue(highest < oven, "No heading over the first thing")
            }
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
    fun `AC-1 AC-63 a finished check is found in the history after a restart`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                slideKey(1f)
                tapText(Res.string.leaving_ask_leave)
                comeBackHome()
            }
            launchApp {
                openHistory()

                waitUntilShown(
                    getPluralString(
                        Res.plurals.leaving_history_count,
                        1,
                        1,
                        "29 ${getString(Res.string.leaving_month_12)}",
                    ),
                )
                val count = getString(Res.string.leaving_count_short, 1, 7)
                tap(tappable(getString(Res.string.leaving_today)) and hasText(count))
                tapText(Res.string.leaving_open)
                waitUntilShown(getString(Res.string.leaving_count_checked, 1, 7))
                waitUntilShown(getString(Res.string.leaving_left_today, "13:56"))
                waitUntilOne(thingCalled(getString(Res.string.leaving_thing_oven)) and isOn())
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
    fun `AC-108 a check that can't be read says so and shows nothing to tick`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(addon.id, "DROP TABLE leaving_check_item")
            // The hall says so itself, so the check is reached from the quick action.
            addon.isQuick = true
            launchApp {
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
}
