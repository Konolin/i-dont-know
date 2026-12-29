package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.home_done_today
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_retry
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_today
import com.konolin.idontknow.resources.today_done
import com.konolin.idontknow.resources.today_done_at
import com.konolin.idontknow.resources.today_todo
import com.konolin.idontknow.resources.today_unknown
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toInstant
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

/** What the addons say about today, on Home and on the Today screen. */
@OptIn(ExperimentalTestApi::class)
class TodayTest {
    private val first = FakeAddon(1)
    private val second = FakeAddon(2)
    private val third = FakeAddon(3)

    @Test
    fun `AC-54 the addons are listed in room order under done with the time and under not yet`() =
        runShellTest(first, second, third) {
            launchApp { koin ->
                koin.addToHouse(third, first, second)
                second.data.todayAnswer = doneAt(hour = 8, minute = 5)
                third.data.todayAnswer = doneAt(hour = 21, minute = 40)
                openTab(Res.string.nav_today)

                waitUntilExactlyOneExists(row(third, getString(Res.string.today_done_at, "21:40")), 5_000)
                val tops =
                    listOf(
                        onNode(isHeading() and hasText(getString(Res.string.today_done))),
                        onNode(row(third)),
                        onNode(row(second, getString(Res.string.today_done_at, "08:05"))),
                        onNode(isHeading() and hasText(getString(Res.string.today_todo))),
                        onNode(row(first)),
                    ).map { it.getBoundsInRoot().top }
                assertEquals(tops.sorted(), tops)
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-54 a heading without addons under it is not shown`() =
        runShellTest(first) {
            launchApp { koin ->
                koin.addToHouse(first)
                openTab(Res.string.nav_today)
                waitUntilShown(Res.string.today_todo)
                onNodeWithText(getString(Res.string.today_done)).assertDoesNotExist()

                first.data.todayAnswer = doneAt(hour = 8, minute = 5)
                openTab(Res.string.nav_home)
                openTab(Res.string.nav_today)
                waitUntilShown(Res.string.today_done)
                onNodeWithText(getString(Res.string.today_todo)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-55 an addon that can't tell is under not yet, says so, and has no tick on Home`() =
        runShellTest(first) {
            launchApp { koin ->
                koin.addToHouse(first)
                first.data.todayAnswer = TodayStatus.Unknown
                openTab(Res.string.nav_today)

                waitUntilExactlyOneExists(row(first, getString(Res.string.today_unknown)), 5_000)
                onNodeWithText(getString(Res.string.today_todo)).assertIsDisplayed()

                openTab(Res.string.nav_home)
                waitUntilShown(first.displayName)
                onNodeWithContentDescription(getString(Res.string.home_done_today)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-56 a row opens the addon and back shows Today again`() =
        runShellTest(first) {
            launchApp { koin ->
                koin.addToHouse(first)
                openTab(Res.string.nav_today)
                tap(first.displayName)

                waitUntilShown(FakeAddon.openDetailLabel)
                pressBack()
                waitUntilShown(Res.string.today_todo)
            }
        }

    @Test
    fun `AC-56 without addons Today leads to the catalog`() =
        runShellTest(first) {
            launchApp {
                openTab(Res.string.nav_today)
                waitUntilShown(Res.string.home_empty)
                assertTapTargetsAreAccessible()

                tap(Res.string.home_empty_action)
                waitUntilShown(Res.string.addons_add)
            }
        }

    @Test
    fun `AC-65 while the list can't be read Today says so and can try again`() =
        runShellTest(first) {
            val list = root / "added-addons.json"
            FileSystem.SYSTEM.createDirectories(list)
            launchApp {
                openTab(Res.string.nav_today)
                waitUntilShown(Res.string.home_load_failed)
                onNodeWithText(getString(Res.string.home_empty)).assertDoesNotExist()

                FileSystem.SYSTEM.delete(list)
                tap(Res.string.home_retry)
                waitUntilShown(Res.string.home_empty)
            }
        }

    @Test
    fun `AC-53 only the room of an addon that was used today has a tick`() =
        runShellTest(first, second) {
            launchApp { koin ->
                second.data.add()
                koin.addToHouse(first, second)

                waitUntilTicked(1)
                onNode(row(second) and hasTick()).assertIsDisplayed()
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-53 Home asks again when the user comes back from the addon`() =
        runShellTest(first) {
            launchApp { koin ->
                koin.addToHouse(first)
                tap(first.displayName)
                waitUntilShown(FakeAddon.openDetailLabel)
                first.data.add()
                pressBack()

                waitUntilTicked(1)
            }
        }

    @Test
    fun `AC-53 Home and Today ask again when the app returns to the foreground on the next day`() =
        runShellTest(first) {
            launchApp { koin ->
                first.data.todayAnswer = doneAt(hour = 23, minute = 50)
                koin.addToHouse(first)
                waitUntilTicked(1)

                leaveApp()
                first.data.todayAnswer = TodayStatus.NotYet
                returnToApp()
                waitUntilTicked(0)

                openTab(Res.string.nav_today)
                waitUntilShown(Res.string.today_todo)
                leaveApp()
                first.data.todayAnswer = doneAt(hour = 0, minute = 10)
                returnToApp()
                waitUntilShown(Res.string.today_done)
            }
        }

    @Test
    fun `AC-54 and AC-55 each group keeps the room order and only an addon that can't tell says so`() {
        val fourth = FakeAddon(4)
        runShellTest(first, second, third, fourth) {
            launchApp { koin ->
                koin.addToHouse(fourth, third, second, first)
                // The later room has the later time, so ordering the group by time, latest first, would show.
                fourth.data.todayAnswer = doneAt(hour = 7, minute = 0)
                second.data.todayAnswer = doneAt(hour = 9, minute = 0)
                third.data.todayAnswer = TodayStatus.Unknown
                openTab(Res.string.nav_today)

                waitUntilExactlyOneExists(row(third, getString(Res.string.today_unknown)), 5_000)
                val tops =
                    listOf(fourth, second, third, first).map { onNode(row(it)).getBoundsInRoot().top }
                assertEquals(tops.sorted(), tops)
                onNode(row(first, getString(Res.string.today_unknown))).assertDoesNotExist()
            }
        }
    }

    @Test
    fun `AC-54 the time is the one where the phone is, also after a flight`() {
        val zone = TimeZone.getDefault()
        // Neither UTC nor a whole number of hours away from it.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kathmandu"))
        try {
            runShellTest(first) {
                launchApp { koin ->
                    first.data.todayAnswer = TodayStatus.Done(Instant.parse("2026-01-15T03:00:00Z"))
                    koin.addToHouse(first)
                    openTab(Res.string.nav_today)

                    waitUntilExactlyOneExists(row(first, getString(Res.string.today_done_at, "08:45")), 5_000)

                    leaveApp()
                    TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"))
                    returnToApp()

                    waitUntilExactlyOneExists(row(first, getString(Res.string.today_done_at, "12:00")), 5_000)
                }
            }
        } finally {
            TimeZone.setDefault(zone)
        }
    }

    private fun doneAt(
        hour: Int,
        minute: Int,
    ) = TodayStatus.Done(
        LocalDateTime(2026, 1, 15, hour, minute).toInstant(TimeZoneContext.System.currentTimeZone()),
    )

    private suspend fun row(
        addon: FakeAddon,
        vararg texts: String,
    ) = texts.fold(hasClickAction() and hasText(getString(addon.displayName))) { row, text -> row and hasText(text) }

    private suspend fun hasTick() = hasContentDescription(getString(Res.string.home_done_today))

    private suspend fun ComposeUiTest.waitUntilTicked(rooms: Int) {
        val label = getString(Res.string.home_done_today)
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithContentDescription(label).fetchSemanticsNodes().size == rooms }
    }
}
