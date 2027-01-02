package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.performScrollTo
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_days
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_light_out
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_11
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_9
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.addons.leavinghome.resources.leaving_never
import com.konolin.idontknow.addons.leavinghome.resources.leaving_new_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_no_checks
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_history_keep
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_history_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_leaving
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_stamp
import com.konolin.idontknow.addons.leavinghome.resources.leaving_set_stamp_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_settings
import com.konolin.idontknow.addons.leavinghome.resources.leaving_shorter_checks
import com.konolin.idontknow.addons.leavinghome.resources.leaving_shorter_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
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
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

private const val SETTINGS_ROWS = "SELECT COUNT(*) FROM leaving_settings"
private const val KEPT_FOR_EVER = "SELECT COUNT(*) FROM leaving_settings WHERE historyDays IS NULL"
private const val WITH_STAMP = "SELECT COUNT(*) FROM leaving_check WHERE stamp IS NOT NULL"

/** Refuses that a check is deleted, after its things already are. */
private const val REFUSE_DELETE =
    "CREATE TRIGGER refuse BEFORE DELETE ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END"

/** The settings and keeping old checks (004 T9). The phone's present time is 29 December 2026, 13:56. */
@OptIn(ExperimentalTestApi::class)
class SettingsFlowTest {
    private val addon = QuickableAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    private suspend fun days(days: Int): SemanticsMatcher =
        tappable(getPluralString(Res.plurals.leaving_days, days, days))

    private suspend fun never(): SemanticsMatcher = tappable(getString(Res.string.leaving_never))

    private suspend fun stampSwitch(): SemanticsMatcher = thingCalled(getString(Res.string.leaving_set_stamp))

    private suspend fun question() = inDialog(getString(Res.string.leaving_shorter_title))

    /** From the hall, by the gear. */
    private suspend fun ComposeUiTest.openSettings() {
        tapDescription(getString(Res.string.leaving_settings))
        waitUntilShown(Res.string.leaving_set_stamp_sub)
    }

    /** Waits until [days] is the one choice of the three that is chosen, where null is Never. */
    private suspend fun ComposeUiTest.waitUntilKeptFor(days: Int?) {
        listOf(30, 90, null).forEach { choice ->
            val matcher = if (choice == null) never() else days(choice)
            waitUntilOne(if (choice == days) matcher and isSelected() else matcher and !isSelected())
        }
    }

    private suspend fun since(
        checks: Int,
        day: String,
    ) = getPluralString(Res.plurals.leaving_history_count, checks, checks, day)

    private suspend fun ComposeUiTest.leaveEveryday() {
        openEveryday()
        startCheck()
        slideKey(1f)
        tapText(Res.string.leaving_ask_leave)
    }

    @Test
    fun `AC-1 AC-103 the gear opens the settings with 90 days and the stamp on and looking stores nothing`() =
        flow {
            launchApp {
                waitUntilStarted()
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()

                openSettings()

                waitUntilShown(Res.string.leaving_settings)
                waitUntilShown(Res.string.leaving_name)
                waitUntilShown(Res.string.leaving_history)
                waitUntilShown(Res.string.leaving_set_history_keep)
                waitUntilShown(Res.string.leaving_set_history_sub)
                waitUntilShown(Res.string.leaving_set_leaving)
                waitUntilKeptFor(90)
                waitUntilOne(stampSwitch() and isOn())
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()
                // What is chosen already is no change.
                tap(days(90))
                assertNoDialog()
                pressBack()

                waitUntilShown(Res.string.leaving_list_new)
                assertEquals(false, hasLeftApp)
            }
            assertEquals(0, databaseNumber(addon.id, SETTINGS_ROWS))
        }

    @Test
    fun `AC-103 AC-58 with the stamp switched off leaving gives none also after a restart`() =
        flow {
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(stampSwitch())
                waitUntilOne(stampSwitch() and isOff())
            }
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilOne(stampSwitch() and isOff())
                pressBack()

                leaveEveryday()

                // The summary opens directly.
                waitUntilShown(Res.string.leaving_light_out)
                waitUntilShown(Res.string.leaving_new_check)
                waitUntilShown(getString(Res.string.leaving_count_checked, 0, 7))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_done))))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, WITH_STAMP))
            launchApp {
                // The button is in its place once the check has been read.
                waitUntilShown(Res.string.leaving_new_check)
                tapText(Res.string.leaving_back_home)
                waitUntilAtTheLists()
                openSettings()
                tap(stampSwitch())
                waitUntilOne(stampSwitch() and isOn())
            }
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilOne(stampSwitch() and isOn())
                pressBack()

                leaveEveryday()

                waitUntilShown(Res.string.leaving_done)
            }
            assertEquals(1, databaseNumber(addon.id, WITH_STAMP))
        }

    @Test
    fun `AC-103 each choice of how long to keep checks is there after a restart`() =
        flow {
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(days(30))
                waitUntilKeptFor(30)
                // There is no check, so nothing to ask about.
                assertNoDialog()
            }
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilKeptFor(30)
                tap(never())
                waitUntilKeptFor(null)
                assertNoDialog()
            }
            assertEquals(1, databaseNumber(addon.id, KEPT_FOR_EVER))
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilKeptFor(null)
                tap(days(90))
                waitUntilKeptFor(90)
            }
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilKeptFor(90)
            }
        }

    @Test
    fun `AC-105 opening the addon deletes finished and closed checks that ended 90 days ago and none younger`() =
        flow {
            val due = LEAVING - 90.days
            val notYet = due + 1.milliseconds
            launchApp { koin ->
                leftAt(koin, clock, due, ticked = 1)
                leftAt(koin, clock, notYet, ticked = 2)
                closedSince(koin, clock, due)
                closedSince(koin, clock, notYet)
            }
            assertEquals(4, databaseNumber(addon.id, ENDED))
            launchApp {
                waitUntilStarted()
                openHistory()

                waitUntilShown(since(2, "30 ${getString(Res.string.leaving_month_9)}"))
            }
            assertEquals(2, databaseNumber(addon.id, ENDED))
            assertEquals(
                2,
                databaseNumber(addon.id, "$ENDED AND endedAt = ${notYet.toEpochMilliseconds()}"),
            )
            assertEquals(14, databaseNumber(addon.id, CHECKED_THINGS))
            // Two checks with seven things each (AC-121).
            assertEquals(16, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-105 opening the addon with its quick action deletes old checks too`() =
        flow {
            launchApp { koin ->
                leftAt(koin, clock, LEAVING - 90.days)
                leftAt(koin, clock, LEAVING - 90.days + 1.milliseconds)
            }
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_stay)
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(8, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-105 AC-7 coming back to the hall deletes what became old while the app was away`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 89.days) }
            launchApp {
                waitUntilStarted()
                waitForIdle()
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_no_checks))))

                leaveApp()
                clock.time = LEAVING + 1.days
                returnToApp()

                waitUntilShown(Res.string.leaving_no_checks)
            }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-106 a shorter time asks before it deletes and Cancel or back keep everything`() =
        flow {
            launchApp { koin ->
                leftAt(koin, clock, LEAVING - 45.days)
                leftAt(koin, clock, LEAVING - 1.days)
            }
            launchApp {
                waitUntilStarted()
                openSettings()

                tap(days(30))

                waitUntilOne(question())
                waitUntilOne(inDialog(getString(Res.string.leaving_shorter_checks)))
                waitUntilOne(inDialog(getString(Res.string.leaving_delete)))
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_cancel)
                assertNoDialog()
                waitUntilKeptFor(90)

                tap(days(30))
                waitUntilOne(question())
                pressBack()
                assertNoDialog()
                waitUntilKeptFor(90)
            }
            assertEquals(2, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, DELETED))
            assertEquals(0, databaseNumber(addon.id, SETTINGS_ROWS))
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilKeptFor(90)
            }
            assertEquals(2, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-106 AC-121 confirmed the checks that are old enough are deleted and the shorter time stays`() =
        flow {
            launchApp { koin ->
                leftAt(koin, clock, LEAVING - 30.days)
                leftAt(koin, clock, LEAVING - 30.days + 1.milliseconds)
                closedSince(koin, clock, LEAVING - 60.days)
            }
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(days(30))
                waitUntilOne(question())

                tapText(Res.string.leaving_delete)

                assertNoDialog()
                waitUntilKeptFor(30)
                pressBack()
                openHistory()
                waitUntilShown(since(1, "29 ${getString(Res.string.leaving_month_11)}"))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(7, databaseNumber(addon.id, CHECKED_THINGS))
            assertEquals(16, databaseNumber(addon.id, DELETED))
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilKeptFor(30)
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-106 with nothing old enough a shorter time counts at once and a longer one never asks`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 30.days + 1.milliseconds) }
            launchApp {
                waitUntilStarted()
                openSettings()

                tap(days(30))

                waitUntilKeptFor(30)
                assertNoDialog()
                tap(days(90))
                waitUntilKeptFor(90)
                assertNoDialog()
                tap(days(30))
                waitUntilKeptFor(30)
                tap(never())
                waitUntilKeptFor(null)
                assertNoDialog()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-106 coming from Never both times ask about an old closed check`() =
        flow {
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(never())
                waitUntilKeptFor(null)
            }
            launchApp { koin -> closedSince(koin, clock, LEAVING - 100.days) }
            launchApp {
                waitUntilStarted()
                openSettings()

                listOf(90, 30).forEach { shorter ->
                    tap(days(shorter))
                    waitUntilOne(question())
                    tapText(Res.string.leaving_cancel)
                    assertNoDialog()
                    waitUntilKeptFor(null)
                }
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, KEPT_FOR_EVER))
        }

    @Test
    fun `AC-110 old checks that can't be deleted on confirming stay with the old choice and it says so`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 45.days) }
            changeDatabase(addon.id, REFUSE_DELETE)
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(days(30))
                waitUntilOne(question())

                tapText(Res.string.leaving_delete)

                waitUntilShown(Res.string.leaving_delete_failed)
                waitUntilKeptFor(90)
                assertNoDialog()
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(7, databaseNumber(addon.id, CHECKED_THINGS))
            assertEquals(0, databaseNumber(addon.id, DELETED))
            assertEquals(0, databaseNumber(addon.id, SETTINGS_ROWS))
        }

    @Test
    fun `AC-110 an old check that can't be deleted when the addon opens stays and goes the next time`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 90.days) }
            changeDatabase(addon.id, REFUSE_DELETE)
            launchApp {
                waitUntilStarted()
                openHistory()
                waitUntilShown(since(1, "30 ${getString(Res.string.leaving_month_9)}"))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(7, databaseNumber(addon.id, CHECKED_THINGS))
            assertEquals(0, databaseNumber(addon.id, DELETED))
            changeDatabase(addon.id, "DROP TRIGGER refuse")
            launchApp {
                waitUntilShown(Res.string.leaving_no_checks)
            }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-110 the addon says so if an old check can't be deleted when it opens`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 90.days) }
            changeDatabase(addon.id, REFUSE_DELETE)
            launchApp {
                waitUntilStarted()

                waitUntilShown(Res.string.leaving_delete_failed)
            }
        }

    @Test
    fun `AC-110 the quick action says so too if an old check can't be deleted`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 90.days) }
            changeDatabase(addon.id, REFUSE_DELETE)
            addon.isQuick = true
            launchApp {
                waitUntilShown(Res.string.leaving_delete_failed)
                // Over the check, which opens all the same.
                waitUntilShown(Res.string.leaving_stay)
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-108 settings that can't be read say so and nothing is deleted on a guess`() =
        flow {
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(never())
                waitUntilKeptFor(null)
            }
            launchApp { koin -> leftAt(koin, clock, LEAVING - 100.days) }
            changeDatabase(addon.id, "DROP TABLE leaving_settings")
            launchApp {
                waitUntilStarted()

                tapDescription(getString(Res.string.leaving_settings))

                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(never()))
                assertEquals(0, howMany(days(90)))
                assertEquals(0, howMany(stampSwitch()))
            }
            // The user had said never to delete them.
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-108 the settings say so if the earlier checks can't be read and offer no choice`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 45.days) }
            changeDatabase(addon.id, "ALTER TABLE leaving_check_item RENAME COLUMN position TO gone")
            launchApp {
                waitUntilShown(Res.string.leaving_load_failed)

                tapDescription(getString(Res.string.leaving_settings))

                waitUntilShown(Res.string.leaving_name)
                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(days(30)))
                assertEquals(0, howMany(stampSwitch()))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-109 a switch or choice that can't be stored shows what is stored and says so`() =
        flow {
            launchApp {
                waitUntilStarted()
                openSettings()
                tap(stampSwitch())
                waitUntilOne(stampSwitch() and isOff())
            }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE UPDATE ON leaving_settings BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                waitUntilStarted()
                openSettings()

                tap(stampSwitch())

                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilOne(stampSwitch() and isOff())
            }
            launchApp {
                waitUntilStarted()
                openSettings()

                tap(never())

                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilKeptFor(90)
            }
            launchApp {
                waitUntilStarted()
                openSettings()
                waitUntilOne(stampSwitch() and isOff())
                waitUntilKeptFor(90)
            }
        }

    @Test
    fun `AC-126 AC-127 the settings and their question work with text twice as large`() =
        flow(fontScale = 2f) {
            launchApp { koin -> leftAt(koin, clock, LEAVING - 45.days) }
            launchApp {
                waitUntilStarted()
                openSettings()
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()
                listOf(days(30), days(90), never(), stampSwitch()).forEach { choice ->
                    onNode(choice).performScrollTo().assertIsDisplayed()
                }
                // The end of the screen, now scrolled to.
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()

                tap(stampSwitch())
                waitUntilOne(stampSwitch() and isOff())
                tap(days(30))
                waitUntilOne(question())
                // A dialog is a window of its own here, not held to the width of the phone, so only its buttons are
                // looked at.
                onNode(inDialog(getString(Res.string.leaving_shorter_checks))).assertIsDisplayed()
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_delete)

                waitUntilKeptFor(30)
            }
            assertEquals(0, databaseNumber(addon.id, ENDED))
        }
}
