package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.konolin.idontknow.addons.leavinghome.domain.SettingsRepository
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_check_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_check_delete_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_card
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_short
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_everything_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_card
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_day
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_11
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_12
import com.konolin.idontknow.addons.leavinghome.resources.leaving_new_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_no_checks
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished_since
import com.konolin.idontknow.addons.leavinghome.resources.leaving_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_yesterday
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
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** 13:56 on a Saturday, three days before the phone's present time. */
private val SATURDAY = LEAVING - 3.days

private const val STAMPS_AS_HERON = "UPDATE leaving_check SET stamp = 'heron' WHERE stamp IS NOT NULL"

/** Refuses that a check is deleted, after its things already are. */
private const val REFUSE_DELETE =
    "CREATE TRIGGER refuse BEFORE DELETE ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END"

/** The earlier checks, one of them and its deletion (004 T8). */
@OptIn(ExperimentalTestApi::class)
class HistoryFlowTest {
    private val addon = LeavingHomeAddon()
    private val clock = FakeClock(LEAVING)

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = inZone(HOME_ZONE) { runAddonFlowTest(addon, clock, fontScale, test) }

    private suspend fun today() = getString(Res.string.leaving_today)

    private suspend fun yesterday() = getString(Res.string.leaving_yesterday)

    private suspend fun short(
        ticked: Int,
        of: Int = 7,
    ) = getString(Res.string.leaving_count_short, ticked, of)

    private suspend fun result(ticked: Int) = getString(Res.string.leaving_count_checked, ticked, 7)

    private suspend fun heron() = getString(Res.string.leaving_stamp_label, "Heron")

    private suspend fun december(year: Int) = "${getString(Res.string.leaving_month_12)} $year"

    private suspend fun since(
        checks: Int,
        day: String,
    ) = getPluralString(Res.plurals.leaving_history_count, checks, checks, day)

    /** A stamp of the history with the day and what stands under it. */
    private fun stamped(
        day: String,
        detail: String,
    ): SemanticsMatcher = tappable(day) and hasText(detail)

    private fun ComposeUiTest.placeOf(matcher: SemanticsMatcher): Pair<Float, Float> {
        waitUntilOne(matcher)
        val place = onNode(matcher).fetchSemanticsNode().positionInRoot
        return place.y to place.x
    }

    private suspend fun ComposeUiTest.assertCardClosed() {
        waitForIdle()
        assertEquals(0, howMany(tappable(getString(Res.string.leaving_open))))
    }

    private suspend fun ComposeUiTest.openCheckOf(
        day: String,
        detail: String,
    ) {
        tap(stamped(day, detail))
        tapText(Res.string.leaving_open)
        waitUntilShown(Res.string.leaving_check_delete)
    }

    private suspend fun ComposeUiTest.deleteShownCheck() {
        tapText(Res.string.leaving_check_delete)
        waitUntilOne(inDialog(getString(Res.string.leaving_check_delete_title)))
        tapText(Res.string.leaving_delete)
    }

    @Test
    fun `AC-6 AC-63 with no finished check the history says so and counts nothing`() =
        flow {
            launchApp {
                waitUntilStarted()
                openHistory()

                waitUntilShown(Res.string.leaving_history_empty)
                waitUntilShown(Res.string.leaving_history)
                assertEquals(0, howMany(hasText("since", substring = true)))
                assertTapTargetsAreAccessible()

                pressBack()
                waitUntilShown(Res.string.leaving_no_checks)
            }
        }

    @Test
    fun `AC-63 AC-68 stamps stand newest first under their months with the day and the time or the count`() =
        flow {
            launchApp { koin ->
                // In another order than they are to stand in.
                leftAt(koin, clock, Instant.parse("2026-11-03T08:00:00Z"), ticked = 1)
                leftAt(koin, clock, LEAVING, ticked = 7)
                leftAt(koin, clock, Instant.parse("2025-12-30T08:00:00Z"), ticked = 7)
                leftAt(koin, clock, LEAVING - 1.days, ticked = 6)
                // One of them is older than checks are kept unless the user says so.
                assertNull(koin.get<SettingsRepository>().setHistoryDays(null))
            }
            launchApp {
                waitUntilStarted()
                openHistory()

                waitUntilShown(since(4, "30 December 2025"))
                val inOrder =
                    listOf(
                        hasText(december(2026)),
                        stamped(today(), "13:56"),
                        stamped(yesterday(), short(6)),
                        hasText("${getString(Res.string.leaving_month_11)} 2026"),
                        stamped("Tue 3 Nov", short(1)),
                        hasText(december(2025)),
                        stamped("30 Dec 2025", "09:00"),
                    ).map { stamp -> placeOf(stamp) }
                assertEquals(inOrder.sortedWith(compareBy({ at -> at.first }, { at -> at.second })), inOrder)
                assertEquals(inOrder.distinct(), inOrder)
                // With everything ticked the time stands there and no count.
                assertEquals(0, howMany(hasText(short(7))))
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()
            }
        }

    @Test
    fun `AC-63 one check of this year is counted as one with its date without the year`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, Instant.parse("2026-11-03T08:00:00Z")) }
            launchApp {
                waitUntilStarted()
                openHistory()

                waitUntilShown(since(1, "3 ${getString(Res.string.leaving_month_11)}"))
            }
        }

    @Test
    fun `AC-63 AC-65 a closed check stands under the day it was started with a count and an empty stamp`() =
        flow {
            // Started at 23:00 on the last Monday of November and closed the next morning, in December.
            val started = Instant.parse("2026-11-30T22:00:00Z")
            clock.time = started
            launchApp {
                waitUntilStarted()
                tap(tappable(getString(Res.string.leaving_start)))
                tapThing(getString(Res.string.leaving_thing_oven))
                waitUntilShown(left(6, of = 7))
            }
            clock.time = started + 13.hours
            launchApp {
                waitUntilStarted()
                waitUntil(timeoutMillis = 5_000) { databaseNumber(addon.id, CLOSED) == 1L }
            }
            clock.time = LEAVING
            launchApp { koin -> leftAt(koin, clock, started - 1.hours, ticked = 7) }
            changeDatabase(addon.id, STAMPS_AS_HERON)
            launchApp {
                waitUntilStarted()
                openHistory()

                val closed = stamped("Mon 30 Nov", short(1))
                val finished = stamped("Mon 30 Nov", "22:00")
                // Newest first: it was started an hour after the other one was left.
                val first = placeOf(closed)
                val second = placeOf(finished)
                assertEquals(true, compareValuesBy(first, second, { at -> at.first }, { at -> at.second }) < 0)
                assertEquals(0, howMany(hasText(december(2026))))
                assertEquals(0, howMany(closed and hasContentDescription(heron())))
                waitUntilOne(finished and hasContentDescription(heron()))
                // The empty stamp takes the same room as one with a picture.
                assertEquals(
                    onNode(finished).fetchSemanticsNode().size,
                    onNode(closed).fetchSemanticsNode().size,
                )

                tap(closed)

                waitUntilShown("Mon 30 Nov, 23:00")
                waitUntilShown(getString(Res.string.leaving_not_finished, 1, 7))
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_open)

                waitUntilShown(getString(Res.string.leaving_not_finished_since, "Mon 30 Nov", "23:00"))
                waitUntilShown(getString(Res.string.leaving_not_finished, 1, 7))
                waitUntilShown(Res.string.leaving_check_delete)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_left_day, "Tue 1 Dec", "11:00"))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_new_check))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_back_home))))
            }
        }

    @Test
    fun `AC-63 AC-68 a check stands under the month and day of the time zone it was started in`() =
        flow {
            // 20:00 on 30 November in Berlin, which is 05:00 on 1 December in Tokyo.
            inZone("Asia/Tokyo") {
                launchApp { koin -> leftAt(koin, clock, Instant.parse("2026-11-30T20:00:00Z"), ticked = 7) }
            }
            launchApp {
                waitUntilStarted()
                openHistory()

                waitUntilOne(stamped("Tue 1 Dec", "05:00"))
                waitUntilShown(december(2026))
                waitUntilShown(since(1, "1 ${getString(Res.string.leaving_month_12)}"))
                assertEquals(0, howMany(hasText("${getString(Res.string.leaving_month_11)} 2026")))
            }
        }

    @Test
    fun `AC-64 a tap on a stamp shows its card which closes again`() =
        flow {
            launchApp { koin ->
                leftAt(koin, clock, SATURDAY, ticked = 1)
                leftAt(koin, clock, LEAVING - 1.days, ticked = 7)
            }
            // The older one has a stamp, the newer one none, as when stamps are off.
            changeDatabase(addon.id, STAMPS_AS_HERON)
            changeDatabase(
                addon.id,
                "UPDATE leaving_check SET stamp = NULL WHERE endedAt = ${(LEAVING - 1.days).toEpochMilliseconds()}",
            )
            launchApp {
                waitUntilStarted()
                openHistory()
                val older = stamped("Sat 26 Dec", short(1))
                val newer = stamped(yesterday(), "13:56")
                waitUntilOne(older and hasContentDescription(heron()))
                assertEquals(0, howMany(newer and hasContentDescription(heron())))
                assertCardClosed()

                tap(older)

                waitUntilShown("Sat 26 Dec, 13:56")
                waitUntilShown(getString(Res.string.leaving_history_card, "Heron", result(1)))
                waitUntilOne(tappable(getString(Res.string.leaving_open)))
                onNode(older).assertIsSelected()
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()

                tapDescription(getString(Res.string.leaving_close_card))

                assertCardClosed()
                assertEquals(0, howMany(hasText("Sat 26 Dec, 13:56")))

                // Without a stamp the card has the result alone.
                tap(newer)

                waitUntilShown("${yesterday()}, 13:56")
                waitUntilShown(getString(Res.string.leaving_everything_checked))
                assertEquals(0, howMany(hasText("Heron", substring = true)))
            }
        }

    @Test
    fun `AC-66 an earlier check shows its summary with Delete and back returns to the history`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, SATURDAY, ticked = 1) }
            launchApp {
                waitUntilStarted()
                openHistory()

                openCheckOf("Sat 26 Dec", short(1))

                waitUntilShown(result(1))
                waitUntilShown(getString(Res.string.leaving_left_day, "Sat 26 Dec", "13:56"))
                waitUntilOne(thingCalled(getString(Res.string.leaving_thing_oven)))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_new_check))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_back_home))))
                assertTapTargetsAreAccessible()

                pressBack()

                waitUntilShown(since(1, "26 ${getString(Res.string.leaving_month_12)}"))
            }
        }

    @Test
    fun `AC-67 deleting an earlier check asks first and Cancel or back keeps it`() =
        flow {
            launchApp { koin ->
                leftAt(koin, clock, SATURDAY, ticked = 1)
                leftAt(koin, clock, LEAVING - 1.days, ticked = 7)
            }
            launchApp {
                waitUntilStarted()
                openHistory()
                openCheckOf("Sat 26 Dec", short(1))

                tapText(Res.string.leaving_check_delete)
                waitUntilOne(inDialog(getString(Res.string.leaving_check_delete_title)))
                waitUntilOne(inDialog(getString(Res.string.leaving_delete)))
                assertTapTargetsAreAccessible()
                tapText(Res.string.leaving_cancel)
                assertNoDialog()

                tapText(Res.string.leaving_check_delete)
                waitUntilOne(inDialog(getString(Res.string.leaving_check_delete_title)))
                pressBack()
                assertNoDialog()
                waitUntilShown(result(1))
            }
            assertEquals(2, databaseNumber(addon.id, ENDED))
            assertEquals(0, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-67 AC-121 a confirmed delete returns to the history and the check stays gone`() =
        flow {
            launchApp { koin ->
                leftAt(koin, clock, SATURDAY, ticked = 1)
                leftAt(koin, clock, LEAVING - 1.days, ticked = 7)
            }
            launchApp {
                waitUntilStarted()
                openHistory()
                openCheckOf("Sat 26 Dec", short(1))

                deleteShownCheck()

                waitUntilShown(since(1, "28 ${getString(Res.string.leaving_month_12)}"))
                waitUntilOne(stamped(yesterday(), "13:56"))
                assertEquals(0, howMany(hasText("Sat 26 Dec", substring = true)))
                assertNoDialog()
                assertCardClosed()
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_load_failed))))
            }
            launchApp {
                waitUntilStarted()
                openHistory()
                waitUntilShown(since(1, "28 ${getString(Res.string.leaving_month_12)}"))
                assertEquals(0, howMany(hasText("Sat 26 Dec", substring = true)))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(7, databaseNumber(addon.id, CHECKED_THINGS))
            // The check and its seven things (AC-121).
            assertEquals(8, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-7 AC-67 deleting the only check from the hall leaves the hall and the history without one`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, SATURDAY) }
            launchApp {
                waitUntilStarted()
                tap(tappable("Sat 26 Dec, 13:56"))
                waitUntilShown(Res.string.leaving_check_delete)

                deleteShownCheck()

                waitUntilShown(Res.string.leaving_no_checks)
                openHistory()
                waitUntilShown(Res.string.leaving_history_empty)
            }
            launchApp { waitUntilShown(Res.string.leaving_no_checks) }
            assertEquals(0, databaseNumber(addon.id, CHECKS))
        }

    @Test
    fun `AC-110 a check that can't be deleted stays as it was and says so`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, SATURDAY, ticked = 1) }
            changeDatabase(addon.id, REFUSE_DELETE)
            launchApp {
                waitUntilStarted()
                openHistory()
                openCheckOf("Sat 26 Dec", short(1))

                deleteShownCheck()

                waitUntilShown(Res.string.leaving_delete_failed)
                waitUntilShown(result(1))
                waitUntilShown(Res.string.leaving_check_delete)
                pressBack()
                waitUntilOne(stamped("Sat 26 Dec", short(1)))
            }
            launchApp {
                waitUntilStarted()
                openHistory()
                openCheckOf("Sat 26 Dec", short(1))
                waitUntilShown(result(1))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
            assertEquals(7, databaseNumber(addon.id, CHECKED_THINGS))
            assertEquals(0, databaseNumber(addon.id, DELETED))
        }

    @Test
    fun `AC-108 a history that can't be read says so and not that there is none`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, SATURDAY) }
            launchApp {
                waitUntilShown("Sat 26 Dec, 13:56")
                // The hall has read already; the history reads anew.
                changeDatabase(addon.id, "ALTER TABLE leaving_check_item RENAME COLUMN position TO gone")

                openHistory()

                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_history_empty))))
                assertEquals(0, howMany(hasText("since", substring = true)))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-108 an earlier check that can't be read says so and shows no result`() =
        flow {
            launchApp { koin -> leftAt(koin, clock, SATURDAY, ticked = 1) }
            launchApp {
                waitUntilStarted()
                openHistory()
                tap(stamped("Sat 26 Dec", short(1)))
                waitUntilOne(tappable(getString(Res.string.leaving_open)))
                // The history has read already; the summary reads anew.
                changeDatabase(addon.id, "ALTER TABLE leaving_check_item RENAME COLUMN position TO gone")

                tapText(Res.string.leaving_open)

                waitUntilShown(Res.string.leaving_load_failed)
                assertEquals(0, howMany(hasText(result(1))))
                assertEquals(0, howMany(hasText(getString(Res.string.leaving_check_delete))))
            }
            assertEquals(1, databaseNumber(addon.id, ENDED))
        }

    @Test
    fun `AC-126 AC-127 the history and an earlier check work with text twice as large`() =
        flow(fontScale = 2f) {
            launchApp { koin ->
                // Twelve checks on twelve days of December, the oldest far down.
                (1..12).forEach { leftAt(koin, clock, LEAVING - it.days - 1.minutes, ticked = 7) }
            }
            launchApp {
                waitUntilStarted()
                openHistory()
                waitUntilShown(since(12, "17 ${getString(Res.string.leaving_month_12)}"))
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()

                val oldest = stamped("Thu 17 Dec", "13:55")
                onNode(hasScrollToNodeAction()).performScrollToNode(oldest)
                onNode(oldest).assertIsDisplayed()
                tap(oldest)

                waitUntilShown("Thu 17 Dec, 13:55")
                onNode(tappable(getString(Res.string.leaving_open))).assertIsDisplayed()
                onNode(hasContentDescription(getString(Res.string.leaving_close_card))).assertIsDisplayed()
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()
                assertTapTargetsAreBigEnough()
                tapText(Res.string.leaving_open)

                waitUntilShown(Res.string.leaving_check_delete)
                onNode(tappable(getString(Res.string.leaving_check_delete))).performScrollTo().assertIsDisplayed()
                assertTextsStayOnScreen()
                assertTapTargetsAreAccessible()
                deleteShownCheck()
                waitUntilShown(since(11, "18 ${getString(Res.string.leaving_month_12)}"))
            }
        }
}
