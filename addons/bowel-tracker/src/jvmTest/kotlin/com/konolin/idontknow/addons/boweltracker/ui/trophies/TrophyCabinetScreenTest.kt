package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.Cabinet
import com.konolin.idontknow.addons.boweltracker.domain.Completion
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Progress
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_part_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_progress
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_common
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_cursed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_epic
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_legendary
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_rare
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_kind
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_place
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_hidden
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_not_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_unknown
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

/** What the cabinet and its card show for each of the eighteen trophies (AC-64 to AC-67). */
@OptIn(ExperimentalTestApi::class)
class TrophyCabinetScreenTest {
    private class Row(
        val trophy: Trophy,
        val rarity: StringResource,
        val name: StringResource,
        val text: StringResource,
        val hint: StringResource,
    )

    /** The table of AC-65 with the text of the trophies, in the order of the cabinet. */
    private val table =
        listOf(
            Row(
                Trophy.GHOST_WIPE,
                Res.string.bowel_rarity_epic,
                Res.string.bowel_trophy_ghost_wipe,
                Res.string.bowel_trophy_ghost_wipe_text,
                Res.string.bowel_trophy_ghost_wipe_hint,
            ),
            Row(
                Trophy.PERFECTLY_MID,
                Res.string.bowel_rarity_common,
                Res.string.bowel_trophy_perfectly_mid,
                Res.string.bowel_trophy_perfectly_mid_text,
                Res.string.bowel_trophy_perfectly_mid_hint,
            ),
            Row(
                Trophy.COMEBACK,
                Res.string.bowel_rarity_rare,
                Res.string.bowel_trophy_comeback,
                Res.string.bowel_trophy_comeback_text,
                Res.string.bowel_trophy_comeback_hint,
            ),
            Row(
                Trophy.PLOT_TWIST,
                Res.string.bowel_rarity_rare,
                Res.string.bowel_trophy_plot_twist,
                Res.string.bowel_trophy_plot_twist_text,
                Res.string.bowel_trophy_plot_twist_hint,
            ),
            Row(
                Trophy.ROCK_BOTTOM,
                Res.string.bowel_rarity_cursed,
                Res.string.bowel_trophy_rock_bottom,
                Res.string.bowel_trophy_rock_bottom_text,
                Res.string.bowel_trophy_rock_bottom_hint,
            ),
            Row(
                Trophy.COMPLETIONIST,
                Res.string.bowel_rarity_legendary,
                Res.string.bowel_trophy_completionist,
                Res.string.bowel_trophy_completionist_text,
                Res.string.bowel_trophy_completionist_hint,
            ),
            Row(
                Trophy.SPEEDRUN,
                Res.string.bowel_rarity_rare,
                Res.string.bowel_trophy_speedrun,
                Res.string.bowel_trophy_speedrun_text,
                Res.string.bowel_trophy_speedrun_hint,
            ),
            Row(
                Trophy.SIDE_QUEST,
                Res.string.bowel_rarity_common,
                Res.string.bowel_trophy_side_quest,
                Res.string.bowel_trophy_side_quest_text,
                Res.string.bowel_trophy_side_quest_hint,
            ),
            Row(
                Trophy.SEQUEL,
                Res.string.bowel_rarity_common,
                Res.string.bowel_trophy_sequel,
                Res.string.bowel_trophy_sequel_text,
                Res.string.bowel_trophy_sequel_hint,
            ),
            Row(
                Trophy.NOTHING_BURGER,
                Res.string.bowel_rarity_common,
                Res.string.bowel_trophy_nothing_burger,
                Res.string.bowel_trophy_nothing_burger_text,
                Res.string.bowel_trophy_nothing_burger_hint,
            ),
            Row(
                Trophy.SLOW_LEARNER,
                Res.string.bowel_rarity_epic,
                Res.string.bowel_trophy_slow_learner,
                Res.string.bowel_trophy_slow_learner_text,
                Res.string.bowel_trophy_slow_learner_hint,
            ),
            Row(
                Trophy.CLUTCH,
                Res.string.bowel_rarity_epic,
                Res.string.bowel_trophy_clutch,
                Res.string.bowel_trophy_clutch_text,
                Res.string.bowel_trophy_clutch_hint,
            ),
            Row(
                Trophy.AWAY_GAME,
                Res.string.bowel_rarity_common,
                Res.string.bowel_trophy_away_game,
                Res.string.bowel_trophy_away_game_text,
                Res.string.bowel_trophy_away_game_hint,
            ),
            Row(
                Trophy.ON_THE_CLOCK,
                Res.string.bowel_rarity_epic,
                Res.string.bowel_trophy_on_the_clock,
                Res.string.bowel_trophy_on_the_clock_text,
                Res.string.bowel_trophy_on_the_clock_hint,
            ),
            Row(
                Trophy.QUICK_SYNC,
                Res.string.bowel_rarity_rare,
                Res.string.bowel_trophy_quick_sync,
                Res.string.bowel_trophy_quick_sync_text,
                Res.string.bowel_trophy_quick_sync_hint,
            ),
            Row(
                Trophy.THREE_AM,
                Res.string.bowel_rarity_rare,
                Res.string.bowel_trophy_three_am,
                Res.string.bowel_trophy_three_am_text,
                Res.string.bowel_trophy_three_am_hint,
            ),
            Row(
                Trophy.FREQUENT_FLYER,
                Res.string.bowel_rarity_legendary,
                Res.string.bowel_trophy_frequent_flyer,
                Res.string.bowel_trophy_frequent_flyer_text,
                Res.string.bowel_trophy_frequent_flyer_hint,
            ),
            Row(
                Trophy.SAME_ME,
                Res.string.bowel_rarity_epic,
                Res.string.bowel_trophy_same_me,
                Res.string.bowel_trophy_same_me_text,
                Res.string.bowel_trophy_same_me_hint,
            ),
        )

    /** The conditions of AC-65 that count, with what they need. */
    private val counting =
        mapOf(
            Trophy.COMPLETIONIST to 11,
            Trophy.SPEEDRUN to 5,
            Trophy.SLOW_LEARNER to 5,
            Trophy.ON_THE_CLOCK to 10,
            Trophy.FREQUENT_FLYER to 2,
        )

    @Test
    fun `AC-65 and AC-67 each place not found tells its rarity and hint, and how far only if it counts`() =
        runComposeUiTest {
            showCabinet(Cabinet.of(emptyList(), TimeZone.UTC))

            table.forEachIndexed { place, row ->
                tapHidden(place)

                waitUntilExactlyOneExists(hasText(getString(row.hint)), timeoutMillis = 5_000)
                val rarity = getString(row.rarity)
                onNodeWithText(getString(Res.string.bowel_trophy_not_found, rarity)).assertExists()
                // AC-67: the card keeps the name to itself.
                onNodeWithText(getString(Res.string.bowel_unknown)).assertExists()
                onNodeWithText(getString(row.name)).assertDoesNotExist()
                onNodeWithText(getString(row.text)).assertDoesNotExist()
                val needed = counting[row.trophy]
                if (needed != null) {
                    onNodeWithText(getString(Res.string.bowel_progress, 0, needed)).assertExists()
                } else {
                    (counting.values + 1).forEach {
                        onNodeWithText(getString(Res.string.bowel_progress, 0, it)).assertDoesNotExist()
                    }
                }
            }
        }

    @Test
    fun `AC-67 each found trophy shows its name, its text, its rarity and no count`() =
        runComposeUiTest {
            showCabinet(everything())

            table.forEach { row ->
                val name = getString(row.name)
                onNodeWithContentDescription(name).performScrollTo().performClick()

                waitUntilExactlyOneExists(hasText(getString(row.text)), timeoutMillis = 5_000)
                val told = getString(Res.string.bowel_trophy_found, getString(row.rarity), "7 Dec")
                onNodeWithText(told).assertExists()
                onNodeWithText(name).assertExists()
                onNodeWithText(getString(Res.string.bowel_unknown)).assertDoesNotExist()
                counting.values.forEach {
                    onNodeWithText(getString(Res.string.bowel_progress, it, it)).assertDoesNotExist()
                }
            }
        }

    @Test
    fun `AC-67 the trophies that count say how far they are`() =
        runComposeUiTest {
            val work = Place.BuiltIn(PlaceTag.WORK)
            val entries =
                List(3) { entry(halves = 6, kinds = setOf(EntryKind.QUICK)) } +
                    List(2) { entry(halves = 7, kinds = setOf(EntryKind.SPICY)) } +
                    List(9) { entry(halves = 8, place = work) } +
                    entry(halves = 3)
            showCabinet(Cabinet.of(entries, TimeZone.UTC))

            listOf(
                Triple(Trophy.COMPLETIONIST, 4, 11),
                Triple(Trophy.SPEEDRUN, 3, 5),
                Triple(Trophy.SLOW_LEARNER, 2, 5),
                Triple(Trophy.ON_THE_CLOCK, 9, 10),
                Triple(Trophy.FREQUENT_FLYER, 1, 2),
            ).forEach { (trophy, have, needed) ->
                tapHidden(trophy.ordinal)

                val howFar = getString(Res.string.bowel_progress, have, needed)
                waitUntilExactlyOneExists(hasText(howFar), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-64 each of the three sections says how many of its own six are found`() =
        runComposeUiTest {
            val found =
                listOf(
                    Trophy.PERFECTLY_MID,
                    Trophy.SEQUEL,
                    Trophy.CLUTCH,
                    Trophy.AWAY_GAME,
                    Trophy.THREE_AM,
                    Trophy.SAME_ME,
                )
            showCabinet(cabinet(found))

            val sections =
                listOf(
                    Res.string.bowel_trophies_rating to 1,
                    Res.string.bowel_trophies_kind to 2,
                    Res.string.bowel_trophies_place to 3,
                )
            val tops =
                sections.map { (title, number) ->
                    val count = getString(Res.string.bowel_part_found, number, 6)
                    waitUntilExactlyOneExists(hasText(count), timeoutMillis = 5_000)
                    val top = onNodeWithText(getString(title)).getUnclippedBoundsInRoot().top
                    // In the same line as the name of its section.
                    assertEquals(top, onNodeWithText(count).getUnclippedBoundsInRoot().top)
                    top
                }
            assertEquals(tops.sorted(), tops)
        }

    @Test
    fun `AC-66 the cabinet shows only the outline of a trophy that is not found`() =
        runComposeUiTest {
            val hidden = getString(Res.string.bowel_trophy_hidden)
            var found by mutableStateOf(false)
            showSmall {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CabinetShelves(if (found) everything() else Cabinet.of(emptyList(), TimeZone.UTC), null) {}
                }
            }

            onAllNodesWithContentDescription(hidden).assertCountEquals(Trophy.entries.size)
            table.indices.forEach { place ->
                val node = onAllNodesWithContentDescription(hidden)[place].performScrollTo()
                // The drawing is read a moment after the place is there.
                waitUntil(timeoutMillis = 5_000) { node.captureToImage().toPixelMap().isDrawnOn() }
                assertTrue(node.captureToImage().toPixelMap().isOnlyShaded(), "${table[place].trophy}")
            }

            // Once found, the same places are in the colours of their drawings.
            found = true
            table.forEach { row ->
                val node = onNodeWithContentDescription(getString(row.name)).performScrollTo()
                waitUntil(timeoutMillis = 5_000) { node.captureToImage().toPixelMap().isDrawnOn() }
                assertFalse(node.captureToImage().toPixelMap().isOnlyShaded(), "${row.trophy}")
            }
        }

    /**
     * The upper half of a place, where the drawing stands against the back wall of the cabinet, has no colour but
     * that wall's, darker: what an outline in see-through black gives.
     */
    private fun PixelMap.isOnlyShaded(): Boolean =
        upperHalf().all { (x, y) ->
            val wall = this[0, 0]
            val pixel = this[x, y]
            val light = pixel.red / wall.red
            light in 0.75f..1.01f &&
                abs(pixel.green - wall.green * light) < SAME &&
                abs(pixel.blue - wall.blue * light) < SAME
        }

    private fun PixelMap.isDrawnOn(): Boolean = upperHalf().any { (x, y) -> this[x, y] != this[0, 0] }

    private fun PixelMap.upperHalf(): Sequence<Pair<Int, Int>> =
        (0 until height / 2).asSequence().flatMap { y -> (0 until width).asSequence().map { it to y } }

    /** The screen on a small phone, where a tap picks as in the app. */
    private fun ComposeUiTest.showCabinet(cabinet: Cabinet) =
        showSmall {
            var shown by remember { mutableStateOf<Trophy?>(null) }
            TrophiesContent(TrophiesUiState.Loaded(cabinet, shown, 2026), onBack = {}, onShow = { shown = it })
        }

    private fun ComposeUiTest.showSmall(content: @Composable () -> Unit) =
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(Modifier.size(width = 360.dp, height = 640.dp)) { content() }
            }
        }

    /** Taps the place that stands [place]th, while nothing is found. */
    private suspend fun ComposeUiTest.tapHidden(place: Int) {
        val hidden = getString(Res.string.bowel_trophy_hidden)
        onAllNodesWithContentDescription(hidden).assertCountEquals(Trophy.entries.size)
        onAllNodesWithContentDescription(hidden)[place].performScrollTo().performClick()
    }

    private fun cabinet(found: List<Trophy>) =
        Cabinet(
            completions = found.map { Completion(it, Uuid.random(), LocalDateTime.parse("2026-12-07T09:00")) },
            progress = counting.mapValues { Progress(it.value, it.value) },
        )

    private fun everything() = cabinet(Trophy.entries)

    private fun entry(
        halves: Int,
        kinds: Set<EntryKind> = emptySet(),
        place: Place? = null,
    ): BowelEntry {
        val instant = LocalDateTime.parse("2026-12-07T09:00").toInstant(TimeZone.UTC)
        return BowelEntry(
            id = Uuid.random(),
            occurredAt = instant,
            timeZoneId = "UTC",
            rating = checkNotNull(Rating.ofHalfPoints(halves)),
            kinds = kinds,
            stoolType = null,
            minutes = null,
            place = place,
            pay = null,
            location = null,
            description = EntryDescription.EMPTY,
            createdAt = instant,
            updatedAt = instant,
        )
    }

    private companion object {
        /** Colours this close are the same one, rounded. */
        const val SAME = 0.02f
    }
}
