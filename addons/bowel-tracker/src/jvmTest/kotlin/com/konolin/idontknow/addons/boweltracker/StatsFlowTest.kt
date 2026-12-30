package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.BERLIN
import com.konolin.idontknow.addons.boweltracker.data.BUILT_IN_NAMES
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.placeName
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_0
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_after
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_before
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_many
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_keeps
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_paid
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_refund
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_total
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_year
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_not_medical_advice
import com.konolin.idontknow.addons.boweltracker.resources.bowel_records
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_all
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_calendar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** The stats, from the mirror in the room down to the database file. NOW is Monday 7 December 2026, 10:00. */
@OptIn(ExperimentalTestApi::class)
class StatsFlowTest {
    /** The stats work on the thread that asks, so that nothing is still running when a test ends. */
    private val addon = BowelTrackerAddon(worker = Dispatchers.Unconfined)

    @Test
    fun `AC-102 AC-103 AC-105 the mirror opens an empty month without cards`() =
        runFlow {
            launchApp {
                openStats()
                shown(Res.string.bowel_stats_empty)
                shown("December 2026")
                shown("0 on 0 days")
                shown(Res.string.bowel_calendar_0)
                shown("Mon 7 Dec: 0")
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_before)).assertIsNotEnabled()
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_after)).assertIsNotEnabled()
                onNodeWithText(getString(Res.string.bowel_stats_all)).assertDoesNotExist()
                onNode(tab(Res.string.bowel_stats_calendar)).assertIsSelected()
                onNode(tab(Res.string.bowel_stats_company)).performClick()
                onNode(tab(Res.string.bowel_stats_company)).assertIsSelected()
                onNodeWithText("December 2026").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-103 AC-104 each day counts its entries in the zone they were logged in and months can be turned`() =
        runFlow {
            launchApp { koin ->
                koin.add(entry(back = 1.hours))
                koin.add(entry(back = 1.days))
                // 23:00 on the 6th here, which was noon on the 7th where it was logged.
                koin.add(entry(back = 11.hours), TimeZoneContext.System.get("Pacific/Auckland"))
                koin.add(entry(back = 30.days))
            }

            launchApp {
                openStats()
                shown("4 entries since 7 Nov")
                shown("3 on 2 days")
                shown("Mon 7 Dec: 2")
                shown(Res.string.bowel_calendar_2)
                onNode(hasContentDescription("6 December: 1")).performScrollTo().performClick()
                shown("Sun 6 Dec: 1")
                shown(Res.string.bowel_calendar_1)
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_after)).assertIsNotEnabled()
                onNodeWithContentDescription(
                    getString(Res.string.bowel_calendar_before),
                ).performScrollTo().performClick()
                shown("November 2026")
                shown("1 on 1 day")
                shown("Sat 7 Nov: 1")
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_before)).assertIsNotEnabled()
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_after)).assertIsEnabled()
                // A day without one can be asked about too.
                onNode(hasContentDescription("2 November: 0")).performScrollTo().performClick()
                shown("Mon 2 Nov: 0")
            }
        }

    @Test
    fun `AC-105 the cards say what the entries add up to`() =
        runFlow {
            launchApp { koin ->
                koin.add(entry(back = 1.hours, halves = 6, minutes = 100, kinds = setOf(EntryKind.EASY)))
                koin.add(
                    entry(back = 7.hours, halves = 0, minutes = 3, type = StoolType.SOFT_SERVE).copy(place = AT_WORK),
                )
            }

            launchApp {
                openStats()
                shown(Res.string.bowel_stats_all)
                onNodeWithText(getString(Res.string.bowel_stats_empty)).assertDoesNotExist()
                shown("1 h 43 min")
                shown("That is one film, minus the ending.")
                shown("1.4 rolls used up")
                shown("Next to each other: 0.1 m, or 2 ducks")
                shown("1 of 2 in the morning. A morning person, technically")
                shown("Mondays are busy")
                shown("One roll for every visit")
                shown("Most ordered: soft serve")
                shown("1 of 1 times you looked")
                shown(Res.string.bowel_records)
                shown("100 min")
                shown("7 Dec, Work. Barely a visit")
                shown("03:00")
                shown("1.5 of 5")
            }
        }

    @Test
    fun `AC-50 entries that can't be read show no number`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours)) }
            changeDatabase(addon.id, "UPDATE bowel_entry SET ratingHalfPoints = 99")

            launchApp {
                openStats()
                shown(Res.string.bowel_load_failed)
                onNodeWithText("December 2026").assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_stats_empty)).assertDoesNotExist()
                onNode(tab(Res.string.bowel_stats_company)).performClick()
                shown(Res.string.bowel_load_failed)
            }
        }

    @Test
    fun `AC-50 places or settings that can't be read show no number in the stats`() =
        runFlow {
            launchApp { koin ->
                koin.add(entry(back = 1.hours))
                // No entry is there, so only the places themselves can tell that they can't be read.
                assertIs<Outcome.Success<*>>(koin.get<PlaceRepository>().add(placeName("Test gym"), BUILT_IN_NAMES))
                assertNull(koin.get<BowelSettingsRepository>().change { it.copy(guessMinutes = false) })
            }
            val damages =
                listOf(
                    "UPDATE bowel_settings SET payCurrency = 'XXX'" to
                        "UPDATE bowel_settings SET payCurrency = 'EUR'",
                    "UPDATE bowel_place SET name = ''" to "UPDATE bowel_place SET name = 'Test gym'",
                )

            damages.forEach { (damage, repair) ->
                changeDatabase(addon.id, damage)
                launchApp {
                    openStats()
                    shown(Res.string.bowel_load_failed)
                    onNodeWithText("December 2026").assertDoesNotExist()
                    onNodeWithText("1 entry since 7 Dec").assertDoesNotExist()
                    onNodeWithText(getString(Res.string.bowel_stats_all)).assertDoesNotExist()
                }
                changeDatabase(addon.id, repair)
            }
        }

    @Test
    fun `AC-102 the whole mirror opens the stats and coming back to the app keeps the open tab`() =
        runFlow {
            launchApp {
                val mirror = hasText(getString(Res.string.bowel_stats)) and hasClickAction()
                waitUntilExactlyOneExists(mirror, timeoutMillis = 5_000)
                // Far from the word on it.
                onNode(mirror).assertHeightIsAtLeast(90.dp).performTouchInput { click(Offset(centerX, height * 0.1f)) }
                waitUntilExactlyOneExists(tab(Res.string.bowel_stats_tiers), timeoutMillis = 5_000)
                onNode(hasText(getString(Res.string.bowel_stats)) and isHeading()).assertExists()
                onNode(tab(Res.string.bowel_stats_tiers)).performClick()

                leaveApp()
                waitForIdle()
                returnToApp()
                waitForIdle()

                onNode(tab(Res.string.bowel_stats_tiers)).assertIsSelected()
                onNodeWithText("December 2026").assertDoesNotExist()
                onNode(tab(Res.string.bowel_stats_calendar)).performClick()
                shown("December 2026")
            }
        }

    @Test
    fun `AC-103 AC-104 a month with a change of the clocks keeps every entry on its own day`() =
        runFlow(phone = "Europe/Berlin") {
            launchApp { koin ->
                // The clocks in Berlin go back on 25 October 2026 at 03:00. All of these are at night there.
                listOf(
                    "2026-10-24T21:30:00Z", // 24th 23:30
                    "2026-10-24T22:30:00Z", // 25th 00:30
                    "2026-10-25T00:30:00Z", // 25th 02:30 before the change
                    "2026-10-25T01:30:00Z", // 25th 02:30 after it
                    "2026-10-25T22:30:00Z", // 25th 23:30
                    "2026-10-31T22:30:00Z", // 31st 23:30
                ).forEach { koin.add(entry(back = NOW - Instant.parse(it)), BERLIN) }
            }

            launchApp {
                openStats()
                shown("December 2026")
                turnBack()
                shown("November 2026")
                // A month without entries marks its first day.
                shown("Sun 1 Nov: 0")
                turnBack()
                shown("October 2026")
                shown("6 on 3 days")
                shown("Sat 31 Oct: 1")
                tile("24 October: 1").assertExists()
                tile("26 October: 0").assertExists()
                tile("31 October: 1").assertExists()
                tile("25 October: 4").performScrollTo().performClick()
                shown("Sun 25 Oct: 4")
                shown(Res.string.bowel_calendar_many)
                tile("25 October: 4").assertIsSelected()
                tile("31 October: 1").assertIsNotSelected()
                // Weeks start on Monday, so the 1st stands under Thursday.
                val thursday = onNodeWithText("Thu").fetchSemanticsNode()
                val first = tile("1 October: 0").fetchSemanticsNode()
                assertEquals(
                    thursday.positionInRoot.x + thursday.size.width / 2f,
                    first.positionInRoot.x + first.size.width / 2f,
                    absoluteTolerance = 2f,
                )
                shown("6 of 6 at night. The fridge knows you by name")
                shown("Sundays are busy")

                // Back in the current month it is today that is marked.
                turnOn()
                shown("November 2026")
                turnOn()
                shown("December 2026")
                shown("Mon 7 Dec: 0")
            }
        }

    @Test
    fun `AC-103 AC-104 today is the date on the phone and a later day without an entry can't be picked`() =
        // Still 2026 in UTC and already 2027 on the phone.
        runFlow(phone = "Europe/Berlin", now = Instant.parse("2026-12-31T23:30:00Z")) {
            launchApp { koin -> koin.add(entry(back = NOW - Instant.parse("2026-12-31T11:00:00Z")), BERLIN) }

            launchApp {
                openStats()
                shown("January 2027")
                shown("Fri 1 Jan: 0")
                shown("1 entry since 31 Dec 2026")
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_after)).assertIsNotEnabled()
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_before)).assertIsEnabled()
                tile("2 January: 0").assertIsNotEnabled().performScrollTo().performClick()
                waitForIdle()
                shown("Fri 1 Jan: 0")
            }
        }

    @Test
    fun `AC-104 a later day with an entry can be picked`() =
        runFlow {
            // 8 December where it was logged and still the 7th here.
            launchApp { koin -> koin.add(entry(back = 0.hours), TimeZoneContext.System.get("Pacific/Kiritimati")) }

            launchApp {
                openStats()
                shown("Mon 7 Dec: 0")
                tile("9 December: 0").assertIsNotEnabled()
                tile("8 December: 1").assertIsEnabled().performScrollTo().performClick()
                shown("Tue 8 Dec: 1")
            }
        }

    @Test
    fun `AC-103 a month after the current one can be turned to if it has an entry`() =
        runFlow(now = Instant.parse("2026-12-31T12:00:00Z")) {
            launchApp { koin ->
                koin.add(entry(back = NOW - Instant.parse("2026-12-30T12:00:00Z")))
                // Already 1 January where it was logged.
                koin.add(
                    entry(back = NOW - Instant.parse("2026-12-31T12:00:00Z")),
                    TimeZoneContext.System.get("Pacific/Kiritimati"),
                )
            }

            launchApp {
                openStats()
                shown("December 2026")
                turnOn()
                shown("January 2027")
                shown("1 on 1 day")
                shown("Fri 1 Jan: 1")
                onNodeWithContentDescription(getString(Res.string.bowel_calendar_after)).assertIsNotEnabled()
                turnBack()
                shown("December 2026")
                shown("Thu 31 Dec: 0")
            }
        }

    @Test
    fun `AC-105 every card and record says what it is about in the order of the spec`() =
        runFlow {
            launchApp { koin ->
                val place = koin.get<PlaceRepository>().add(placeName("Test gym"), BUILT_IN_NAMES)
                val gym = assertIs<Outcome.Success<Place.Own>>(place).value
                val pair = setOf(EntryKind.EASY, EntryKind.HARD)
                koin.add(
                    entry(back = 1.hours, halves = 2, minutes = 50, kinds = pair, type = StoolType.SOUP)
                        .copy(place = gym),
                )
                koin.add(
                    entry(
                        back = NOW - Instant.parse("2025-12-05T03:20:00Z"),
                        halves = 6,
                        minutes = 12,
                        kinds = pair,
                        type = StoolType.BAGUETTE,
                    ),
                )
            }

            launchApp {
                openStats()
                shown("2 entries since 5 Dec 2025")
                assertRow("On the toilet for", "1 h 02 min", "That is one film, minus the ending.")
                assertRow("1.2 rolls used up", "Next to each other: 0.1 m, or 2 ducks")
                assertRow("Morning", "1")
                assertRow("Noon", "0")
                assertRow("Night", "1")
                assertRow("No favourite day", "One roll for every visit")
                onNodeWithContentDescription("Mon 1, Tue 0, Wed 0, Thu 0, Fri 1, Sat 0, Sun 0").assertExists()
                assertRow("What kind", "Signature move: Easy and hard, 2 times")
                assertRow("Easy", "2")
                assertRow("Hard", "2")
                assertRow("Most ordered: baguette", "1 of 2 times you looked")
                onNodeWithContentDescription("Gravel 0").assertExists()
                onNodeWithContentDescription("Baguette 1").assertExists()
                onNodeWithContentDescription("Soup 1").assertExists()
                assertRow("Longest sit", "7 Dec, Test gym", "50 min")
                assertRow("Fastest", "5 Dec 2025. Barely a visit", "12 min")
                assertRow("Strangest hour", "5 Dec 2025", "03:20")
                assertRow("Average roll", "It happened, statistically", "2.0 of 5")

                val tops =
                    listOf(
                        getString(Res.string.bowel_stats_all),
                        "On the toilet for",
                        "1.2 rolls used up",
                        "When you go",
                        "No favourite day",
                        "What kind",
                        "Most ordered: baguette",
                        "Records",
                        getString(Res.string.bowel_not_medical_advice),
                    ).map { text -> onNode(hasText(text)).fetchSemanticsNode().positionInRoot.y }
                assertEquals(tops.sorted(), tops)
            }
        }

    @Test
    fun `AC-105 cards and rows with nothing to count are left out`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours, halves = 10)) }

            launchApp {
                openStats()
                shown("1 entry since 7 Dec")
                shown("1 on 1 day")
                shown(Res.string.bowel_calendar_1)
                assertRow("Average roll", "5.0 of 5")
                onNodeWithText("On the toilet for").assertDoesNotExist()
                onNodeWithText("rolls used up", substring = true).assertDoesNotExist()
                onNodeWithText("What kind").assertDoesNotExist()
                onNodeWithText("Most ordered", substring = true).assertDoesNotExist()
                onNodeWithText("Longest sit").assertDoesNotExist()
                onNodeWithText("Fastest").assertDoesNotExist()
                onNodeWithText("Strangest hour").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-105 nine visits on one day share the rolls of the stack`() =
        runFlow {
            launchApp { koin ->
                repeat(9) { koin.add(entry(back = (it + 1).minutes, minutes = if (it < 6) 10 else null)) }
            }

            launchApp {
                openStats()
                shown("9 on 1 day")
                shown(Res.string.bowel_calendar_many)
                assertRow("On the toilet for", "1 h 00 min")
                assertRow("Mondays are busy", "One roll for every 2 visits")
            }
        }

    @Test
    fun `AC-106 AC-109 the company time tab is a receipt with a row for each pay`() =
        runFlow {
            launchApp { koin ->
                koin.payPerHour("18")
                koin.add(entry(back = 2.hours, minutes = 10).copy(place = AT_WORK))
                koin.payPerHour("20")
                koin.add(entry(back = 1.hours, minutes = 30).copy(place = AT_WORK))
            }

            launchApp {
                openStats()
                onNode(tab(Res.string.bowel_stats_company)).performClick()
                shown(Res.string.bowel_company_paid)
                shown("Deductible? Don't ask me.")
                shown("to sit for 40 min")
                assertRow("Sittings", "2")
                assertRow("Average", "20 min, €6.50")
                assertRow("Best paid, 7 Dec", "30 min, €10.00")
                assertRow("Until 7 Dec", "€18.00 an hour")
                assertRow("Since 7 Dec", "€20.00 an hour")
                assertRow("Total", "€13.00")
                shown(Res.string.bowel_company_refund)
                assertRow(
                    getString(Res.string.bowel_company_keeps),
                    getString(Res.string.bowel_company_settings),
                )
                onNodeWithText(getString(Res.string.bowel_company_year)).assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_company_empty)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-106 AC-111 without a counted sitting the receipt says so and names what is left out`() =
        runFlow {
            // At Work without a pay.
            launchApp { koin -> koin.add(entry(back = 1.hours, minutes = 10).copy(place = AT_WORK)) }

            launchApp {
                openStats()
                onNode(tab(Res.string.bowel_stats_company)).performClick()
                shown(Res.string.bowel_company_empty)
                shown("Not counted: 1 entry without pay or minutes")
                assertRow(
                    getString(Res.string.bowel_company_keeps),
                    getString(Res.string.bowel_company_settings),
                )
                onNodeWithText(getString(Res.string.bowel_company_paid)).assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_company_total)).assertDoesNotExist()
            }
        }

    private fun runFlow(
        phone: String = "UTC",
        now: Instant = NOW,
        test: FlowTest.() -> Unit,
    ) = withPhoneIn(phone) { runAddonFlowTest(addon, FakeClock(now), test) }

    /** One thing on the screen that says all of [texts]. */
    private fun ComposeUiTest.assertRow(vararg texts: String) {
        val all = texts.map { hasText(it) }.reduce { left, right -> left and right }
        waitUntilExactlyOneExists(all, timeoutMillis = 5_000)
    }

    private fun ComposeUiTest.tile(description: String) = onNode(hasContentDescription(description))

    private suspend fun ComposeUiTest.turnBack() = turn(Res.string.bowel_calendar_before)

    private suspend fun ComposeUiTest.turnOn() = turn(Res.string.bowel_calendar_after)

    private suspend fun ComposeUiTest.turn(button: StringResource) {
        onNodeWithContentDescription(getString(button)).performScrollTo().performClick()
        waitForIdle()
    }

    private fun entry(
        back: kotlin.time.Duration,
        halves: Int = 8,
        minutes: Int? = null,
        kinds: Set<EntryKind> = emptySet(),
        type: StoolType? = null,
    ) = EntryDraft(
        occurredAt = NOW - back,
        rating = rating(halves),
        kinds = kinds,
        stoolType = type,
        minutes = minutes?.let { checkNotNull(Minutes.of(it)) },
    )

    private suspend fun Koin.add(
        draft: EntryDraft,
        zone: TimeZone = TimeZone.UTC,
    ) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, zone))
    }

    private suspend fun Koin.payPerHour(amount: String) {
        val pay = checkNotNull(PayAmount.of(amount))
        assertNull(get<BowelSettingsRepository>().change { it.copy(pay = it.pay.copy(amount = pay)) })
    }

    private suspend fun ComposeUiTest.openStats() {
        val mirror = hasText(getString(Res.string.bowel_stats)) and hasClickAction()
        waitUntilExactlyOneExists(mirror, timeoutMillis = 5_000)
        onNode(mirror).performClick()
        waitUntilExactlyOneExists(tab(Res.string.bowel_stats_calendar), timeoutMillis = 5_000)
    }

    private suspend fun tab(label: StringResource) = hasText(getString(label)) and isSelectable()

    private suspend fun ComposeUiTest.shown(text: StringResource) = shown(getString(text))

    private fun ComposeUiTest.shown(text: String) = waitUntilExactlyOneExists(hasText(text), timeoutMillis = 5_000)
}
