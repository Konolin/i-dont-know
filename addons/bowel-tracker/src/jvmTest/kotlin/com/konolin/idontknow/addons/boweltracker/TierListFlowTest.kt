package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpRect
import com.konolin.idontknow.addons.boweltracker.data.AT_HOME
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.BUILT_IN_NAMES
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.placeName
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.stats.Tier
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_a
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_s
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_work
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_a
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_f
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_s
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_unranked
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

private const val EMPTY_TIER = "Nobody yet. There is still time."
private val AT_FRIENDS = Place.BuiltIn(PlaceTag.FRIENDS_HOME)

/** The tier list of the stats, from the mirror in the room down to the database file. */
@OptIn(ExperimentalTestApi::class)
class TierListFlowTest {
    /** The stats work on the thread that asks, so that nothing is still running when a test ends. */
    private val addon = BowelTrackerAddon(worker = Dispatchers.Unconfined)

    @Test
    fun `AC-112 AC-113 the tier list ranks the places and a tap shows one in the card`() =
        runFlow {
            launchApp { koin ->
                val gym = koin.addPlace("Gym")
                repeat(3) {
                    val easy = setOf(EntryKind.EASY)
                    koin.add(entry(back = (it + 1).hours, halves = 10, minutes = 12, kinds = easy).copy(place = gym))
                    koin.add(entry(back = (it + 1).days, halves = 8).copy(place = AT_HOME))
                }
                koin.add(entry(back = 7.hours, halves = 1, minutes = 2).copy(place = AT_WORK))
            }

            launchApp {
                openStats()
                onNode(statsTab(Res.string.bowel_stats_tiers)).performClick()
                // The first of the list at the start.
                shown(Res.string.bowel_judge_s)
                shown(Res.string.bowel_tier_s)
                shown("Average roll 5.0 of 5")
                shown("3 visits, about 12 min each")
                shown("Mostly easy, in the morning")
                chip("Gym", "5.0 of 5").assertIsSelected()
                shown(Res.string.bowel_tier_unranked)

                chip("Home", "4.0 of 5").performScrollTo().performClick()
                shown(Res.string.bowel_judge_home)
                shown(Res.string.bowel_tier_a)
                shown("Average roll 4.0 of 5")
                shown("3 visits")
                shown("Mostly in the morning")
                chip("Home", "4.0 of 5").assertIsSelected()
                chip("Gym", "5.0 of 5").assertIsNotSelected()

                chip("Work", "0.5 of 5").performScrollTo().performClick()
                shown(Res.string.bowel_judge_none)
                shown(Res.string.bowel_tier_none)
                shown("1 visit, 2 min")
                shown("Mostly at night")
            }
        }

    @Test
    fun `AC-108 AC-112 AC-113 without a place every tier is empty and a deleted place leaves the list`() =
        runFlow {
            launchApp { koin ->
                val gym = koin.addPlace("Gym")
                koin.add(entry(back = 1.hours).copy(place = gym))
            }
            launchApp { koin -> assertNull(koin.get<PlaceRepository>().delete(koin.ownPlaces().single().id)) }

            launchApp {
                openStats()
                onNode(statsTab(Res.string.bowel_stats_tiers)).performClick()
                shown(Res.string.bowel_judge_none)
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithText(EMPTY_TIER).fetchSemanticsNodes().size == Tier.entries.size
                }
                onNodeWithText("Gym").assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_tier_none)).assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_tier_unranked)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-112 AC-113 each place stands in the row of its tier and the card stays below the list`() =
        runFlow {
            launchApp { koin ->
                val gym = koin.addPlace("Gym")
                // Added after the gym, and listed before Home in their row for its higher average.
                val zoo = koin.addPlace("Zoo")
                val attic = koin.addPlace("Attic")
                koin.addPlace("Shed")
                repeat(3) { day ->
                    koin.add(entry(back = (day + 1).hours, halves = 10).copy(place = gym))
                    koin.add(entry(back = (day + 1).days, halves = 8).copy(place = AT_HOME))
                    koin.add(entry(back = (day + 4).days, halves = if (day == 0) 9 else 8).copy(place = zoo))
                    koin.add(entry(back = (day + 7).days, halves = 1).copy(place = AT_WORK))
                }
                koin.add(entry(back = 11.days, halves = 6).copy(place = AT_FRIENDS))
                repeat(2) { day -> koin.add(entry(back = (day + 12).days, halves = 6).copy(place = attic)) }
            }

            launchApp {
                openStats()
                onNode(statsTab(Res.string.bowel_stats_tiers)).performClick()
                shown(Res.string.bowel_judge_s)

                val letters = Tier.entries.map { tier -> letter(tier.name) }
                letters.zipWithNext().forEach { (upper, lower) -> assertTrue(upper.bottom <= lower.top) }
                assertTrue(bounds(hasText(getString(Res.string.bowel_judge_s))).bottom <= letters.first().top)

                val gym = chipBounds("Gym", "5.0 of 5")
                val zoo = chipBounds("Zoo", "4.2 of 5")
                val home = chipBounds("Home", "4.0 of 5")
                val work = chipBounds("Work", "0.5 of 5")
                assertInRow(letters[Tier.S.ordinal], gym)
                assertInRow(letters[Tier.A.ordinal], zoo)
                assertInRow(letters[Tier.A.ordinal], home)
                assertInRow(letters[Tier.F.ordinal], work)
                assertTrue(zoo.right <= home.left)
                // B, C and D have nobody.
                onAllNodesWithText(EMPTY_TIER).assertCountEquals(3)

                val attic = chipBounds("Attic", "3.0 of 5")
                val friends = chipBounds("Friend's home", "3.0 of 5")
                val note = bounds(hasText(getString(Res.string.bowel_tier_unranked)))
                assertTrue(attic.top >= letters.last().bottom)
                assertTrue(friends.top >= letters.last().bottom)
                assertTrue(note.top >= letters.last().bottom)
                // Two visits before one, although Friend's home is a built-in place.
                // Before it in reading order: higher up, or further left on the same line.
                assertTrue(attic.bottom <= friends.top || (attic.top == friends.top && attic.right <= friends.left))
                onNodeWithText("Shed").assertDoesNotExist()

                // The letter in the row and the one in the card.
                onAllNodesWithText("S").assertCountEquals(2)
                onAllNodesWithText("A").assertCountEquals(1)
                onNode(hasText("Gym") and !isSelectable()).assertIsDisplayed()

                chip("Attic", "3.0 of 5").performScrollTo().performClick()
                shown("?")
                shown(Res.string.bowel_tier_none)
                shown(Res.string.bowel_judge_none)
                onAllNodesWithText("S").assertCountEquals(1)
                // The list is at its end now and the card is still there.
                onNode(hasText("Attic") and !isSelectable()).assertIsDisplayed()
                onNodeWithText("Average roll 3.0 of 5").assertIsDisplayed()

                chip("Work", "0.5 of 5").performScrollTo().performClick()
                shown(Res.string.bowel_judge_work)
                shown(Res.string.bowel_tier_f)
                onAllNodesWithText("F").assertCountEquals(2)
                onNodeWithText("?").assertDoesNotExist()
            }
        }

    @Test
    fun `AC-50 entries places or settings that can't be read show no tier list and no card`() =
        runFlow {
            launchApp { koin ->
                val gym = koin.addPlace("Gym")
                repeat(3) { koin.add(entry(back = (it + 1).hours).copy(place = gym)) }
                assertNull(koin.get<BowelSettingsRepository>().change { it.copy(guessMinutes = false) })
            }
            val damages =
                listOf(
                    "UPDATE bowel_entry SET ratingHalfPoints = 99" to "UPDATE bowel_entry SET ratingHalfPoints = 8",
                    "UPDATE bowel_place SET name = ''" to "UPDATE bowel_place SET name = 'Gym'",
                    "UPDATE bowel_settings SET payCurrency = 'XXX'" to
                        "UPDATE bowel_settings SET payCurrency = 'EUR'",
                )

            damages.forEach { (damage, repair) ->
                changeDatabase(addon.id, damage)
                launchApp {
                    openStats()
                    onNode(statsTab(Res.string.bowel_stats_tiers)).performClick()
                    shown(Res.string.bowel_load_failed)
                    Tier.entries.forEach { tier -> onNodeWithText(tier.name).assertDoesNotExist() }
                    onNodeWithText(EMPTY_TIER).assertDoesNotExist()
                    onNodeWithText("Gym").assertDoesNotExist()
                    onNodeWithText("5 of 5", substring = true).assertDoesNotExist()
                    onNodeWithText("4.0 of 5", substring = true).assertDoesNotExist()
                    onNodeWithText(getString(Res.string.bowel_judge_none)).assertDoesNotExist()
                    onNodeWithText(getString(Res.string.bowel_judge_a)).assertDoesNotExist()
                    onNodeWithText(getString(Res.string.bowel_tier_a)).assertDoesNotExist()
                }
                changeDatabase(addon.id, repair)
            }

            // What was hidden is all still there.
            launchApp {
                openStats()
                onNode(statsTab(Res.string.bowel_stats_tiers)).performClick()
                shown(Res.string.bowel_judge_a)
                chip("Gym", "4.0 of 5").assertIsSelected()
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private fun ComposeUiTest.chip(
        name: String,
        average: String,
    ) = onNode(hasText(name) and hasText(average) and isSelectable())

    /** The letter of a row. The list stands before the card, which shows one of the letters again. */
    private fun ComposeUiTest.letter(letter: String) = onAllNodesWithText(letter)[0].getUnclippedBoundsInRoot()

    private fun ComposeUiTest.bounds(matcher: SemanticsMatcher) = onNode(matcher).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.chipBounds(
        name: String,
        average: String,
    ) = chip(name, average).getUnclippedBoundsInRoot()

    private fun assertInRow(
        letter: DpRect,
        chip: DpRect,
    ) {
        val middle = (letter.top + letter.bottom) / 2
        assertTrue(middle > chip.top && middle < chip.bottom, "$chip isn't in the row of $letter")
    }

    private suspend fun Koin.addPlace(name: String): Place.Own =
        assertIs<Outcome.Success<Place.Own>>(get<PlaceRepository>().add(placeName(name), BUILT_IN_NAMES)).value

    private suspend fun Koin.ownPlaces(): List<Place.Own> =
        assertIs<Outcome.Success<List<Place.Own>>>(get<PlaceRepository>().places.first()).value
}
