package com.konolin.idontknow.addons.boweltracker.ui.ducks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import kotlin.test.Test
import kotlin.test.assertEquals

/** The bath and the card with every duck moved in, against the spec's table "Text of the ducks". */
@OptIn(ExperimentalTestApi::class)
class DuckScreensTest {
    private data class Row(
        val name: String,
        val text: String,
        val from: String,
    )

    private fun byTrophy(
        name: String,
        text: String,
        trophy: String,
    ) = Row(name, text, "Came with the trophy $trophy")

    private val table =
        listOf(
            Row("Classic", "The original. Came with the bathroom.", "Here from the start"),
            Row("Regular", "Officially regular.", "Unlocked at 10 entries"),
            Row("VIP", "Skips the queue.", "Unlocked at 25 entries"),
            Row("Veteran", "Has seen things.", "Unlocked at 50 entries"),
            Row("Golden", "Solid gold. Do not flush.", "Unlocked at 100 entries"),
            Row("Final boss", "You did this.", "Unlocked at 250 entries"),
            byTrophy("King", "Holds court on a full roll.", "Ghost wipe"),
            byTrophy("Zen", "Not good, not bad. At peace with it.", "Perfectly mid"),
            byTrophy("Zombie", "Died on that toilet. Came back.", "Comeback"),
            byTrophy("Clown", "Said it was going great.", "Plot twist"),
            byTrophy("Mummy", "So that is where the roll went.", "Rock bottom"),
            byTrophy("Wizard", "Has seen every rating. All eleven.", "Completionist"),
            byTrophy("Speedrunner", "Left before the light came on.", "Speedrun"),
            byTrophy("Knight", "Accepted every side quest.", "Side quest"),
            byTrophy("Sequel", "Now there are two.", "The sequel"),
            byTrophy("Ghost", "Nothing was ever there.", "Nothing burger"),
            byTrophy("Dragon", "Same kebab, same result.", "Slow learner"),
            byTrophy("Firefighter", "Runs in when others run out.", "Clutch"),
            byTrophy("Burglar", "Was never here.", "Away game"),
            byTrophy("Manager", "Paid by the hour.", "On the clock"),
            byTrophy("Philosopher", "Thinking. Allegedly.", "Quick sync"),
            byTrophy("Night owl", "Knows what the fridge does at night.", "3 a.m. boss"),
            byTrophy("Tourist", "Came for the plumbing.", "Frequent flyer"),
            byTrophy("Rocket", "Starts the year with a bang.", "Same me"),
        )

    @Test
    fun `AC-76 and AC-79 the ducks swim in the order of the table and each has its own card`() =
        runComposeUiTest {
            var picked by mutableStateOf(Duck.CLASSIC)
            setContent {
                Box(Modifier.size(width = 360.dp, height = 640.dp)) {
                    val state =
                        DucksUiState.Loaded(
                            unlocked = Duck.entries.toSet(),
                            entries = 250,
                            shown = Duck.CLASSIC,
                            picked = picked,
                            changeFailed = false,
                        )
                    DucksContent(state, onBack = {}, onShow = { picked = it }, onUse = {})
                }
            }
            waitUntilExactlyOneExists(hasText(table.first().from), timeoutMillis = 5_000)

            val swimming =
                onAllNodes(isSelectable())
                    .fetchSemanticsNodes()
                    .map { it.config[SemanticsProperties.ContentDescription].single() }
            assertEquals(table.map { it.name }, swimming)

            table.forEach { row ->
                onNode(hasContentDescription(row.name) and isSelectable()).performScrollTo().performClick()
                waitForIdle()
                // The names in the water are not read as texts, so these are all on the card.
                onNode(hasText(row.name)).assertExists()
                onNode(hasText(row.text)).assertExists()
                onNode(hasText(row.from)).assertExists()
            }
        }
}
