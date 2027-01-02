package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.performTouchInput
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_continue
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_add
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_umbrella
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
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

private const val DISK_WAIT = 5_000L

/** A check that is left open: another list is started, or half a day passes (004 T6). */
@OptIn(ExperimentalTestApi::class)
class OpenCheckFlowTest {
    private val addon = LeavingHomeAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    private suspend fun ComposeUiTest.openEverydayCheck() {
        openEveryday()
        startCheck()
    }

    private suspend fun ComposeUiTest.openAwayCheck() {
        tapKey(Res.string.leaving_list_away)
        waitUntilShown(Res.string.leaving_add_items)
        startCheck()
    }

    private suspend fun ComposeUiTest.tickOven() {
        openEverydayCheck()
        val oven = getString(Res.string.leaving_thing_oven)
        tapThing(oven)
        waitUntilOne(thingCalled(oven) and isOn())
    }

    private suspend fun question(): String =
        getString(Res.string.leaving_other_title, getString(Res.string.leaving_list_everyday))

    private suspend fun continueEveryday(): String =
        getString(Res.string.leaving_other_continue, getString(Res.string.leaving_list_everyday))

    private suspend fun startAway(): String =
        getString(Res.string.leaving_other_start, getString(Res.string.leaving_list_away))

    @Test
    fun `AC-40 Continue goes to the open check and back leads to the list it was asked from`() =
        flow {
            launchApp { tickOven() }
            launchApp {
                openAwayCheck()
                waitUntilOne(inDialog(question()))
                assertTapTargetsAreAccessible()

                tapText(continueEveryday())

                waitUntilRow(
                    getString(Res.string.leaving_thing_oven),
                    ticked(Res.string.leaving_word_off, "13:56"),
                )
                assertNoDialog()
                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
                waitUntilShown(Res.string.leaving_list_away)
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
            assertEquals(0, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-40 the phone's back button closes the question and leaves the other check as it is`() =
        assertDismissedBy { app -> app.pressBack() }

    @Test
    fun `AC-40 a tap beside the question closes it and leaves the other check as it is`() =
        assertDismissedBy { onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) } }

    private fun assertDismissedBy(dismiss: ComposeUiTest.(FlowTest) -> Unit) =
        flow {
            launchApp { tickOven() }
            launchApp {
                openAwayCheck()
                waitUntilOne(inDialog(question()))

                dismiss(this@flow)

                waitUntilShown(Res.string.leaving_add_items)
                waitUntilShown(Res.string.leaving_list_away)
                assertNoDialog()
                pressBack()
                openEverydayCheck()
                onNode(thingCalled(getString(Res.string.leaving_thing_oven))).assertIsOn()
                assertNoDialog()
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
            assertEquals(0, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, TICKED))
        }

    @Test
    fun `AC-40 AC-36 Start closes the other check as not finished and keeps what is only today`() =
        flow {
            val umbrella = suspend { getString(Res.string.leaving_thing_umbrella) }
            launchApp {
                tickOven()
                tapDescription(getString(Res.string.leaving_take_today_add))
                tapDescription(umbrella())
                tapText(getString(Res.string.leaving_coll_done_added, 1))
                waitUntilOne(thingCalled(umbrella()))
            }
            launchApp {
                openAwayCheck()
                waitUntilOne(inDialog(question()))

                tapText(startAway())

                waitUntil(timeoutMillis = DISK_WAIT) { databaseNumber(addon.id, CLOSED) == 1L }
                assertNoDialog()
                val thermostat = getString(Res.string.leaving_thing_thermostat)
                tapThing(thermostat)
                waitUntilOne(thingCalled(thermostat) and isOn())
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, CLOSED))
            assertEquals(1, databaseNumber(addon.id, ONLY_TODAY))
        }

    @Test
    fun `AC-40 AC-109 a check that can't be closed is said and stays open`() =
        flow {
            launchApp { tickOven() }
            changeDatabase(addon.id, REFUSE_END)
            launchApp {
                openAwayCheck()
                waitUntilOne(inDialog(question()))

                tapText(startAway())

                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilOne(inDialog(question()))
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
            assertEquals(0, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-40 AC-127 the question about another check works with text twice as large`() =
        flow(fontScale = 2f) {
            launchApp { tickOven() }
            launchApp {
                openAwayCheck()
                waitUntilOne(inDialog(question()))
                assertTapTargetsAreAccessible()
                tapText(continueEveryday())
                waitUntilOne(thingCalled(getString(Res.string.leaving_thing_oven)) and isOn())
            }
        }

    @Test
    fun `AC-59 a check is closed when a check screen is opened 12 hours after its first change`() =
        flow {
            val oven = suspend { getString(Res.string.leaving_thing_oven) }
            launchApp { tickOven() }
            clock.time = LEAVING + 12.hours - 1.minutes
            launchApp {
                openEverydayCheck()
                onNode(thingCalled(oven())).assertIsOn()
                waitUntilShown(left(6, of = 7))
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
            clock.time = LEAVING + 13.hours
            launchApp {
                openEverydayCheck()
                waitUntilShown(left(7, of = 7))
                onNode(thingCalled(oven())).assertIsOff()
            }
            assertEquals(0, databaseNumber(addon.id, OPEN))
            assertEquals(1, databaseNumber(addon.id, CLOSED))
            assertEquals(
                (LEAVING + 12.hours).toEpochMilliseconds(),
                databaseNumber(addon.id, "SELECT endedAt FROM leaving_check"),
            )
        }

    @Test
    fun `AC-59 a check screen left in the background for 13 hours starts over`() =
        flow {
            launchApp {
                tickOven()
                leaveApp()
                clock.time = LEAVING + 13.hours
                returnToApp()
                waitUntilShown(left(7, of = 7))
                onNode(thingCalled(getString(Res.string.leaving_thing_oven))).assertIsOff()
            }
            assertEquals(1, databaseNumber(addon.id, CLOSED))
        }

    @Test
    fun `AC-59 a check left for 12 hours is closed when the addon is opened again`() =
        flow {
            launchApp { tickOven() }
            clock.time = LEAVING + 12.hours
            launchApp {
                // Only the start screen of the addon, not a check.
                waitUntilOne(keyOf(getString(Res.string.leaving_list_everyday)))
                waitUntil(
                    "The check of yesterday is still open after the addon was opened",
                    DISK_WAIT,
                ) { databaseNumber(addon.id, OPEN) == 0L }
            }
            assertEquals(1, databaseNumber(addon.id, CLOSED))
        }
}
