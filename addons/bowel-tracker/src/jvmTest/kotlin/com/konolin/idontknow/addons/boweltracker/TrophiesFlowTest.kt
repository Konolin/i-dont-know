package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_today
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_12
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_common
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_epic
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_count
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_hidden
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.holdDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import com.konolin.idontknow.core.ui.resources.nav_back
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** The cabinet, the shelf and what a new entry brings, on entries that are really stored. It is 7 Dec 2026, 10:00. */
@OptIn(ExperimentalTestApi::class)
class TrophiesFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-64 AC-66 and AC-67 with nothing found the cabinet shows outlines and hints`() =
        runFlow {
            launchApp {
                openTrophies()
                shown("0 of 18 found")
                shown("How it went")
                shown("What kind")
                shown("Where and when")
                onAllNodesWithContentDescription(getString(Res.string.bowel_trophy_hidden)).assertCountEquals(18)
                shown(getString(Res.string.bowel_trophies_hint))
                onNodeWithText("Ghost wipe").assertDoesNotExist()
                assertTapTargetsAreAccessible()

                // The sixth is the one that counts ratings.
                onAllNodesWithContentDescription(getString(Res.string.bowel_trophy_hidden))[5]
                    .performScrollTo()
                    .performClick()
                shown("Legendary, not found yet")
                shown("Eleven ratings exist.")
                shown("0 of 11")
            }
        }

    @Test
    fun `AC-64 and AC-67 found trophies have their names and the card tells when`() =
        runFlow {
            launchApp { koin ->
                // Rated 2.5 last year, and a false alarm today.
                koin.add(entry(back = 400.days, halves = 5))
                koin.add(entry(back = 1.hours, kinds = setOf(EntryKind.FALSE_ALARM)))
            }

            launchApp {
                openTrophies()
                shown("2 of 18 found")
                onAllNodesWithText("1 of 6").assertCountEquals(2)
                // The first found one in the order of the cabinet, completed in another year.
                shown("Common, found 2 Nov 2025")
                shown("2.5 out of 5. A ribbon for taking part.")

                onNodeWithContentDescription("Nothing burger").performScrollTo().performClick()
                shown("Common, found 7 Dec")
                shown("A false alarm. Zero calories.")
                onNodeWithText("2.5 out of 5. A ribbon for taking part.").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-73 the shelf has the four found last with the latest on the right`() =
        runFlow {
            launchApp { koin ->
                koin.add(entry(back = 5.days, halves = 5))
                koin.add(entry(back = 4.days, halves = 0))
                koin.add(entry(back = 3.days, halves = 6, kinds = setOf(EntryKind.LONG)))
                koin.add(entry(back = 2.days, halves = 6, kinds = setOf(EntryKind.ROUND_TWO)))
                koin.add(entry(back = 1.days, halves = 6, kinds = setOf(EntryKind.FALSE_ALARM)))
            }

            launchApp {
                val shelf = listOf("Rock bottom", "Side quest", "The sequel", "Nothing burger")
                waitUntilExactlyOneExists(hasContentDescription(shelf.last()), timeoutMillis = 5_000)
                val places = shelf.map { name -> onNodeWithContentDescription(name).getUnclippedBoundsInRoot().left }
                assertEquals(places.sorted(), places)
                onNodeWithContentDescription("Perfectly mid").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-74 a new entry that brings trophies shows the rarest and returns to the room`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 6)) }

            launchApp {
                saveFromRoom()
                // The first change of the rating picks 5.
                shown("Trophy 1 of 18")
                shown("Epic")
                shown("Ghost wipe")
                shown("Nothing on the paper. You checked twice anyway.")
                onNodeWithText("Also found:", substring = true).assertDoesNotExist()
                assertTapTargetsAreAccessible()
                button(Res.string.bowel_found_done).performClick()

                shown("Last seen today, 10:00")
                waitUntilExactlyOneExists(hasContentDescription("Ghost wipe"), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-74 of two the rarest is shown, the other is named and back returns`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 2)) }

            // After an entry rated 1 a full roll brings two: the epic one is shown and the rare one is named.
            launchApp {
                saveFromRoom()
                shown("Also found: Comeback")
                onNodeWithText("Trophy 2 of 18").assertExists()
                onNodeWithText("Ghost wipe").assertExists()
                pressBack()
                shown("Last seen today, 10:00")
            }
        }

    @Test
    fun `AC-74 an entry that brings nothing closes the form at once`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }

            launchApp {
                saveFromRoom()
                shown("Last seen today, 10:00")
                onNodeWithText("Trophy", substring = true).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-74 system back leaves what was found for the screen the form was opened from`() =
        runFlow {
            launchApp {
                saveFromRoom()
                shown("Ghost wipe")
                pressBack()

                shown("Last seen today, 10:00")
                assertFalse(hasLeftApp)
            }
        }

    @Test
    fun `AC-50 entries that can't be read show no cabinet and no number`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }
            changeDatabase(addon.id, "UPDATE bowel_entry SET tag = 'MOON'")

            launchApp {
                openTrophies()
                shown(getString(Res.string.bowel_load_failed))
                onNodeWithText("found", substring = true).assertDoesNotExist()
                onNodeWithText("How it went").assertDoesNotExist()
                onNodeWithContentDescription("Ghost wipe").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-50 nothing is celebrated while the entries can't be read after saving`() =
        runFlow {
            // So that the database is there.
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 6)) }
            // The entry is stored and can't be read back.
            changeDatabase(
                addon.id,
                "CREATE TRIGGER break_reading AFTER INSERT ON bowel_entry " +
                    "BEGIN UPDATE bowel_entry SET tag = 'MOON'; END",
            )

            launchApp {
                saveFromRoom()
                shown(getString(Res.string.bowel_load_failed))
                onNodeWithText("Trophy", substring = true).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-67 until the first tap the card shows the first found in the order of the cabinet`() =
        runFlow {
            launchApp { koin ->
                // The one that stands later in the cabinet is completed first.
                koin.add(entry(back = 2.days, halves = 6, kinds = setOf(EntryKind.FALSE_ALARM)))
                koin.add(entry(back = 1.days, halves = 5))
            }

            launchApp {
                openTrophies()
                shown(getString(Res.string.bowel_trophy_perfectly_mid_text))
                onNodeWithText(getString(Res.string.bowel_trophy_nothing_burger_text)).assertDoesNotExist()

                // AC-64: and back leads to the room.
                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                shown(getString(Res.string.bowel_pull))
            }
        }

    @Test
    fun `AC-67 the date is that of where the entry was logged, with the year unless it is this one`() {
        // In Bucharest it is half past midnight on 1 January 2027. In UTC it is still 2026.
        val clock = FakeClock(Instant.parse("2026-12-31T22:30:00Z"))
        withPhoneIn("Europe/Bucharest") {
            runAddonFlowTest(addon, clock) {
                launchApp { koin ->
                    val lastYear = entry(back = 0.hours, kinds = setOf(EntryKind.ROUND_TWO))
                    koin.add(lastYear.copy(occurredAt = Instant.parse("2026-12-31T10:00:00Z")))
                    val newYear = entry(back = 0.hours)
                    koin.add(
                        newYear.copy(occurredAt = Instant.parse("2026-12-31T22:10:00Z")),
                        TimeZone.of("Europe/Bucharest"),
                    )
                }

                launchApp {
                    openTrophies()
                    val december = "31 ${getString(Res.string.bowel_month_short_12)} 2026"
                    val january = "1 ${getString(Res.string.bowel_month_short_1)}"

                    onNodeWithContentDescription(getString(Res.string.bowel_trophy_sequel))
                        .performScrollTo()
                        .performClick()
                    val common = getString(Res.string.bowel_rarity_common)
                    shown(getString(Res.string.bowel_trophy_found, common, december))

                    onNodeWithContentDescription(getString(Res.string.bowel_trophy_same_me))
                        .performScrollTo()
                        .performClick()
                    val epic = getString(Res.string.bowel_rarity_epic)
                    shown(getString(Res.string.bowel_trophy_found, epic, january))
                    onNodeWithText(getString(Res.string.bowel_trophy_found, common, december)).assertDoesNotExist()
                }
            }
        }
    }

    @Test
    fun `AC-68 an edit finds a trophy without celebrating it, and deleting the entry takes it away`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.hours, halves = 9)) }

            launchApp {
                val card = hasContentDescription(getString(Res.string.bowel_rating_value, "4.5")) and hasClickAction()
                waitUntilExactlyOneExists(card, timeoutMillis = 5_000)
                onNode(card).performClick()
                val row = hasText(getString(Res.string.bowel_date_today)) and hasClickAction()
                waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
                onNode(row).performClick()
                val edit = hasText(getString(Res.string.bowel_edit)) and hasClickAction()
                waitUntilExactlyOneExists(edit, timeoutMillis = 5_000)
                onNode(edit).performClick()
                waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performClick()
                waitForIdle()
                button(Res.string.bowel_save).performClick()

                // AC-25: the detail screen at once, with no screen of what was found before it.
                shown(getString(Res.string.bowel_rating_value, "5"))
                onNodeWithText(getString(Res.string.bowel_found_done)).assertDoesNotExist()
            }

            launchApp { koin ->
                val ghostWipe = getString(Res.string.bowel_trophy_ghost_wipe)
                waitUntilExactlyOneExists(hasContentDescription(ghostWipe), timeoutMillis = 5_000)
                openTrophies()
                shown(getString(Res.string.bowel_trophies_count, 1))

                val repository = koin.get<BowelEntryRepository>()
                val entry = assertIs<Outcome.Success<List<BowelEntry>>>(repository.entries.first()).value.single()
                assertNull(repository.delete(entry.id))
                shown(getString(Res.string.bowel_trophies_count, 0))
                onNodeWithContentDescription(ghostWipe).assertDoesNotExist()
            }

            launchApp {
                waitUntilExactlyOneExists(hasText(getString(Res.string.bowel_list_empty)), timeoutMillis = 5_000)
                val ghostWipe = getString(Res.string.bowel_trophy_ghost_wipe)
                onNodeWithContentDescription(ghostWipe).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-73 and AC-50 the shelf stays empty while the entries can't be read`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }
            changeDatabase(addon.id, "UPDATE bowel_entry SET tag = 'MOON'")

            launchApp {
                shown(getString(Res.string.bowel_load_failed))
                onNodeWithContentDescription(getString(Res.string.bowel_trophy_ghost_wipe)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-74 and AC-23 an entry that is not stored is not celebrated and finds nothing`() =
        runFlow {
            // So that the database is there.
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 6)) }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_entry BEGIN SELECT RAISE(ABORT, 'full'); END",
            )

            // Rated 5, it would bring a trophy.
            launchApp {
                saveFromRoom()
                shown(getString(Res.string.bowel_save_failed))
                onNodeWithText(getString(Res.string.bowel_found_done)).assertDoesNotExist()
            }

            launchApp {
                openTrophies()
                shown(getString(Res.string.bowel_trophies_count, 0))
            }
        }

    @Test
    fun `AC-65 and AC-68 a trophy goes with the edit that no longer meets its condition`() =
        runFlow {
            launchApp {
                pullPaper()
                val less = hasContentDescription(getString(Res.string.bowel_rating_less))
                waitUntilExactlyOneExists(less, timeoutMillis = 5_000)
                // The first step down starts from a full roll, so ten of them reach 0.
                repeat(10) { onNode(less).performClick() }
                waitForIdle()
                button(Res.string.bowel_save).performClick()
                shown("Rock bottom")
            }

            launchApp {
                openTrophies()
                shown("1 of 18 found")
                onNodeWithContentDescription("Rock bottom").assertExists()
            }

            launchApp {
                openList()
                val row = hasText("Today") and hasClickAction()
                waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
                onNode(row).performClick()
                val edit = hasText(getString(Res.string.bowel_edit)) and hasClickAction()
                waitUntilExactlyOneExists(edit, timeoutMillis = 5_000)
                onNode(edit).performClick()
                val more = hasContentDescription(getString(Res.string.bowel_rating_more))
                waitUntilExactlyOneExists(more, timeoutMillis = 5_000)
                // From 0 to 3 out of 5.
                repeat(6) { onNode(more).performClick() }
                waitForIdle()
                button(Res.string.bowel_save).performClick()
                waitUntilExactlyOneExists(edit, timeoutMillis = 5_000)
            }

            launchApp {
                openTrophies()
                shown("0 of 18 found")
                onNodeWithContentDescription("Rock bottom").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-26 and AC-74 back while the entry is being stored asks nothing and loses nothing`() =
        runFlow {
            // So that the database is there.
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 6)) }

            launchApp {
                pullPaper()
                val more = hasContentDescription(getString(Res.string.bowel_rating_more))
                waitUntilExactlyOneExists(more, timeoutMillis = 5_000)
                onNode(more).performClick()
                waitForIdle()
                // Another writer holds the database, so the entry isn't stored until it lets go.
                holdDatabase(addon.id).use {
                    button(Res.string.bowel_save).performClick()
                    waitForIdle()
                    pressBack()
                    waitForIdle()
                    onNodeWithText(getString(Res.string.bowel_discard_title)).assertDoesNotExist()
                }

                shown("Ghost wipe")
                onNodeWithText(getString(Res.string.bowel_discard_title)).assertDoesNotExist()
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private suspend fun ComposeUiTest.openTrophies() {
        val way = hasText(getString(Res.string.bowel_trophies)) and hasClickAction()
        waitUntilExactlyOneExists(way, timeoutMillis = 5_000)
        onNode(way).performClick()
        waitForIdle()
    }

    private suspend fun ComposeUiTest.button(label: org.jetbrains.compose.resources.StringResource) =
        onNode(hasText(getString(label)) and hasClickAction())

    private suspend fun ComposeUiTest.pullPaper() {
        val pull = getString(Res.string.bowel_pull)
        waitUntilExactlyOneExists(hasText(pull), timeoutMillis = 5_000)
        onNodeWithText(pull).performClick()
    }

    /** An entry rated 5, saved with the form as it opens otherwise. */
    private suspend fun ComposeUiTest.saveFromRoom() {
        pullPaper()
        val more = hasContentDescription(getString(Res.string.bowel_rating_more))
        waitUntilExactlyOneExists(more, timeoutMillis = 5_000)
        onNode(more).performClick()
        waitForIdle()
        button(Res.string.bowel_save).performClick()
    }
}
