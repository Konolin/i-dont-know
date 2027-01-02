package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performScrollTo
import com.konolin.idontknow.addons.leavinghome.data.LeavingHomeDatabase
import com.konolin.idontknow.addons.leavinghome.data.SETTINGS_ID
import com.konolin.idontknow.addons.leavinghome.data.SettingsEntity
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_all_things
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_everything_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_at
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_yesterday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_light_out
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_new_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_kitchen
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_some_things
import com.konolin.idontknow.addons.leavinghome.resources.leaving_some_things_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_all
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_some
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_hob
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_with_me
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.databaseNumber
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import org.koin.core.qualifier.named
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

private const val NOT_PUT_AWAY = "SELECT COUNT(*) FROM leaving_check WHERE summaryDismissed = 0"
private const val STAMPED = "SELECT COUNT(*) FROM leaving_check WHERE stamp IS NOT NULL"

/** Refuses that a summary is put away, and nothing else. */
private const val REFUSE_PUT_AWAY =
    "CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check WHEN NEW.summaryDismissed = 1 " +
        "BEGIN SELECT RAISE(ABORT, 'no'); END"

/** From the key to the stamp of the day and the summary, and from there on (004 T7). */
@OptIn(ExperimentalTestApi::class)
class SummaryFlowTest {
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

    /** Slides the key and answers the question, if something is left. */
    private suspend fun ComposeUiTest.leave(isSomethingLeft: Boolean = true) {
        slideKey(1f)
        if (isSomethingLeft) tapText(Res.string.leaving_ask_leave)
    }

    /** The title stands there at once, "New check" only once the check has been read. */
    private suspend fun ComposeUiTest.waitUntilSummary() {
        waitUntilShown(Res.string.leaving_light_out)
        waitUntilShown(Res.string.leaving_new_check)
    }

    private suspend fun ComposeUiTest.assertAtTheStamp() = waitUntilShown(Res.string.leaving_done)

    /** The stamp a screen reader is told about, by the name the spec gives it: its code with a capital. */
    private suspend fun ComposeUiTest.shownStamp(): Stamp {
        val labels =
            Stamp.entries.associateWith {
                getString(Res.string.leaving_stamp_label, it.code.replaceFirstChar(Char::uppercase))
            }
        waitForIdle()
        return labels.entries.single { howMany(hasContentDescription(it.value)) == 1 }.key
    }

    private suspend fun ComposeUiTest.assertNoStamp() {
        waitForIdle()
        Stamp.entries.forEach {
            val label = getString(Res.string.leaving_stamp_label, it.code.replaceFirstChar(Char::uppercase))
            assertEquals(0, howMany(hasContentDescription(label)), label)
        }
    }

    private fun row(name: String) = hasText(name) and isToggleable()

    private fun takeTile(name: String) = hasContentDescription(name) and isToggleable()

    private suspend fun stampsOff(koin: Koin) {
        koin.get<AddonDatabaseHolder<LeavingHomeDatabase>>(named(addon.id.value)).write {
            it.reminders().insertSettings(
                SettingsEntity(
                    SETTINGS_ID,
                    nudge = true,
                    proofDays = 7,
                    historyDays = 90,
                    stamps = false,
                    exactExplained = false,
                    createdAt = LEAVING,
                    updatedAt = LEAVING,
                ),
            )
        }
    }

    @Test
    fun `AC-58 AC-61 AC-62 with everything checked the stamp and the summary follow and I'm back ends it`() =
        flow {
            lateinit var stamp: Stamp
            launchApp {
                openCheck()
                tickAll()
                clock.time = LEAVING + 4.minutes
                leave(isSomethingLeft = false)

                assertAtTheStamp()
                stamp = shownStamp()
                waitUntilShown(getString(Res.string.leaving_left_at, "14:00"))
                waitUntilShown(getPluralString(Res.plurals.leaving_all_things, 7, 7))
                waitUntilShown(getString(Res.string.leaving_stamp_today, stamp.code))
                waitUntilShown(getString(Res.string.leaving_stamp_all, stamp.code))
                assertTapTargetsAreAccessible()

                tapText(Res.string.leaving_done)

                waitUntilSummary()
                waitUntilShown(Res.string.leaving_everything_checked)
                waitUntilShown(getString(Res.string.leaving_left_today, "14:00"))
                assertEquals(stamp, shownStamp())
                val kitchen = getString(Res.string.leaving_room_kitchen)
                val oven = getString(Res.string.leaving_thing_oven)
                waitUntilOne(row(oven) and hasText(kitchen) and hasText("13:56") and isOn())
                val walk =
                    listOf(
                        Res.string.leaving_thing_oven,
                        Res.string.leaving_thing_hob,
                        Res.string.leaving_thing_window,
                        Res.string.leaving_thing_lights,
                    ).map { thing -> topOf(row(getString(thing))) }
                assertEquals(walk.sorted(), walk, "in walking order")
                waitUntilShown(Res.string.leaving_with_me)
                waitUntilShown(getString(Res.string.leaving_take_count, 3, 3))
                waitUntilOne(takeTile(getString(Res.string.leaving_thing_keys)) and isOn())
                assertTapTargetsAreAccessible()
            }
            assertEquals(1, databaseNumber(addon.id, "$STAMPED AND stamp = '${stamp.code}'"))
            // It shows again after a restart, until the user is back.
            launchApp {
                waitUntilSummary()
                assertEquals(stamp, shownStamp())

                tapText(Res.string.leaving_back_home)

                waitUntilAtTheLists()
            }
            launchApp {
                waitUntilAtTheLists()
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_light_out))))
            }
            assertEquals(0, databaseNumber(addon.id, NOT_PUT_AWAY))
        }

    @Test
    fun `AC-58 AC-61 AC-65 skipped and unchecked things are said on the stamp and in the summary`() =
        flow {
            val window = suspend { getString(Res.string.leaving_thing_window) }
            launchApp {
                openCheck()
                tapThing(getString(Res.string.leaving_thing_oven))
                tapThing(getString(Res.string.leaving_thing_keys))
                skip("${getString(Res.string.leaving_thing_hob)}, ${getString(Res.string.leaving_room_kitchen)}")
                writeNote("Test note")
                leave()

                assertAtTheStamp()
                val word = shownStamp().code
                waitUntilShown(getString(Res.string.leaving_some_things_skipped, 2, 7, 1))
                waitUntilShown(getString(Res.string.leaving_stamp_some, word))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_stamp_all, word))))
            }
            launchApp {
                waitUntilSummary()
                waitUntilShown(getString(Res.string.leaving_count_checked, 2, 7))
                val oven = getString(Res.string.leaving_thing_oven)
                waitUntilOne(row(oven) and hasText("13:56") and hasText("Test note") and isOn())
                val hob = getString(Res.string.leaving_thing_hob)
                waitUntilOne(row(hob) and hasText(getString(Res.string.leaving_skipped)) and isOff())
                waitUntilOne(row(window()) and hasText(getString(Res.string.leaving_not_checked)) and isOff())
                val lights = getString(Res.string.leaving_thing_lights)
                waitUntilOne(row(lights) and hasText(getString(Res.string.leaving_not_checked)) and isOff())
                waitUntilShown(getString(Res.string.leaving_take_count, 1, 3))
                waitUntilOne(takeTile(getString(Res.string.leaving_thing_keys)) and isOn())
                waitUntilOne(takeTile(getString(Res.string.leaving_thing_wallet)) and isOff())
            }
        }

    @Test
    fun `AC-58 with something unchecked and nothing skipped the stamp gives the count`() =
        flow {
            launchApp {
                openCheck()
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                leave()

                assertAtTheStamp()
                waitUntilShown(getString(Res.string.leaving_some_things, 1, 7))
                waitUntilShown(getString(Res.string.leaving_stamp_some, shownStamp().code))
                // The phone's back button leads on as Done does.
                pressBack()
                waitUntilSummary()
                waitUntilShown(getString(Res.string.leaving_count_checked, 1, 7))
            }
        }

    @Test
    fun `AC-58 with the stamp setting off the summary opens directly and has no stamp`() =
        flow {
            launchApp { koin -> stampsOff(koin) }
            launchApp {
                openCheck()
                leave()

                waitUntilSummary()
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_done))))
                waitUntilShown(getString(Res.string.leaving_count_checked, 0, 7))
                assertNoStamp()
            }
            assertEquals(0, databaseNumber(addon.id, STAMPED))
            launchApp {
                waitUntilSummary()
                assertNoStamp()
            }
        }

    @Test
    fun `AC-60 AC-68 the summary shows again just within 12 hours and not after`() =
        flow {
            launchApp {
                openCheck()
                leave()
                assertAtTheStamp()
            }
            clock.time = LEAVING + 12.hours - 1.milliseconds
            launchApp {
                waitUntilSummary()
                // It is past midnight.
                waitUntilShown(getString(Res.string.leaving_left_yesterday, "13:56"))
            }
            clock.time = LEAVING + 12.hours
            launchApp {
                waitUntilAtTheLists()
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_light_out))))
            }
        }

    @Test
    fun `AC-60 AC-68 an app that stayed in memory says yesterday after midnight and lets go after 12 hours`() =
        flow {
            launchApp {
                openCheck()
                leave()
                tapText(Res.string.leaving_done)
                waitUntilShown(getString(Res.string.leaving_left_today, "13:56"))

                leaveApp()
                clock.time = LEAVING + 11.hours
                returnToApp()

                waitUntilShown(getString(Res.string.leaving_left_yesterday, "13:56"))

                leaveApp()
                clock.time = LEAVING + 12.hours
                returnToApp()

                waitUntilAtTheLists()
            }
        }

    @Test
    fun `AC-60 back from the summary leaves the addon and keeps the summary`() =
        flow {
            launchApp {
                openCheck()
                leave()
                tapText(Res.string.leaving_done)
                waitUntilSummary()

                pressBack()

                assertEquals(true, hasLeftApp)
            }
            launchApp { waitUntilSummary() }
        }

    @Test
    fun `AC-61 New check opens the check of the same list and the summary is gone`() =
        flow {
            val thermostat = suspend { getString(Res.string.leaving_thing_thermostat) }
            launchApp {
                // The second list, so that the same one is not just the first one.
                tapKey(Res.string.leaving_list_away)
                startCheck()
                leave()
                tapText(Res.string.leaving_done)
                waitUntilSummary()

                tapText(Res.string.leaving_new_check)

                waitUntilShown(Res.string.leaving_stay)
                waitUntilOne(thingCalled(thermostat()))
                tapThing(thermostat())
                waitUntilOne(thingCalled(thermostat()) and isOn())
                // The hall lies under the check.
                pressBack()
                waitUntilAtTheLists()
            }
            launchApp { waitUntilAtTheLists() }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(1, databaseNumber(addon.id, OPEN))
        }

    @Test
    fun `AC-60 New check puts the summary away even if nothing is changed`() =
        flow {
            launchApp {
                openCheck()
                leave()
                tapText(Res.string.leaving_done)
                waitUntilSummary()

                tapText(Res.string.leaving_new_check)
                waitUntilShown(Res.string.leaving_stay)
                pressBack()

                waitUntilAtTheLists()
            }
            launchApp { waitUntilAtTheLists() }
            assertEquals(0, databaseNumber(addon.id, NOT_PUT_AWAY))
        }

    @Test
    fun `AC-61 New check opens the first list if that of the summary was deleted`() =
        flow {
            launchApp {
                tapKey(Res.string.leaving_list_away)
                startCheck()
                leave()
                assertAtTheStamp()
            }
            launchApp { koin ->
                val lists = koin.get<ListRepository>()
                // No screen leads to the lists while the summary stands in front of them.
                waitUntilSummary()
                lists.delete(checkNotNull(awayId(koin)))
                waitForIdle()

                tapText(Res.string.leaving_new_check)

                waitUntilShown(Res.string.leaving_stay)
                waitUntilOne(thingCalled(getString(Res.string.leaving_thing_oven)))
            }
        }

    private suspend fun awayId(koin: Koin) =
        koin
            .get<AddonDatabaseHolder<LeavingHomeDatabase>>(named(addon.id.value))
            .read(emptyList()) { it.lists().lists() }
            .find { it.starterCode == "AWAY" }
            ?.id

    @Test
    fun `AC-109 a summary that can't be put away stays and says that saving failed`() =
        flow {
            launchApp {
                openCheck()
                leave()
                assertAtTheStamp()
            }
            changeDatabase(addon.id, REFUSE_PUT_AWAY)
            launchApp {
                waitUntilSummary()

                tapText(Res.string.leaving_back_home)

                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilSummary()
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_list_new))))
            }
            launchApp { waitUntilSummary() }
            changeDatabase(addon.id, "DROP TRIGGER refuse")
            launchApp {
                waitUntilSummary()
                tapText(Res.string.leaving_back_home)
                waitUntilAtTheLists()
            }
            launchApp { waitUntilAtTheLists() }
        }

    @Test
    fun `AC-108 the hall says so if the last check can't be looked for`() =
        flow {
            launchApp {
                openCheck()
                leave()
                assertAtTheStamp()
            }
            // Of what the hall reads, only the checks have this column, so the lists still load.
            changeDatabase(addon.id, "ALTER TABLE leaving_check RENAME COLUMN endedAt TO gone")
            launchApp {
                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_list_new))))
            }
        }

    @Test
    fun `AC-108 a summary that can't be read says so and I'm back still puts it away`() =
        flow {
            launchApp {
                openCheck()
                leave()
                assertAtTheStamp()
            }
            // The things of a check are read in their order, which no longer can be.
            changeDatabase(addon.id, "ALTER TABLE leaving_check_item RENAME COLUMN position TO gone")
            launchApp {
                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_new_check))))

                tapText(Res.string.leaving_back_home)

                // The hall reads the checks too, so it says the same, without a summary.
                waitUntilGone(getString(Res.string.leaving_back_home))
                waitUntilShown(Res.string.leaving_load_failed)
            }
            assertEquals(0, databaseNumber(addon.id, NOT_PUT_AWAY))
        }

    @Test
    fun `AC-68 the times of a check stay in the time zone it was started in`() =
        flow {
            // 21:56 there.
            inZone("Asia/Tokyo") {
                launchApp {
                    openCheck()
                    tapThing(getString(Res.string.leaving_thing_oven))
                    waitUntilShown(left(6, of = 7))
                }
            }
            launchApp {
                openCheck()
                leave()
                assertAtTheStamp()
                waitUntilShown(getString(Res.string.leaving_left_at, "21:56"))
                tapText(Res.string.leaving_done)
                waitUntilShown(getString(Res.string.leaving_left_today, "21:56"))
                waitUntilOne(row(getString(Res.string.leaving_thing_oven)) and hasText("21:56"))
            }
        }

    @Test
    fun `AC-126 AC-127 the stamp and the summary work with text twice as large`() =
        flow(fontScale = 2f) {
            launchApp {
                openCheck()
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
                leave()

                assertAtTheStamp()
                onNode(hasText(getString(Res.string.leaving_done)) and hasClickAction()).assertIsDisplayed()
                shownStamp()
                assertTapTargetsAreAccessible()
                assertTextsStayOnScreen()
                tapText(Res.string.leaving_done)

                waitUntilSummary()
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()
                listOf(Res.string.leaving_new_check, Res.string.leaving_back_home).forEach { label ->
                    val button = hasText(getString(label)) and hasClickAction()
                    onNode(button).performScrollTo().assertIsDisplayed()
                }
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_back_home)
                waitUntilAtTheLists()
            }
        }

    @Test
    fun `AC-60 AC-62 an open check of before the summary is not one and shows nothing`() =
        flow {
            launchApp {
                openCheck()
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
            }
            // Closed by the app on the next opening: not left, so there is no summary of it.
            clock.time = LEAVING + 13.hours
            launchApp {
                waitUntilAtTheLists()
                waitUntil(timeoutMillis = 5_000) { databaseNumber(addon.id, CLOSED) == 1L }
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_light_out))))
            }
        }
}
