package com.konolin.idontknow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.konolin.idontknow.core.addonapi.RoomColor
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.home.HomeContent
import com.konolin.idontknow.home.HomeUiState
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.day_monday
import com.konolin.idontknow.resources.home_add_room
import com.konolin.idontknow.resources.home_done_today
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.home_evening
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_night
import com.konolin.idontknow.resources.home_retry
import com.konolin.idontknow.resources.menu_floor
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.rearrange_done
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toInstant
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** The house. */
@OptIn(ExperimentalTestApi::class)
class HomeTest {
    private val addons = List(5) { FakeAddon(number = it + 1) }

    @Test
    fun `AC-7 rooms fill two to a floor from the ground floor up in the order they were added`() =
        shellWithRooms(3, 1, 2) {
            val first = room(3)
            val second = room(1)
            val upstairs = room(2)

            assertTrue(second.left > first.right)
            assertEquals(first.top, second.top)
            assertEquals(first.left, upstairs.left)
            assertTrue(upstairs.bottom < first.top)
        }

    @Test
    fun `AC-7 the large room is on the right on the ground floor and on the left above it`() =
        shellWithRooms(1, 2, 3, 4) {
            assertTrue(room(1).width < room(2).width)
            assertTrue(room(3).width > room(4).width)
        }

    @Test
    fun `AC-7 with larger text the rooms of a floor are as wide so that a name has space`() =
        shellWithRooms(1, 2, fontScale = 1.3f) {
            assertEquals(room(1).width.value, room(2).width.value, absoluteTolerance = 1f)
        }

    @Test
    fun `AC-7 the furniture has its own colours and stands on a wooden floor`() =
        shellWithRooms(1) {
            val room = onNodeWithText(getString(addons[0].displayName)).captureToImage().toPixelMap()
            // From the bottom of the room up, in the middle.
            val column = (room.height - 1 downTo 0).map { y -> room[room.width / 2, y].toHex() }

            val floor = column.takeWhile { it == 0xFFC7A785 }.size
            assertEquals(12, floor)
            // The one colour of the made-up furniture.
            assertEquals(0xFFC4604E, column[floor + 1])
        }

    @Test
    fun `AC-7 a room shows the addon's name and the room's name`() =
        shellWithRooms(1) {
            val room = onNodeWithText(getString(addons[0].displayName))

            room.assertIsDisplayed()
            assertContains(room.fetchSemanticsNode().config.toString(), getString(addons[0].roomName))
        }

    @Test
    fun `AC-9 and AC-10 without addons Home invites the user to the catalog`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp {
                waitUntilShown(Res.string.home_empty)
                onNodeWithText(getString(Res.string.home_add_room)).assertDoesNotExist()

                onNodeWithText(getString(Res.string.home_empty_action)).performClick()

                assertAddonsScreen()
            }
        }

    @Test
    fun `AC-53 a tick in a small room moves down before it cuts the name in two`() {
        val longName = FakeAddon(displayName = Res.string.menu_rearrange)
        longName.data.todayAnswer = TodayStatus.Done(Instant.parse("2026-12-28T08:00:00Z"))
        listOf(1f, 2f).forEach { fontScale ->
            runShellTest(longName, fontScale = fontScale) {
                launchApp { koin ->
                    koin.addToHouse(longName)
                    val tick = hasContentDescription(getString(Res.string.home_done_today))
                    waitUntilExactlyOneExists(tick, timeoutMillis = 5_000)
                    val name = onNodeWithText(getString(longName.displayName), useUnmergedTree = true).getBoundsInRoot()

                    assertEquals(
                        fontScale == 1f,
                        onNode(tick, useUnmergedTree = true).getBoundsInRoot().top < name.bottom,
                    )
                }
            }
        }
    }

    @Test
    fun `AC-53 a tick doesn't make the room higher`() {
        addons[0].data.todayAnswer = TodayStatus.Done(Instant.parse("2026-12-28T08:00:00Z"))
        shellWithRooms(1) {
            waitUntilExactlyOneExists(hasContentDescription(getString(Res.string.home_done_today)), 5_000)
            assertEquals(150.dp, room(1).height)
        }
    }

    @Test
    fun `AC-24 an added addon that this version doesn't have gets no room`() =
        runShellTest(addons[0], addons[1]) {
            launchApp { koin ->
                koin.addToHouse(addons[2], addons[0])

                waitUntilShown(addons[0].displayName)

                // It takes no place either: the first room is on the left.
                assertTrue(room(1).right < onNodeWithText(getString(Res.string.home_add_room)).getBoundsInRoot().left)
            }
        }

    @Test
    fun `AC-44 a list that can't be read is not called empty and can be read again`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin -> koin.addToHouse(addons[0]) }
            val list = root / "added-addons.json"
            val stored = FileSystem.SYSTEM.read(list) { readByteString() }
            // Nobody can read a directory as a file, like a list on a locked iPhone.
            FileSystem.SYSTEM.delete(list)
            FileSystem.SYSTEM.createDirectory(list)

            launchApp {
                waitUntilShown(Res.string.home_load_failed)
                onNodeWithText(getString(Res.string.home_empty)).assertDoesNotExist()
                assertTapTargetsAreAccessible()

                FileSystem.SYSTEM.delete(list)
                FileSystem.SYSTEM.write(list) { write(stored) }
                onNodeWithText(getString(Res.string.home_retry)).performClick()

                waitUntilShown(addons[0].displayName)
                onNodeWithText(getString(Res.string.home_load_failed)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-50 a room has the tint of its colour`() {
        val lilac = FakeAddon(roomColor = RoomColor.LILAC)
        runShellTest(lilac) {
            launchApp { koin ->
                koin.addToHouse(lilac)
                waitUntilShown(lilac.displayName)
                waitForIdle()

                val pixels = onNodeWithText(getString(lilac.displayName)).captureToImage().toPixelMap()
                val colors = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }

                // The light lilac of docs/design/direction.md.
                assertEquals(
                    0xFFE3DDEF,
                    colors
                        .groupingBy { it }
                        .eachCount()
                        .maxBy { it.value }
                        .key
                        .toHex(),
                )
            }
        }
    }

    @Test
    fun `AC-51 the next free place leads to the catalog`() =
        shellWithRooms(1, 2) {
            val free = onNodeWithText(getString(Res.string.home_add_room))
            // Both places on the ground floor are taken, so it is on a floor of its own.
            assertTrue(free.getBoundsInRoot().bottom < room(1).top)
            assertEquals(room(1).left, free.getBoundsInRoot().left)
            free.assert(hasText(getString(Res.string.menu_floor, 1)))

            free.performClick()

            assertAddonsScreen()
        }

    @Test
    fun `AC-51 there is no free place once every addon is added`() =
        shellWithRooms(1, 2, 3, 4, 5) {
            onNodeWithText(getString(Res.string.home_add_room)).assertDoesNotExist()
        }

    @Test
    fun `AC-52 a tall house opens at the ground floor and scrolls`() =
        runComposeUiTest {
            setContent {
                Box(Modifier.size(width = 360.dp, height = 300.dp)) {
                    HomeContent(
                        HomeUiState.Loaded(addons, doneToday = emptySet(), hasFreeRoom = false, wasReset = false),
                        {},
                        {},
                        {},
                    )
                }
            }
            val top = onNodeWithText(getString(addons[4].displayName))
            onNodeWithText(getString(addons[0].displayName)).assertIsDisplayed()
            top.assertIsNotDisplayed()

            top.performScrollTo()

            top.assertIsDisplayed()
        }

    @Test
    fun `AC-66 the line under the title names the day and its part and is right again after coming back`() {
        val zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kathmandu"))
        try {
            // 21:59 on Monday in Kathmandu.
            val clock = FakeClock(Instant.parse("2026-12-28T16:14:00Z"))
            runShellTest(addons[0], clock = clock) {
                launchApp {
                    val monday = getString(Res.string.day_monday)
                    onNodeWithText(getString(Res.string.home_evening, monday)).assertIsDisplayed()

                    leaveApp()
                    clock.time += 1.minutes
                    returnToApp()

                    onNodeWithText(getString(Res.string.home_night, monday)).assertIsDisplayed()
                }
            }
        } finally {
            TimeZone.setDefault(zone)
        }
    }

    @Test
    fun `AC-66 every day and every part of the day has its own words`() {
        val clock = FakeClock(Instant.DISTANT_PAST)
        runShellTest(addons[0], clock = clock) {
            launchApp {
                // 28 December 2026 is a Monday.
                mapOf(
                    "2026-12-28T08:00" to "Monday morning",
                    "2026-12-29T13:00" to "Tuesday afternoon",
                    "2026-12-30T18:00" to "Wednesday evening",
                    "2026-12-31T23:00" to "Thursday night",
                    "2027-01-01T08:00" to "Friday morning",
                    "2027-01-02T08:00" to "Saturday morning",
                    "2027-01-03T08:00" to "Sunday morning",
                ).forEach { (time, words) ->
                    leaveApp()
                    clock.time = LocalDateTime.parse(time).toInstant(TimeZoneContext.System.currentTimeZone())
                    returnToApp()

                    onNodeWithText(words).assertIsDisplayed()
                }
            }
        }
    }

    @Test
    fun `AC-67 the button in the top bar opens rearranging and back shows Home`() =
        shellWithRooms(1, 2) {
            onNodeWithContentDescription(getString(Res.string.menu_rearrange)).performClick()

            waitUntilShown(Res.string.rearrange_done)
            tap(Res.string.rearrange_done)
            waitUntilShown(addons[0].roomName)
        }

    @Test
    fun `AC-67 with one room there is nothing to rearrange`() =
        shellWithRooms(1) {
            onNodeWithContentDescription(getString(Res.string.menu_rearrange)).assertDoesNotExist()
        }

    /** Starts the app with these of the five [addons] added, in this order. */
    private fun shellWithRooms(
        vararg numbers: Int,
        fontScale: Float = 1f,
        test: suspend ComposeUiTest.() -> Unit,
    ) = runShellTest(*addons.toTypedArray(), fontScale = fontScale) {
        launchApp { koin ->
            koin.addToHouse(*numbers.map { addons[it - 1] }.toTypedArray())
            waitUntilShown(addons[numbers.last() - 1].displayName)
            waitForIdle()
            test()
        }
    }

    private suspend fun ComposeUiTest.room(number: Int) =
        onNodeWithText(getString(addons[number - 1].displayName)).getBoundsInRoot()

    private suspend fun ComposeUiTest.assertAddonsScreen() =
        onNode(isSelectable() and hasText(getString(Res.string.nav_addons))).assertIsSelected()
}

/** As written in docs/design/direction.md, opaque. */
fun Color.toHex(): Long = toArgb().toLong() and 0xFFFFFFFF
