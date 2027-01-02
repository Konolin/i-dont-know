package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_today
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_in_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_keep
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_king_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_regular_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zen_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.holdDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.uuid.Uuid

/** The ducks, on entries and settings that are really stored. It is 7 Dec 2026, 10:00. */
@OptIn(ExperimentalTestApi::class)
class DucksFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-76 AC-78 and AC-79 at the start only Classic has moved in`() =
        runFlow {
            launchApp {
                openDucks()
                shown("1 of 24 moved in")
                shown("From your entries")
                shown("1 of 6")
                shown("From your trophies")
                shown("0 of 18")
                onAllNodesWithContentDescription("Not unlocked yet").assertCountEquals(23)
                // Until the first tap the card has the one on the toilet.
                shown("Here from the start")
                shown(Res.string.bowel_duck_in_use)
                onNodeWithText("Use this duck").assertDoesNotExist()
                assertTapTargetsAreAccessible()

                // The first locked one is Regular.
                onAllNodesWithContentDescription("Not unlocked yet")[0].performScrollTo().performClick()
                shown("???")
                shown("Moves in when you have 10 entries.")
                shown("0 of 10")
                onNodeWithText("Regular").assertDoesNotExist()
                onNodeWithText("Here from the start").assertDoesNotExist()

                // The seventh is King, which comes with a trophy.
                onAllNodesWithContentDescription("Not unlocked yet")[5].performScrollTo().performClick()
                waitUntilExactlyOneExists(
                    hasText("Comes with a trophy you have not found. Hint:", substring = true),
                    timeoutMillis = 5_000,
                )
            }
        }

    @Test
    fun `AC-80 and AC-81 the chosen duck stays until it is locked and returns with its trophy`() =
        runFlow {
            // Rated 5, which brings Ghost wipe and with it King.
            launchApp {
                saveFromRoom()
                shown("And a new duck moved in: King")
                button(Res.string.bowel_found_done).performClick()
                shown("Last seen today, 10:00")
            }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                openDucks()
                shown("2 of 24 moved in")
                duck("King").performScrollTo().performClick()
                shown("Came with the trophy Ghost wipe")
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
            }

            launchApp {
                shown(Res.string.bowel_duck_king_hello)
                onNodeWithText(getString(Res.string.bowel_duck_classic_hello)).assertDoesNotExist()
            }

            // From 5 to 3 out of 5, so the trophy is gone.
            editRating { repeat(4) { onNode(ratingButton(Res.string.bowel_rating_less)).performClick() } }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                openDucks()
                shown("1 of 24 moved in")
                shown("Here from the start")
            }

            // And back to 5. Nothing was chosen in between.
            editRating { repeat(4) { onNode(ratingButton(Res.string.bowel_rating_more)).performClick() } }

            launchApp {
                shown(Res.string.bowel_duck_king_hello)
            }
        }

    @Test
    fun `AC-79 and AC-80 the card starts with the chosen duck and another choice replaces it`() =
        runFlow {
            launchApp { koin -> repeat(12) { koin.add(entry(back = (it + 1).days, halves = 6)) } }

            launchApp {
                openDucks()
                duck("Regular").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
            }

            launchApp {
                openDucks()
                shown("Officially regular.")
                shown("Unlocked at 10 entries")
                shown(Res.string.bowel_duck_in_use)

                // The first locked one is VIP.
                onAllNodesWithContentDescription("Not unlocked yet")[0].performScrollTo().performClick()
                shown("Moves in when you have 25 entries.")
                shown("12 of 25")

                duck("Classic").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
            }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                openDucks()
                shown("Here from the start")
                onNodeWithText(getString(Res.string.bowel_duck_use)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-75 the tenth entry shows Regular and keeping leaves the duck as it was`() =
        runFlow {
            launchApp { koin -> repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) } }

            launchApp {
                saveRatedThree()
                shown("10 entries")
                shown("Regular")
                shown("Officially regular.")
                assertTapTargetsAreAccessible()
                button(Res.string.bowel_duck_keep).performClick()
                shown("Last seen today, 10:00")
            }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                openDucks()
                shown("2 of 24 moved in")
            }
        }

    @Test
    fun `AC-75 and AC-59 the new duck can be used at once and says its own hello`() =
        runFlow {
            launchApp { koin -> repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) } }

            launchApp {
                saveRatedThree()
                shown("Regular")
                button(Res.string.bowel_duck_use).performClick()
                shown("Last seen today, 10:00")
                // Not the line about the entry that was just saved.
                shown(Res.string.bowel_duck_regular_hello)
                onNodeWithText(getString(Res.string.bowel_duck_classic_hello)).assertDoesNotExist()
            }

            launchApp {
                shown(Res.string.bowel_duck_regular_hello)
            }
        }

    @Test
    fun `AC-75 back while the choice is being stored waits for it and returns to the room`() =
        runFlow {
            launchApp { koin -> repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) } }

            launchApp {
                saveRatedThree()
                shown("Regular")
                // Another writer holds the database, so the choice isn't stored until it lets go.
                holdDatabase(addon.id).use {
                    button(Res.string.bowel_duck_use).performClick()
                    waitForIdle()
                    pressBack()
                    waitForIdle()
                    onNodeWithText("Officially regular.").assertExists()
                }
                shown(Res.string.bowel_duck_regular_hello)
                assertFalse(hasLeftApp)
            }

            launchApp {
                shown(Res.string.bowel_duck_regular_hello)
                onNodeWithText(getString(Res.string.bowel_duck_classic_hello)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-75 and AC-82 a choice that can't be stored keeps the screen and the duck`() =
        runFlow {
            launchApp { koin -> repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) } }
            refuseSettings()

            launchApp {
                saveRatedThree()
                shown("Regular")
                button(Res.string.bowel_duck_use).performClick()
                shown(Res.string.bowel_duck_failed)
                onNodeWithText("Officially regular.").assertIsDisplayed()
                button(Res.string.bowel_duck_keep).performClick()
                shown("Last seen today, 10:00")
            }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
            }
        }

    @Test
    fun `AC-82 on the ducks screen a choice that can't be stored is said and changes nothing`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }
            refuseSettings()

            launchApp {
                openDucks()
                duck("King").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_failed)
                onNodeWithText(getString(Res.string.bowel_duck_in_use)).assertDoesNotExist()

                // It is about that try, so another duck's card doesn't say it.
                duck("Classic").performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
                onNodeWithText(getString(Res.string.bowel_duck_failed)).assertDoesNotExist()
            }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
            }
        }

    @Test
    fun `AC-50 entries that can't be read show no ducks and no number`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }
            changeDatabase(addon.id, "UPDATE bowel_entry SET tag = 'MOON'")

            launchApp {
                shown(Res.string.bowel_load_failed)
                openDucks()
                shown(Res.string.bowel_load_failed)
                onNodeWithText("moved in", substring = true).assertDoesNotExist()
                onNodeWithText("From your entries").assertDoesNotExist()
                onAllNodesWithContentDescription("Not unlocked yet").assertCountEquals(0)
            }
        }

    @Test
    fun `AC-80 and AC-81 the chosen duck is the one drawn in the room and on the form`() =
        runFlow {
            var roomClassic = IntArray(0)
            var formClassic = IntArray(0)
            // Only the choice changes between the launches, so only the duck can change what is drawn.
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }
            launchApp {
                roomClassic = roomDuck()
                formClassic = newForm(this@runFlow)
            }

            launchApp {
                openDucks()
                duck("King").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
            }

            launchApp {
                assertFalse(roomClassic.contentEquals(roomDuck()), "The room still draws Classic")
                assertFalse(formClassic.contentEquals(newForm(this@runFlow)), "The form still draws Classic")
            }

            // Zen is locked: there is no entry rated 2.5.
            launchApp { koin -> koin.choose(Duck.ZEN) }

            launchApp {
                assertContentEquals(roomClassic, roomDuck())
                assertContentEquals(formClassic, newForm(this@runFlow))
            }
        }

    @Test
    fun `AC-80 and AC-81 a new choice replaces a locked one for good`() =
        runFlow {
            var fullRoll: Uuid? = null
            launchApp { koin ->
                fullRoll = koin.stored(entry(back = 2.days, halves = 10))
                koin.add(entry(back = 1.days, halves = 5))
            }
            launchApp {
                openDucks()
                duck("King").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
            }
            launchApp { koin -> assertNull(koin.get<BowelEntryRepository>().delete(checkNotNull(fullRoll))) }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                openDucks()
                duck("Zen").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_in_use)
            }

            // King is unlocked again, but Zen was chosen since.
            launchApp { koin -> koin.add(entry(back = 2.days, halves = 10)) }

            launchApp {
                shown(Res.string.bowel_duck_zen_hello)
                openDucks()
                // Until the first tap the card has the chosen one.
                shown("Came with the trophy Perfectly mid")
                shown(Res.string.bowel_duck_in_use)
            }
        }

    @Test
    fun `AC-80 back right after choosing on the ducks screen still stores the duck`() =
        runFlow {
            launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }

            launchApp {
                openDucks()
                duck("King").performScrollTo().performClick()
                // Another writer holds the database, so the choice isn't stored until it lets go.
                holdDatabase(addon.id).use {
                    button(Res.string.bowel_duck_use).performScrollTo().performClick()
                    waitForIdle()
                    pressBack()
                    waitForIdle()
                }
                shown(Res.string.bowel_duck_king_hello)
            }

            launchApp {
                shown(Res.string.bowel_duck_king_hello)
                onNodeWithText(getString(Res.string.bowel_duck_classic_hello)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-76 AC-78 and AC-79 the card says where a duck came from and what a locked one takes`() =
        runFlow {
            launchApp { koin ->
                repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) }
                koin.add(entry(back = 10.days, halves = 10))
            }

            launchApp {
                openDucks()
                shown("3 of 24 moved in")
                shown("2 of 6")
                shown("1 of 18")

                duck("Regular").performScrollTo().performClick()
                shown("Officially regular.")
                shown("Unlocked at 10 entries")

                // The first locked one is VIP.
                onAllNodesWithContentDescription("Not unlocked yet")[0].performScrollTo().performClick()
                shown("Moves in when you have 25 entries.")
                shown("10 of 25")
                shown("???")
                onNodeWithText("VIP").assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_duck_use)).assertDoesNotExist()

                // The fifth locked one is Zen, after Veteran, Golden and Final boss.
                onAllNodesWithContentDescription("Not unlocked yet")[4].performScrollTo().performClick()
                shown("Comes with a trophy you have not found. Hint: Aim for the middle.")
                onNodeWithText("Zen").assertDoesNotExist()
                onNodeWithText(getString(Res.string.bowel_duck_use)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-59 and AC-81 an entry that brings the chosen duck back is still the one talked about`() =
        runFlow {
            // King is chosen but locked, as after its entry was deleted.
            launchApp { koin -> koin.choose(Duck.KING) }

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                saveFromRoom()
                shown("And a new duck moved in: King")
                button(Res.string.bowel_found_done).performClick()
                // No duck was chosen, so King talks about the entry and doesn't greet yet.
                shown(Res.string.bowel_line_none)
                onNodeWithText(getString(Res.string.bowel_duck_king_hello)).assertDoesNotExist()
            }

            launchApp {
                shown(Res.string.bowel_duck_king_hello)
            }
        }

    @Test
    fun `AC-74 several new ducks are all named`() =
        runFlow {
            launchApp { koin -> repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) } }

            launchApp {
                saveFromRoom()
                shown("And new ducks moved in: Regular, King")
                onNodeWithText("And a new duck moved in:", substring = true).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-75 a choice that failed can be tried again`() =
        runFlow {
            launchApp { koin -> repeat(9) { koin.add(entry(back = (it + 1).days, halves = 6)) } }
            refuseSettings()

            launchApp {
                saveRatedThree()
                shown("Regular")
                button(Res.string.bowel_duck_use).performClick()
                shown(Res.string.bowel_duck_failed)

                changeDatabase(addon.id, "DROP TRIGGER refuse")
                button(Res.string.bowel_duck_use).performClick()
                shown(Res.string.bowel_duck_regular_hello)
            }

            launchApp {
                shown(Res.string.bowel_duck_regular_hello)
                onNodeWithText(getString(Res.string.bowel_duck_classic_hello)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-81 and AC-82 while the choice can't be read Classic sits there and no other can be stored`() =
        runFlow {
            launchApp { koin ->
                koin.add(entry(back = 1.days, halves = 10))
                koin.choose(Duck.KING)
            }
            changeDatabase(addon.id, "UPDATE bowel_settings SET duck = 'PIGEON'")

            launchApp {
                shown(Res.string.bowel_duck_classic_hello)
                openDucks()
                // The ducks themselves come from the entries, which can be read.
                shown("2 of 24 moved in")
                shown("Here from the start")
                shown(Res.string.bowel_duck_in_use)
                duck("King").performScrollTo().performClick()
                button(Res.string.bowel_duck_use).performScrollTo().performClick()
                shown(Res.string.bowel_duck_failed)
                onNodeWithText(getString(Res.string.bowel_duck_king_hello)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-60 with large text a duck can be picked and used`() =
        withPhoneIn("UTC") {
            runAddonFlowTest(addon, FakeClock(NOW), fontScale = 2f) {
                launchApp { koin -> koin.add(entry(back = 1.days, halves = 10)) }

                launchApp {
                    // With large text the duck on the toilet is further down the room.
                    val way = hasContentDescription("Ducks") and hasClickAction()
                    waitUntilExactlyOneExists(way, timeoutMillis = 5_000)
                    onNode(way).performScrollTo()
                    openDucks()
                    duck("King").performScrollTo().performClick()
                    shown("Came with the trophy Ghost wipe")
                    button(Res.string.bowel_duck_use).performScrollTo().assertIsDisplayed()
                    assertTapTargetsAreAccessible()
                    button(Res.string.bowel_duck_use).performClick()
                    waitUntilExactlyOneExists(hasText(getString(Res.string.bowel_duck_in_use)), timeoutMillis = 5_000)
                }
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    /** SQLite refuses to store the settings from now on. */
    private fun FlowTest.refuseSettings() =
        changeDatabase(
            addon.id,
            "CREATE TRIGGER refuse BEFORE INSERT ON bowel_settings BEGIN SELECT RAISE(ABORT, 'full'); END",
        )

    /** Opens the only entry of today from the list, changes its rating and saves. */
    private fun FlowTest.editRating(change: suspend ComposeUiTest.() -> Unit) =
        launchApp {
            openList()
            val today = hasText(getString(Res.string.bowel_date_today)) and hasClickAction()
            waitUntilExactlyOneExists(today, timeoutMillis = 5_000)
            onNode(today).performClick()
            val edit = hasText(getString(Res.string.bowel_edit)) and hasClickAction()
            waitUntilExactlyOneExists(edit, timeoutMillis = 5_000)
            onNode(edit).performClick()
            waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
            change()
            waitForIdle()
            button(Res.string.bowel_save).performClick()
            waitUntilExactlyOneExists(edit, timeoutMillis = 5_000)
        }

    private suspend fun Koin.stored(draft: EntryDraft): Uuid =
        assertIs<Outcome.Success<Uuid>>(get<BowelEntryRepository>().add(draft, TimeZone.UTC)).value

    /** Stores a choice without the screen, which only offers unlocked ducks. */
    private suspend fun Koin.choose(duck: Duck) {
        assertNull(get<BowelSettingsRepository>().change { it.copy(duck = duck) })
    }

    /** What is drawn around the duck on the toilet. */
    private fun ComposeUiTest.roomDuck(): IntArray {
        val duck = hasContentDescription("Ducks") and hasClickAction()
        waitUntilExactlyOneExists(duck, timeoutMillis = 5_000)
        waitForIdle()
        return pixels(onNode(duck))
    }

    /** What is drawn on the form for a new entry as it opens. Leaves the form again. */
    private suspend fun ComposeUiTest.newForm(phone: FlowTest): IntArray {
        openForm()
        waitForIdle()
        val drawn = pixels(onRoot())
        phone.pressBack()
        waitForIdle()
        return drawn
    }

    private fun pixels(node: SemanticsNodeInteraction): IntArray = node.captureToImage().toPixelMap().buffer

    private suspend fun ratingButton(label: StringResource) = hasContentDescription(getString(label))

    private fun ComposeUiTest.openDucks() {
        val way = hasContentDescription("Ducks") and hasClickAction()
        waitUntilExactlyOneExists(way, timeoutMillis = 5_000)
        onNode(way).performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.duck(name: String) = onNode(hasContentDescription(name) and hasClickAction())

    private suspend fun ComposeUiTest.button(label: StringResource) =
        onNode(hasText(getString(label)) and hasClickAction())

    private suspend fun ComposeUiTest.openForm() {
        val pull = getString(Res.string.bowel_pull)
        waitUntilExactlyOneExists(hasText(pull), timeoutMillis = 5_000)
        onNodeWithText(pull).performClick()
        waitUntilExactlyOneExists(ratingButton(Res.string.bowel_rating_more), timeoutMillis = 5_000)
    }

    /** An entry rated 5, saved with the form as it opens otherwise. */
    private suspend fun ComposeUiTest.saveFromRoom() {
        openForm()
        onNode(ratingButton(Res.string.bowel_rating_more)).performClick()
        waitForIdle()
        button(Res.string.bowel_save).performClick()
    }

    /** An entry rated 3, which brings no trophy. */
    private suspend fun ComposeUiTest.saveRatedThree() {
        openForm()
        repeat(4) { onNode(ratingButton(Res.string.bowel_rating_less)).performClick() }
        waitForIdle()
        button(Res.string.bowel_save).performClick()
    }
}
