package com.konolin.idontknow.addons.leavinghome.ui.summary

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.Mark
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.domain.shouldBe
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_all_things
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_everything_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_day
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_yesterday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished_yesterday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_today
import com.konolin.idontknow.addons.leavinghome.ui.longDate
import com.konolin.idontknow.addons.leavinghome.ui.shortDate
import com.konolin.idontknow.core.ui.resources.nav_back
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid
import com.konolin.idontknow.core.ui.resources.Res as CoreRes

private const val ZONE = "Europe/Berlin"

/** 13:56 on a Monday in Berlin. */
private val MONDAY = Instant.parse("2026-12-28T12:56:00Z")

private fun thing(
    number: Int,
    ticked: Boolean = true,
    isTake: Boolean = false,
): Checked {
    val item =
        Item(
            id = Uuid.random(),
            thing = null,
            ownId = null,
            isTake = isTake,
            name = "Test thing $number",
            picture = if (isTake) "keys" else "oven",
            kind = null,
            state = null,
            temperature = null,
            wordReady = null,
            wordOther = null,
            room = null,
            roomText = null,
            alwaysPhoto = false,
            onlyWhenEmpty = false,
            onlyToday = false,
        )
    return Checked(item, Mark(tickedAt = MONDAY.takeIf { ticked }, tickedFor = item.shouldBe))
}

private fun ended(
    endedAt: Instant = MONDAY,
    checks: List<Checked> = listOf(thing(1)),
    isClosed: Boolean = false,
    stamp: Stamp? = Stamp.TEAPOT,
) = EndedCheck(Uuid.random(), Uuid.random(), ZONE, endedAt, endedAt, isClosed, stamp, checks, emptyList())

/** The summary and the stamp in states that the twelve hours of a flow don't reach. */
@OptIn(ExperimentalTestApi::class)
class SummaryScreensTest {
    private var backs = 0
    private var homes = 0

    private fun ComposeUiTest.show(state: () -> SummaryUiState) {
        val actions = SummaryActions(onBack = { backs++ }, onNewCheck = {}, onHome = { homes++ })
        setContent { SummaryContent(state(), SnackbarHostState(), actions) }
    }

    private fun loaded(
        check: EndedCheck,
        now: Instant = check.endedAt,
    ) = SummaryUiState.Loaded(check, Uuid.random(), now, saveFailed = false)

    private fun ComposeUiTest.waitUntilShown(text: String) = waitUntilExactlyOneExists(hasText(text), 5_000)

    private fun assertLeftLine(
        left: String,
        now: String,
        expected: suspend () -> String,
    ) = runDesktopComposeUiTest(width = 360, height = 640) {
        show { loaded(ended(Instant.parse(left)), Instant.parse(now)) }
        waitUntilShown(expected())
    }

    @Test
    fun `AC-61 AC-68 leaving earlier in the day is today`() =
        assertLeftLine(
            "2026-12-28T12:56:00Z",
            "2026-12-28T22:59:00Z",
        ) { getString(Res.string.leaving_left_today, "13:56") }

    @Test
    fun `AC-61 AC-68 leaving before the last midnight is yesterday also over the new year`() =
        assertLeftLine(
            "2026-12-31T22:50:00Z",
            "2026-12-31T23:10:00Z",
        ) { getString(Res.string.leaving_left_yesterday, "23:50") }

    @Test
    fun `AC-68 an older day of this year has its weekday`() =
        assertLeftLine("2026-12-28T12:56:00Z", "2026-12-30T12:00:00Z") {
            getString(Res.string.leaving_left_day, "Mon 28 Dec", "13:56")
        }

    @Test
    fun `AC-68 a day of another year has its year and no weekday`() =
        assertLeftLine("2025-12-28T12:56:00Z", "2027-01-02T12:00:00Z") {
            getString(Res.string.leaving_left_day, "28 Dec 2025", "13:56")
        }

    @Test
    fun `AC-68 two days are two days also over the change to summer time`() =
        // 23:30 on Saturday, then 00:10 on Monday, with an hour less in between.
        assertLeftLine("2027-03-27T22:30:00Z", "2027-03-28T22:10:00Z") {
            getString(Res.string.leaving_left_day, "Sat 27 Mar", "23:30")
        }

    @Test
    fun `AC-68 every month and weekday has its short name`() =
        runDesktopComposeUiTest(width = 360, height = 1600) {
            val today = LocalDate(2026, 12, 31)
            setContent {
                Column {
                    (1..12).forEach { Text(shortDate(LocalDate(2026, it, 1))) }
                    // From Monday the 2nd to Sunday the 8th of March.
                    (2..8).forEach { Text(longDate(LocalDate(2026, 3, it), today)) }
                }
            }

            val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            months.forEach { waitUntilShown("1 $it") }
            listOf("Mon 2", "Tue 3", "Wed 4", "Thu 5", "Fri 6", "Sat 7", "Sun 8").forEach {
                waitUntilShown("$it Mar")
            }
        }

    @Test
    fun `AC-65 a closed check is not finished even with everything ticked and has no time of leaving`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            show { loaded(ended(isClosed = true, stamp = null)) }

            waitUntilShown(getString(Res.string.leaving_not_finished, 1, 1))
            onAllNodes(hasText(getString(Res.string.leaving_everything_checked))).assertCountEquals(0)
            onAllNodes(hasText("You left", substring = true)).assertCountEquals(0)
        }

    @Test
    fun `AC-66 AC-68 a closed check started today or yesterday is said so in words`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            var now by mutableStateOf(MONDAY)
            show { loaded(ended(isClosed = true, stamp = null), now) }
            waitUntilShown(getString(Res.string.leaving_not_finished_today, "13:56"))

            now = MONDAY + 1.days
            waitForIdle()

            waitUntilShown(getString(Res.string.leaving_not_finished_yesterday, "13:56"))
        }

    @Test
    fun `AC-67 back waits while the check is being deleted`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            show { SummaryUiState.Deleting }

            onNodeWithContentDescription(getString(CoreRes.string.nav_back)).performClick()

            assertEquals(0, backs)
        }

    @Test
    fun `AC-58 one thing is said as one thing`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            setContent { StampContent(loaded(ended()), onDone = {}) }

            waitUntilShown(getPluralString(Res.plurals.leaving_all_things, 1, 1))
        }

    @Test
    fun `AC-58 each of the 24 stamps has its name and its word`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            var stamp by mutableStateOf(Stamp.HERON)
            setContent { StampContent(loaded(ended(stamp = stamp)), onDone = {}) }
            val words =
                "heron, teapot, lighthouse, snail, cactus, moon, sailboat, mushroom, pear, whale, balloon, fox, owl, " +
                    "penguin, octopus, bee, hedgehog, lemon, tent, rocket, snowman, bicycle, umbrella, cat"
            val spec = words.split(", ")
            assertEquals(24, Stamp.entries.size)

            Stamp.entries.zip(spec).forEach { (next, word) ->
                stamp = next
                waitForIdle()
                waitUntilShown(getString(Res.string.leaving_stamp_today, word))
                val name = word.replaceFirstChar(Char::uppercase)
                onNode(hasContentDescription(getString(Res.string.leaving_stamp_label, name))).assertExists()
            }
        }

    @Test
    fun `AC-60 the back arrow of the summary leaves and does not put it away`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            show { loaded(ended()) }

            onNode(hasContentDescription(getString(CoreRes.string.nav_back))).performClick()
            waitForIdle()

            assertEquals(1 to 0, backs to homes)
        }

    @Test
    fun `AC-127 a long summary scrolls and its buttons stay on the screen`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            show { loaded(ended(checks = List(40) { thing(it) })) }
            val home = hasText(getString(Res.string.leaving_back_home)) and hasClickAction()

            onNode(home).assertIsDisplayed()
            val last = onNode(hasText("Test thing 39"))
            last.assertIsNotDisplayed()
            last.performScrollTo().assertIsDisplayed()
            onNode(home).assertIsDisplayed()
        }

    @Test
    fun `AC-127 on a low screen the whole summary scrolls down to its buttons`() =
        runDesktopComposeUiTest(width = 640, height = 360) {
            show { loaded(ended(checks = List(40) { thing(it) })) }
            val home = hasText(getString(Res.string.leaving_back_home)) and hasClickAction()

            onNode(home).performScrollTo().assertIsDisplayed()
            onNode(home).performClick()
            waitForIdle()

            assertEquals(1, homes)
        }
}
