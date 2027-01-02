package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_light_out
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.databaseNumber
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

/**
 * The quick action, which opens the addon without its hall under it (004 T8). On its first screen only the phone's back
 * button is used: there is nothing under it to go back to.
 */
@OptIn(ExperimentalTestApi::class)
class QuickCheckFlowTest {
    private val addon = QuickableAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(test: FlowTest.() -> Unit) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, test) }

    @Test
    fun `AC-113 the quick action is called as the spec says`() {
        assertEquals(Res.string.leaving_start, LeavingHomeAddon().quickAction.label)
    }

    @Test
    fun `AC-113 on a new phone the quick action opens the check of the first list and back leaves`() =
        flow {
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_stay)
                waitUntilShown(Res.string.leaving_list_everyday)
                waitUntilShown(left(7, of = 7))

                pressBack()

                assertEquals(true, hasLeftApp)
            }
            // Looking at it stores no check (AC-38).
            assertEquals(0, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-113 AC-4 the quick action continues the open check also of another list`() =
        flow {
            val thermostat = suspend { getString(Res.string.leaving_thing_thermostat) }
            launchApp {
                tapKey(Res.string.leaving_list_away)
                startCheck()
                tapThing(thermostat())
                waitUntilShown(left(9, of = 10))
            }
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_list_away)
                waitUntilShown(left(9, of = 10))
                waitUntilOne(thingCalled(thermostat()) and isOn())
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
        }

    @Test
    fun `AC-113 AC-59 a check left for 12 hours no longer decides what the quick action opens`() =
        flow {
            launchApp {
                tapKey(Res.string.leaving_list_away)
                startCheck()
                tapThing(getString(Res.string.leaving_thing_thermostat))
                waitUntilShown(left(9, of = 10))
            }
            clock.time = LEAVING + 12.hours
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_list_everyday)
                waitUntilShown(left(7, of = 7))
            }
            assertEquals(0, databaseNumber(addon.id, OPEN))
            assertEquals(1, databaseNumber(addon.id, CLOSED))
        }

    @Test
    fun `AC-113 AC-5 with nothing in the first list the quick action opens its collection and stays there`() =
        flow {
            val collection =
                suspend { getString(Res.string.leaving_coll_sub, getString(Res.string.leaving_list_everyday)) }
            launchApp { koin -> emptyEveryday(koin) }
            addon.isQuick = true
            launchApp {
                waitUntilShown(collection())
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_stay))))

                tapDescription(getString(Res.string.leaving_thing_window))
                waitUntil(timeoutMillis = 5_000) { databaseNumber(addon.id, ONLY_WINDOW) == 1L }

                // Something is in the list now, but the screen the user is on doesn't turn into the check.
                waitUntilShown(collection())
                pressBack()
                assertEquals(true, hasLeftApp)
            }
            launchApp {
                waitUntilShown(left(1, of = 1))
                onNode(thingCalled(getString(Res.string.leaving_thing_window))).assertIsOff()
            }
        }

    @Test
    fun `AC-113 leaving with a check from the quick action ends with the stamp and the summary and the hall`() =
        flow {
            addon.isQuick = true
            launchApp {
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))

                slideKey(1f)
                tapText(Res.string.leaving_ask_leave)
                tapText(Res.string.leaving_done)
                waitUntilShown(Res.string.leaving_light_out)
                waitUntilShown(getString(Res.string.leaving_count_checked, 1, 7))
                tapText(Res.string.leaving_back_home)

                waitUntilAtTheLists()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, TICKED))
        }

    @Test
    fun `AC-60 from quick add the check shows and not the summary of the one just left`() =
        flow {
            launchApp {
                openEveryday()
                startCheck()
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                slideKey(1f)
                tapText(Res.string.leaving_ask_leave)
                waitUntilShown(Res.string.leaving_done)
            }
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_stay)
                waitUntilShown(left(7, of = 7))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_light_out))))

                pressBack()

                assertEquals(true, hasLeftApp)
            }
        }

    @Test
    fun `AC-113 AC-108 the quick action says so if the lists can't be read`() =
        flow {
            launchApp { waitUntilStarted() }
            changeDatabase(addon.id, "DROP TABLE leaving_item")
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_stay))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_add_items))))
                pressBack()
                assertEquals(true, hasLeftApp)
            }
        }
}

private const val ONLY_WINDOW =
    "SELECT COUNT(*) FROM leaving_item WHERE catalogCode = 'window' AND listId = " +
        "'00000000-0000-4000-8000-000000001000'"
