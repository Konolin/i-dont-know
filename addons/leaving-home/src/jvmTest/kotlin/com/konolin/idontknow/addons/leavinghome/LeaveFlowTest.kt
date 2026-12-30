package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_back
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_dock_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_dock_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_dock_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_im_leaving
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay_on
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_add
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_hob
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_phone
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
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

/** Leaving with the key, from the check screen to the database file (004 T6). */
@OptIn(ExperimentalTestApi::class)
class LeaveFlowTest {
    private val addon = LeavingHomeAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    private suspend fun ComposeUiTest.openCheck() {
        openEveryday()
        startCheck()
    }

    private suspend fun askTitle(left: Int) = getPluralString(Res.plurals.leaving_ask_title, left, left)

    private suspend fun ComposeUiTest.waitUntilAsked(left: Int) = waitUntilOne(inDialog(askTitle(left)))

    private suspend fun ComposeUiTest.leaveAnyway() {
        tapText(Res.string.leaving_ask_leave)
        waitUntilAtTheLists()
    }

    private suspend fun ComposeUiTest.goBackToCheck() {
        tapText(Res.string.leaving_ask_back)
        assertNoDialog()
    }

    /** Checks that the dialog names each of [things] with its room, or with the words for what to take. */
    private suspend fun ComposeUiTest.assertAsksAbout(
        things: List<String>,
        more: Int,
    ) {
        val kitchen = listOf(getString(Res.string.leaving_thing_oven), getString(Res.string.leaving_thing_hob))
        val without = listOf(getString(Res.string.leaving_thing_window), getString(Res.string.leaving_thing_lights))
        val all =
            kitchen + without +
                listOf(Res.string.leaving_thing_keys, Res.string.leaving_thing_wallet, Res.string.leaving_thing_phone)
                    .map { getString(it) }
        all.forEach { name ->
            val where =
                when (name) {
                    in kitchen -> "Kitchen"
                    in without -> null
                    else -> getString(Res.string.leaving_take)
                }
            val row = if (where == null) inDialog(name) else inDialog(name) and hasText(where)
            assertEquals(if (name in things) 1 else 0, howMany(row), "$name in the question")
        }
        val andMore = hasText("more", substring = true) and hasAnyAncestor(isDialog())
        assertEquals(if (more == 0) 0 else 1, howMany(andMore))
        if (more > 0) assertEquals(1, howMany(inDialog(getString(Res.string.leaving_ask_more, more))))
    }

    @Test
    fun `AC-53 a key let go short of 88 percent goes back and a tap does nothing`() =
        flow {
            launchApp {
                openCheck()
                waitUntilShown(left(7, of = 7))
                // With something left, leaving would ask at once.
                waitUntilOne(theKey())
                onNode(theKey()).assertIsEnabled()
                onNode(theKey()).performTouchInput { click(center.copy(x = 50.dp.toPx())) }
                onNode(theKey()).performTouchInput { click(center) }
                onNode(theKey()).performTouchInput { click(center.copy(x = width - 30.dp.toPx())) }
                assertNoDialog()

                slideKey(0.86f)
                assertNoDialog()
                // Twice half the way is not the whole way: the key went back in between.
                slideKey(0.5f)
                slideKey(0.5f)
                assertNoDialog()

                // Only a key that is back at the start can be taken there.
                slideKey(0.90f)
                waitUntilAsked(7)
            }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-53 AC-57 a check with everything ready is finished by sliding the key to the lock`() =
        flow {
            launchApp {
                openCheck()
                tickAll()
                waitUntilShown(Res.string.leaving_dock_ready)

                slideKey(1f)

                waitUntilAtTheLists()
                assertNoDialog()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, CLOSED))
            assertEquals(
                LEAVING.toEpochMilliseconds(),
                databaseNumber(addon.id, "SELECT endedAt FROM leaving_check"),
            )
            assertEquals(7, databaseNumber(addon.id, TICKED))
            launchApp {
                openCheck()
                waitUntilShown(left(7, of = 7))
                onNode(thingCalled(getString(Res.string.leaving_thing_oven))).assertIsOff()
            }
            // Looking at the new check stored nothing.
            assertEquals(1, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-53 a key flicked short of the lock and let go at once still goes back`() =
        flow {
            launchApp {
                openCheck()
                waitUntilShown(left(7, of = 7))

                flickKey(0.6f)

                assertNoDialog()
                // Only a key that is back at the start can be taken there.
                slideKey(1f)
                waitUntilAsked(7)
            }
        }

    @Test
    fun `AC-53 a key flicked to the lock and let go at once leaves`() =
        flow {
            launchApp {
                openCheck()
                waitUntilShown(left(7, of = 7))

                flickKey(1f)

                waitUntilAsked(7)
            }
        }

    @Test
    fun `AC-54 AC-57 the action for screen readers leaves also with nothing ticked`() =
        flow {
            launchApp {
                openCheck()
                waitUntilOne(theKey())
                val config = onNode(theKey()).fetchSemanticsNode().config
                assertEquals(getString(Res.string.leaving_im_leaving), config[SemanticsActions.OnClick].label)
                assertEquals(Role.Button, config[SemanticsProperties.Role])
                assertTapTargetsAreAccessible()

                useKeyAction()

                waitUntilAsked(7)
                leaveAnyway()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, CLOSED))
            assertEquals(7, databaseNumber(addon.id, CHECKED_THINGS))
            assertEquals(0, databaseNumber(addon.id, TICKED))
        }

    @Test
    fun `AC-54 the key works from a keyboard`() =
        flow {
            launchApp {
                openCheck()
                listOf(Key.Enter, Key.Spacebar, Key.DirectionCenter).forEach { press ->
                    waitUntilOne(theKey())
                    onNode(theKey()).performSemanticsAction(SemanticsActions.RequestFocus)
                    onNode(theKey()).performKeyInput { pressKey(press) }
                    waitUntilAsked(7)
                    goBackToCheck()
                }
                // Another key does nothing.
                onNode(theKey()).performKeyInput { pressKey(Key.A) }
                assertNoDialog()
            }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-56 the question names up to five things that are left and of more the first four`() =
        flow {
            launchApp {
                openCheck()
                val (oven, hob, window, lights) = names()
                val keys = getString(Res.string.leaving_thing_keys)
                val wallet = getString(Res.string.leaving_thing_wallet)
                val phone = getString(Res.string.leaving_thing_phone)

                slideKey(1f)
                waitUntilAsked(7)
                assertAsksAbout(listOf(oven, hob, window, lights), more = 3)
                assertTapTargetsAreAccessible()
                goBackToCheck()

                tapThing(oven)
                waitUntilShown(left(6, of = 7))
                // The key went back, so it can be slid again.
                slideKey(1f)
                waitUntilAsked(6)
                assertAsksAbout(listOf(hob, window, lights, keys), more = 2)
                goBackToCheck()

                tapThing(hob)
                waitUntilShown(left(5, of = 7))
                slideKey(1f)
                waitUntilAsked(5)
                assertAsksAbout(listOf(window, lights, keys, wallet, phone), more = 0)
                goBackToCheck()

                listOf(window, lights, keys, wallet).forEach { thing -> tapThing(thing) }
                waitUntilShown(left(1, of = 7))
                slideKey(1f)
                waitUntilAsked(1)
                assertAsksAbout(listOf(phone), more = 0)
                leaveAnyway()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(6, databaseNumber(addon.id, TICKED))
        }

    @Test
    fun `AC-55 AC-56 the words above the key follow the check and what is skipped is not asked about`() =
        flow {
            launchApp {
                openCheck()
                waitUntilShown(Res.string.leaving_dock_open)

                skip(ovenInKitchen())
                waitUntilShown(Res.string.leaving_dock_open)
                val takes =
                    listOf(
                        Res.string.leaving_thing_keys,
                        Res.string.leaving_thing_wallet,
                        Res.string.leaving_thing_phone,
                    )
                val others = names().drop(1) + takes.map { take -> getString(take) }
                others.forEach { thing ->
                    tapThing(thing)
                    waitUntilOne(thingCalled(thing) and isOn())
                }
                waitUntilShown(getString(Res.string.leaving_dock_skipped, 1))

                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(Res.string.leaving_dock_ready)
                skip(ovenInKitchen())
                waitUntilShown(getString(Res.string.leaving_dock_skipped, 1))

                slideKey(1f)
                waitUntilAtTheLists()
                assertNoDialog()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, "SELECT COUNT(*) FROM leaving_check_item WHERE skipped = 1"))
        }

    @Test
    fun `AC-49 the key of a check of nothing is greyed out and finishes nothing`() =
        flow {
            launchApp {
                tapText(Res.string.leaving_list_new)
                typeIntoTheField("Test list")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_add_items)
                startCheck()
                waitUntilOne(theKey())
                onNode(theKey()).assertIsNotEnabled()

                slideKey(1f)
                useKeyAction()

                // Still on the check: its switch answers.
                tap(staySwitch())
                waitUntilShown(getPluralString(Res.plurals.leaving_stay_on, 0, 0))
                assertNoDialog()
                onNode(theKey()).assertIsNotEnabled()
            }
            assertEquals(0, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-36 AC-57 what is only today is gone from the list once the user has left`() =
        flow {
            val umbrella = suspend { getString(Res.string.leaving_thing_umbrella) }
            launchApp {
                openCheck()
                addOnlyToday()
                tapThing(umbrella())
                waitUntilOne(thingCalled(umbrella()) and isOn())

                useKeyAction()
                waitUntilAsked(7)
                leaveAnyway()
            }
            assertEquals(0, databaseNumber(addon.id, ONLY_TODAY))
            assertEquals(8, databaseNumber(addon.id, CHECKED_THINGS))
            launchApp {
                openCheck()
                waitUntilShown(left(7, of = 7))
                waitUntilShown(getString(Res.string.leaving_take_count, 0, 3))
                assertEquals(0, howMany(thingCalled(umbrella())))
            }
        }

    @Test
    fun `AC-109 a finish that can't be stored keeps the check open and the key goes back`() =
        flow {
            val umbrella = suspend { getString(Res.string.leaving_thing_umbrella) }
            launchApp {
                openCheck()
                addOnlyToday()
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(7, of = 8))
            }
            changeDatabase(addon.id, REFUSE_END)
            launchApp {
                openCheck()
                waitUntilShown(left(7, of = 8))
                slideKey(1f)
                waitUntilAsked(7)

                tapText(Res.string.leaving_ask_leave)

                waitUntilShown(Res.string.leaving_save_failed)
                assertNoDialog()
                onNode(thingCalled(getString(Res.string.leaving_thing_oven))).assertIsOn()
                waitUntilShown(left(7, of = 8))
            }
            assertEquals(1, databaseNumber(addon.id, OPEN))
            assertEquals(0, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, ONLY_TODAY))
            launchApp {
                openCheck()
                onNode(thingCalled(getString(Res.string.leaving_thing_oven))).assertIsOn()
                waitUntilOne(thingCalled(umbrella()))
                slideKey(1f)
                waitUntilAsked(7)
                tapText(Res.string.leaving_ask_leave)
                waitUntilShown(Res.string.leaving_save_failed)

                // Once there is room again the same screen can leave: the key is back at the start.
                changeDatabase(addon.id, "DROP TRIGGER refuse")
                waitUntilGone(getString(Res.string.leaving_save_failed))
                slideKey(1f)
                waitUntilAsked(7)
                leaveAnyway()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, ONLY_TODAY))
        }

    @Test
    fun `AC-126 AC-127 leaving works with text twice as large`() =
        flow(fontScale = 2f) {
            launchApp {
                openCheck()
                waitUntilOne(theKey())
                onNode(theKey()).assertIsDisplayed()
                val key = onNode(theKey()).fetchSemanticsNode().boundsInRoot
                with(density) {
                    assertTrue(key.height >= 48.dp.toPx() - 0.5f, "The key bar is too low: $key")
                    assertTrue(key.bottom <= 640.dp.toPx() + 0.5f && key.right <= 360.dp.toPx() + 0.5f, "$key")
                }
                waitUntilShown(Res.string.leaving_dock_open)
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()
                // The things can still be scrolled to above the key.
                tapThing(getString(Res.string.leaving_thing_phone))
                waitUntilShown(getString(Res.string.leaving_take_count, 1, 3))

                slideKey(1f)
                waitUntilAsked(6)
                assertTapTargetsAreAccessible()
                goBackToCheck()
                slideKey(1f)
                waitUntilAsked(6)
                leaveAnyway()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    /** From the tile after what to take: an umbrella, only for today. */
    private suspend fun ComposeUiTest.addOnlyToday() {
        tapDescription(getString(Res.string.leaving_take_today_add))
        tapDescription(getString(Res.string.leaving_thing_umbrella))
        tapText(getString(Res.string.leaving_coll_done_added, 1))
        waitUntilOne(thingCalled(getString(Res.string.leaving_thing_umbrella)))
    }
}
