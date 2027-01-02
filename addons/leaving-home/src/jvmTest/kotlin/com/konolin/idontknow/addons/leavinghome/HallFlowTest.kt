package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.performScrollTo
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_check_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_continue
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_12
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_new_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_next_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_no_checks
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished
import com.konolin.idontknow.addons.leavinghome.resources.leaving_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_rack_key
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_charger
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_yesterday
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
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** The addon's start screen, from what it shows to where its things lead (004 T8). */
@OptIn(ExperimentalTestApi::class)
class HallFlowTest {
    private val addon = LeavingHomeAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    private suspend fun counts(
        checks: Int,
        takes: Int,
    ) = getString(Res.string.leaving_start_count, checks, takes)

    /** The sign on the door, which says [title] and what is under it. */
    private suspend fun sign(title: StringResource) = tappable(getString(title))

    @Test
    fun `AC-1 AC-3 AC-4 AC-6 AC-7 the hall of a new user has keys and a door and a table and no checks`() =
        flow {
            launchApp {
                waitUntilStarted()
                waitUntilShown(Res.string.leaving_name)
                waitUntilShown(Res.string.leaving_next_none)
                waitUntilOne(keyOf(getString(Res.string.leaving_list_away)))
                waitUntilOne(keyOf(getString(Res.string.leaving_list_new)))
                waitUntilOne(
                    sign(Res.string.leaving_start) and
                        hasText(getString(Res.string.leaving_list_everyday)) and
                        hasText(counts(4, 3)),
                )
                waitUntilOne(tappable(getString(Res.string.leaving_take)))
                waitUntilOne(frame())
                waitUntilShown(Res.string.leaving_no_checks)
                assertEquals(0, howMany(tappable(getString(Res.string.leaving_open))))

                pressBack()

                assertEquals(true, hasLeftApp)
            }
        }

    @Test
    fun `AC-3 the clock moves on while the hall stays open`() =
        flow {
            launchApp {
                waitUntilStarted()
                val first = screenPicture()

                clock.time += 7.minutes
                mainClock.advanceTimeBy(1.minutes.inWholeMilliseconds)
                waitForIdle()

                assertNotEquals(first, screenPicture(), "The clock did not move")
            }
        }

    @Test
    fun `AC-3 without a reminder the clock shows the present time also after the app was away`() =
        flow {
            lateinit var first: List<Int>
            launchApp {
                waitUntilStarted()
                first = screenPicture()

                leaveApp()
                clock.time = LEAVING - 5.hours + 14.minutes
                returnToApp()
                waitForIdle()

                assertNotEquals(first, screenPicture(), "The clock did not move")
                leaveApp()
                clock.time = LEAVING
                returnToApp()
                waitForIdle()
                assertEquals(first, screenPicture())
            }
            clock.time = LEAVING - 5.hours + 14.minutes
            launchApp {
                waitUntilStarted()
                assertNotEquals(first, screenPicture(), "The clock did not show another time")
            }
        }

    @Test
    fun `AC-2 the keys hang in the order the lists were made with New list last and each opens its list`() =
        flow {
            launchApp {
                listOf("Test list B", "Test list A").forEach { name ->
                    waitUntilStarted()
                    tap(keyOf(getString(Res.string.leaving_list_new)))
                    typeIntoTheField(name)
                    tapText(Res.string.leaving_save)
                    waitUntilShown(Res.string.leaving_add_items)
                    pressBack()
                }
            }
            launchApp {
                val names =
                    listOf(
                        getString(Res.string.leaving_list_everyday),
                        getString(Res.string.leaving_list_away),
                        "Test list B",
                        "Test list A",
                        getString(Res.string.leaving_list_new),
                    )
                val lefts =
                    names.map { name ->
                        waitUntilOne(keyOf(name))
                        onNode(keyOf(name)).fetchSemanticsNode().positionInRoot.x
                    }
                assertEquals(lefts.sorted().distinct(), lefts)

                tap(keyOf("Test list B"))

                waitUntilShown(Res.string.leaving_list_empty)
                waitUntilShown("Test list B")
            }
        }

    @Test
    fun `AC-2 AC-17 ten lists scroll sideways on the rack and leave no key for a new one`() =
        flow {
            launchApp { koin ->
                waitUntilStarted()
                val lists = koin.get<ListRepository>()
                // Two starter lists and seven more are nine.
                for (number in 3..9) {
                    val name = checkNotNull(ListName.of("Test list $number"))
                    assertIs<Outcome.Success<*>>(lists.add(name, emptyMap()))
                }
                waitUntilOne(keyOf("Test list 9"))
                waitUntilOne(keyOf(getString(Res.string.leaving_list_new)))

                assertIs<Outcome.Success<*>>(lists.add(checkNotNull(ListName.of("Test list 10")), emptyMap()))

                waitUntilOne(keyOf("Test list 10"))
                waitUntilGone(getString(Res.string.leaving_list_new))
            }
            launchApp {
                waitUntilOne(keyOf("Test list 10"))
                onNode(keyOf("Test list 10")).assertIsNotDisplayed()

                tap(keyOf("Test list 10"))

                waitUntilShown(Res.string.leaving_list_empty)
                waitUntilShown("Test list 10")
            }
        }

    @Test
    fun `AC-2 a key says to a screen reader how many things its list has to check`() =
        flow {
            launchApp {
                waitUntilStarted()
                val everyday = getString(Res.string.leaving_list_everyday)
                waitUntilOne(hasContentDescription(getString(Res.string.leaving_rack_key, everyday, 4)))
            }
        }

    @Test
    fun `AC-4 AC-5 the sign starts the first list and then says Continue with what is left`() =
        flow {
            launchApp {
                waitUntilStarted()
                tap(sign(Res.string.leaving_start))
                waitUntilShown(left(7, of = 7))
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                pressBack()

                waitUntilOne(sign(Res.string.leaving_continue) and hasText(left(6, of = 7)))
                assertEquals(0, howMany(sign(Res.string.leaving_start)))
                assertEquals(0, howMany(hasText(counts(4, 3))))
                // The open check is not one of the checks of before.
                waitUntilShown(Res.string.leaving_no_checks)
            }
            launchApp {
                tap(sign(Res.string.leaving_continue) and hasText(left(6, of = 7)))
                waitUntilOne(thingCalled(getString(Res.string.leaving_thing_oven)) and isOn())

                // Someone who stays home leaves the window and the lights out of the count.
                tap(staySwitch())
                waitUntilShown(left(4, of = 5))
                pressBack()

                waitUntilOne(sign(Res.string.leaving_continue) and hasText(left(4, of = 5)))
            }
        }

    @Test
    fun `AC-4 AC-35 an open check of another list decides the door and what the table shows`() =
        flow {
            val charger = suspend { getString(Res.string.leaving_thing_charger) }
            launchApp {
                waitUntilStarted()
                // Without an open check the table is of the first list, which has no charger.
                tap(tappable(getString(Res.string.leaving_take)))
                waitUntilShown(Res.string.leaving_thing_keys)
                assertEquals(0, howMany(hasText(charger())))
                pressBack()

                tapKey(Res.string.leaving_list_away)
                startCheck()
                tapThing(getString(Res.string.leaving_thing_thermostat))
                waitUntilShown(left(9, of = 10))
            }
            launchApp {
                waitUntilOne(
                    sign(Res.string.leaving_continue) and
                        hasText(getString(Res.string.leaving_list_away)) and
                        hasText(left(9, of = 10)),
                )

                tap(tappable(getString(Res.string.leaving_take)))

                waitUntilShown(Res.string.leaving_thing_charger)
                pressBack()
                tap(sign(Res.string.leaving_continue))
                waitUntilOne(thingCalled(getString(Res.string.leaving_thing_thermostat)) and isOn())
            }
        }

    @Test
    fun `AC-4 with only one list the sign does not name it`() =
        flow {
            val named =
                suspend { sign(Res.string.leaving_start) and hasText(getString(Res.string.leaving_list_everyday)) }
            launchApp { koin ->
                waitUntilStarted()
                waitUntilOne(named())
                assertEquals(null, koin.get<ListRepository>().delete(AWAY_LIST))
                waitUntilGone(getString(Res.string.leaving_list_away))
            }
            launchApp {
                waitUntilOne(sign(Res.string.leaving_start) and hasText(counts(4, 3)))
                assertEquals(0, howMany(named()))
            }
        }

    @Test
    fun `AC-5 a next list with nothing in it offers to add items and opens its collection`() =
        flow {
            launchApp { koin -> emptyEveryday(koin) }
            launchApp {
                val everyday = getString(Res.string.leaving_list_everyday)
                waitUntilOne(sign(Res.string.leaving_add_items) and hasText(everyday))
                assertEquals(0, howMany(sign(Res.string.leaving_start)))

                tap(sign(Res.string.leaving_add_items))

                waitUntilShown(getString(Res.string.leaving_coll_sub, everyday))
                // One thing to take alone is something in the list.
                tapText(Res.string.leaving_tab_take)
                tapDescription(getString(Res.string.leaving_thing_keys))
                tapText(getString(Res.string.leaving_coll_done_added, 1))
                waitUntilOne(sign(Res.string.leaving_start) and hasText(counts(0, 1)))
            }
            launchApp {
                tap(sign(Res.string.leaving_start) and hasText(counts(0, 1)))
                waitUntilShown(left(1, of = 1))
            }
        }

    @Test
    fun `AC-7 the latest check stands at the bottom with its day and result and Open shows it`() =
        flow {
            val result = suspend { getString(Res.string.leaving_count_checked, 1, 7) }
            val card = suspend { day: String -> tappable("$day, 13:56") and hasText(result()) }
            launchApp {
                waitUntilStarted()
                tap(sign(Res.string.leaving_start))
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                slideKey(1f)
                tapText(Res.string.leaving_ask_leave)
                comeBackHome()
                waitUntilOne(card(getString(Res.string.leaving_today)))
                // A check that is open after it is not the latest that has ended.
                tap(sign(Res.string.leaving_start))
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                pressBack()
                waitUntilOne(sign(Res.string.leaving_continue))
                waitUntilOne(card(getString(Res.string.leaving_today)))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_no_checks))))
                // Unticked again, so that nothing of it is kept when the app closes it on another day (AC-59).
                tap(sign(Res.string.leaving_continue))
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(7, of = 7))
                pressBack()

                tap(card(getString(Res.string.leaving_today)))

                waitUntilShown(Res.string.leaving_check_delete)
                waitUntilShown(result())
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_new_check))))
                pressBack()
                waitUntilOne(card(getString(Res.string.leaving_today)))
            }
            clock.time = LEAVING + 1.days
            launchApp { waitUntilOne(card(getString(Res.string.leaving_yesterday))) }
            clock.time = LEAVING + 2.days
            launchApp { waitUntilOne(card("Tue 29 Dec")) }
            clock.time = LEAVING + 10.days
            launchApp { waitUntilOne(card("29 Dec 2026")) }
        }

    @Test
    fun `AC-4 AC-7 AC-59 a check left for 12 hours leaves the door and lies on the card as not finished`() =
        flow {
            val closed = suspend { getString(Res.string.leaving_not_finished, 1, 10) }
            launchApp {
                waitUntilStarted()
                tapKey(Res.string.leaving_list_away)
                startCheck()
                tapThing(getString(Res.string.leaving_thing_thermostat))
                waitUntilShown(left(9, of = 10))
                pressBack()
                pressBack()
                waitUntilOne(sign(Res.string.leaving_continue))

                leaveApp()
                clock.time = LEAVING + 13.hours
                returnToApp()

                waitUntilOne(
                    sign(Res.string.leaving_start) and hasText(getString(Res.string.leaving_list_everyday)),
                )
                // It is listed under when it was started, which is now yesterday (AC-63).
                waitUntilOne(
                    tappable("${getString(Res.string.leaving_yesterday)}, 13:56") and hasText(closed()),
                )
            }
            launchApp {
                waitUntilOne(tappable(closed()))
                assertEquals(0, howMany(sign(Res.string.leaving_continue)))
            }
        }

    @Test
    fun `AC-6 AC-7 the frame holds the stamps of the three latest finished checks`() =
        flow {
            val finished = (1..4).map { LEAVING - (5 - it).days }
            val stamp = { check: Int, code: String ->
                changeDatabase(
                    addon.id,
                    "UPDATE leaving_check SET stamp = '$code' WHERE endedAt = ${finished[check].toEpochMilliseconds()}",
                )
            }
            launchApp { koin ->
                finished.forEach { leftAt(koin, clock, it) }
            }
            listOf("heron", "teapot", "lighthouse", "snail").forEachIndexed { check, code -> stamp(check, code) }
            lateinit var framed: List<Int>
            lateinit var card: List<Int>
            val latest = suspend { tappable("${getString(Res.string.leaving_yesterday)}, 13:56") }
            launchApp {
                waitUntilStarted()
                framed = pictureOf(frame())
                card = pictureOf(latest())
            }

            // The fourth newest is not in the frame.
            stamp(0, "cactus")
            launchApp {
                waitUntilStarted()
                assertEquals(framed, pictureOf(frame()))
            }
            // Each of the three newest is.
            listOf(1 to "moon", 2 to "sailboat", 3 to "mushroom").forEach { (check, code) ->
                val before = framed
                stamp(check, code)
                launchApp {
                    waitUntilStarted()
                    framed = pictureOf(frame())
                    assertNotEquals(before, framed, "The stamp of check $check is not in the frame")
                }
            }
            // The card has the stamp of the newest.
            launchApp {
                waitUntilStarted()
                assertNotEquals(card, pictureOf(latest()))
            }
            // A check that the app closed is newer, but it was not finished and takes no place in the frame.
            launchApp { koin -> closedSince(koin, clock, LEAVING - 1.hours) }
            launchApp {
                waitUntilStarted()
                assertEquals(framed, pictureOf(frame()))

                tap(frame())

                waitUntilShown(
                    getPluralString(Res.plurals.leaving_history_count, 5, 5, "25 ${month12()}"),
                )
            }
        }

    private suspend fun month12() = getString(Res.string.leaving_month_12)

    @Test
    fun `AC-108 a hall whose lists can't be read says so and claims no lack of checks`() =
        flow {
            launchApp { waitUntilStarted() }
            changeDatabase(addon.id, "DROP TABLE leaving_item")
            launchApp {
                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_no_checks))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_list_new))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_history))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_next_none))))
            }
        }

    @Test
    fun `AC-108 a hall whose earlier checks can't be read says so and claims no lack of checks`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 1.days) }
            changeDatabase(addon.id, "ALTER TABLE leaving_check_item RENAME COLUMN position TO gone")
            launchApp {
                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_no_checks))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_history))))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-126 the hall as drawn has a label and room of its own for everything that can be tapped`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 1.days) }
            launchApp {
                waitUntilStarted()
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-126 everything on the hall as drawn that can be tapped is 48 dp or more`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 1.days) }
            launchApp {
                waitUntilStarted()
                assertTapTargetsAreBigEnough()
            }
        }

    @Test
    fun `AC-126 AC-127 with text twice as large the hall scrolls down to the latest check`() =
        flow(fontScale = 2f) {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 1.days) }
            launchApp {
                waitUntilStarted()
                assertTextsStayOnScreen(mayScrollSideways = true)
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()
                val card = tappable(getString(Res.string.leaving_open))
                onNode(card).assertIsNotDisplayed()

                onNode(card).performScrollTo().assertIsDisplayed()

                assertTapTargetsAreAccessible()
                tap(card)
                waitUntilShown(Res.string.leaving_check_delete)
                pressBack()
            }
        }
}
