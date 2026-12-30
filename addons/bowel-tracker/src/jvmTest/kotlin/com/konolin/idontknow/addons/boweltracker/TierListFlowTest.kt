package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.konolin.idontknow.addons.boweltracker.data.AT_HOME
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.BUILT_IN_NAMES
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.placeName
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.stats.Tier
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_s
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_a
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_s
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_unranked
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

private const val EMPTY_TIER = "Nobody yet. There is still time."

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

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private fun ComposeUiTest.chip(
        name: String,
        average: String,
    ) = onNode(hasText(name) and hasText(average) and isSelectable())

    private suspend fun Koin.addPlace(name: String): Place.Own =
        assertIs<Outcome.Success<Place.Own>>(get<PlaceRepository>().add(placeName(name), BUILT_IN_NAMES)).value

    private suspend fun Koin.ownPlaces(): List<Place.Own> =
        assertIs<Outcome.Success<List<Place.Own>>>(get<PlaceRepository>().places.first()).value
}
