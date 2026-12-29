package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_0
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_after
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_before
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_records
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_all
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_calendar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_empty
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

/** The stats, from the mirror in the room down to the database file. NOW is Monday 7 December 2026, 10:00. */
@OptIn(ExperimentalTestApi::class)
class StatsFlowTest {
    private val addon = BowelTrackerAddon()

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

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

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
