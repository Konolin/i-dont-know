package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.text.AnnotatedString
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_confirm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete_text_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_exists
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_full
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_new
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_places
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_guess
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_unset
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings_guess
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_friends_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_work
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** The user's own places, from the form and the settings to the database file. */
@OptIn(ExperimentalTestApi::class)
class PlacesFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-19 AC-94 a new place from the form is picked at once and saved with the entry`() =
        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_place_new)
                nameField().performTextInput("  Gym  ")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                val chip = hasText("Gym") and isToggleable()
                waitUntilExactlyOneExists(chip, timeoutMillis = 5_000)
                onNode(chip).assertIsOn()
                assertTapTargetsAreAccessible()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performScrollTo().performClick()
                tap(Res.string.bowel_save)
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_save)), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                val place = koin.places().single()
                assertEquals("Gym", place.name.value)
                assertEquals(place, koin.entries().single().place)
                openList()
                waitUntilExactlyOneExists(hasText("Gym", substring = true), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-95 a name that is taken is refused, capitals or not, and a long one is cut`() =
        runFlow {
            launchApp { koin -> koin.addPlace("Gym") }

            launchApp {
                openSettings()
                tap(Res.string.bowel_place_new)
                button(Res.string.bowel_place_save).assertIsNotEnabled()
                nameField().performTextInput("gYM")
                tap(Res.string.bowel_place_save)
                shown(Res.string.bowel_place_exists)
                // A built-in place counts too, and the message goes once the name changes.
                nameField().performTextReplacement("home")
                tap(Res.string.bowel_place_save)
                shown(Res.string.bowel_place_exists)
                nameField().performTextReplacement("   ")
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_place_exists)), timeoutMillis = 5_000)
                button(Res.string.bowel_place_save).assertIsNotEnabled()
                nameField().performTextReplacement("")
                nameField().performTextInput("abcdefghij".repeat(4))
                waitUntilExactlyOneExists(hasSetTextAction() and hasText("abcdefghij".repeat(3)))
                // The spaces around a name are cut, so they take nothing of the 30.
                nameField().performTextReplacement("")
                nameField().performTextInput("  " + "abcdefghij".repeat(3))
                waitUntilExactlyOneExists(hasSetTextAction() and hasText("  " + "abcdefghij".repeat(3)))
                tap(Res.string.bowel_cancel)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)

                // One that is free is stored from here too.
                tap(Res.string.bowel_place_new)
                assertTapTargetsAreAccessible()
                nameField().performTextInput("Pool")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Pool") and hasText("0 entries"), timeoutMillis = 5_000)
            }

            launchApp { koin -> assertEquals(listOf("Gym", "Pool"), koin.places().map { it.name.value }) }
        }

    @Test
    fun `AC-95 with 30 places there is no way to add one`() =
        runFlow {
            launchApp { koin -> repeat(30) { koin.addPlace("Place $it") } }

            launchApp {
                openForm()
                shown(Res.string.bowel_place_full)
                onNodeWithText(getString(Res.string.bowel_place_new)).assertDoesNotExist()
                pressBack()
                openSettings()
                waitUntilExactlyOneExists(hasText(getString(Res.string.bowel_place_full)), timeoutMillis = 5_000)
                onNodeWithText(getString(Res.string.bowel_place_new)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-107 the settings count the entries of each place, and a new name shows on them`() =
        runFlow {
            launchApp { koin -> koin.add(draft(koin.addPlace("Gym"))) }

            launchApp {
                openSettings()
                shown(Res.string.bowel_pay_line)
                waitUntilExactlyOneExists(hasText("Gym") and hasText("1 entry"), timeoutMillis = 5_000)
                onNode(hasText("Home") and hasText("0 entries")).assertExists()
                onNode(hasText("Work") and hasText("0 entries, counts as company time")).assertExists()
                assertTapTargetsAreAccessible()

                edit("Gym")
                nameField().assertTextContains("Gym")
                nameField().performTextReplacement("Pool")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Pool") and hasText("1 entry"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                assertEquals(
                    "Pool",
                    koin
                        .places()
                        .single()
                        .name.value,
                )
                openList()
                waitUntilExactlyOneExists(hasText("Pool", substring = true), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-108 deleting a place takes it off its entries and changes nothing else of them`() =
        runFlow {
            var before: BowelEntry? = null
            launchApp { koin ->
                koin.add(draft(koin.addPlace("Gym")))
                before = koin.entries().single()
            }

            launchApp {
                openSettings()
                edit("Gym")
                tap(Res.string.bowel_place_delete)
                waitUntilExactlyOneExists(hasText("Delete Gym?"), timeoutMillis = 5_000)
                onNode(hasText("1 entry", substring = true) and hasAnyAncestor(isDialog())).assertExists()
                // Cancelling keeps it.
                tap(Res.string.bowel_cancel)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                edit("Gym")
                tap(Res.string.bowel_place_delete)
                tap(Res.string.bowel_delete_confirm)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilDoesNotExist(hasText("Gym"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                assertEquals(emptyList(), koin.places())
                val after = koin.entries().single()
                assertNull(after.place)
                assertEquals(before?.copy(place = null, updatedAt = after.updatedAt), after)
            }
        }

    @Test
    fun `AC-108 a delete that fails says so and changes nothing`() =
        runFlow {
            var before: BowelEntry? = null
            launchApp { koin ->
                koin.add(draft(koin.addPlace("Gym")))
                before = koin.entries().single()
            }
            // The last step of a delete.
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp {
                openSettings()
                edit("Gym")
                tap(Res.string.bowel_place_delete)
                tap(Res.string.bowel_delete_confirm)
                shown(Res.string.bowel_place_failed)
                onNodeWithText("Delete Gym?").assertExists()
            }

            launchApp { koin ->
                assertEquals(
                    "Gym",
                    koin
                        .places()
                        .single()
                        .name.value,
                )
                assertEquals(before, koin.entries().single())
            }
        }

    @Test
    fun `AC-108 a place that no entry uses says that`() =
        runFlow {
            launchApp { koin -> koin.addPlace("Gym") }

            launchApp {
                openSettings()
                edit("Gym")
                tap(Res.string.bowel_place_delete)
                waitUntilExactlyOneExists(
                    hasText(getString(Res.string.bowel_place_delete_text_none)),
                    timeoutMillis = 5_000,
                )
                onNodeWithText("Delete Gym?").assertExists()
            }
        }

    @Test
    fun `AC-96 AC-99 the settings open from the gear and keep the guess turned off`() =
        runFlow {
            launchApp {
                openSettings()
                onNode(guessSwitch()).assertIsOn()
                onNode(guessSwitch()).performScrollTo().performClick()
                waitUntilExactlyOneExists(guessSwitch() and isOff(), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                assertEquals(false, koin.guesses())
                openSettings()
                onNode(guessSwitch()).assertIsOff()
            }
        }

    @Test
    fun `AC-96 a setting that can't be saved says so and shows the old value`() =
        runFlow {
            launchApp { koin -> koin.addPlace("Gym") }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_settings BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp { koin ->
                openSettings()
                onNode(guessSwitch()).performScrollTo().performClick()
                shown(Res.string.bowel_settings_failed)
                onNode(guessSwitch()).assertIsOn()
                assertEquals(true, koin.guesses())
            }
        }

    @Test
    fun `AC-94 places added one after another in the settings each get an empty dialog and are kept`() =
        runFlow {
            launchApp {
                openSettings()
                tap(Res.string.bowel_place_new)
                // A place that isn't there yet can't be deleted.
                onNodeWithText(getString(Res.string.bowel_place_delete)).assertDoesNotExist()
                nameField().performTextInput("Test gym")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Test gym"), timeoutMillis = 5_000)

                tap(Res.string.bowel_place_new)
                waitUntilExactlyOneExists(hasSetTextAction() and hasAnyAncestor(isDialog()), timeoutMillis = 5_000)
                nameField().assert(hasEditableText(""))
                nameField().performTextInput("Test pool")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Test pool"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                assertEquals(listOf("Test gym", "Test pool"), koin.places().map { it.name.value })
                openSettings()
                waitUntilExactlyOneExists(hasText("Test pool"), timeoutMillis = 5_000)
                // The order they were added in, and the button last (AC-107).
                assertBelowEachOther(
                    getString(Res.string.bowel_tag_friends_home),
                    "Test gym",
                    "Test pool",
                    getString(Res.string.bowel_place_new),
                )
            }
        }

    @Test
    fun `AC-19 AC-94 on the form a new place takes over from the picked one and cancel adds nothing`() =
        runFlow {
            launchApp {
                openForm()
                chip(getString(Res.string.bowel_tag_home)).performScrollTo().performClick()
                tap(Res.string.bowel_place_new)
                nameField().performTextInput("Test draft")
                tap(Res.string.bowel_cancel)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                chip(getString(Res.string.bowel_tag_home)).assertIsOn()

                tap(Res.string.bowel_place_new)
                waitUntilExactlyOneExists(hasSetTextAction() and hasAnyAncestor(isDialog()), timeoutMillis = 5_000)
                nameField().assert(hasEditableText(""))
                nameField().performTextInput("Test gym")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Test gym") and isToggleable(), timeoutMillis = 5_000)
                chip("Test gym").assertIsOn()
                chip(getString(Res.string.bowel_tag_home)).assertIsOff()

                tap(Res.string.bowel_place_new)
                waitUntilExactlyOneExists(hasSetTextAction() and hasAnyAncestor(isDialog()), timeoutMillis = 5_000)
                nameField().assert(hasEditableText(""))
                nameField().performTextInput("Test pool")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Test pool") and isToggleable(), timeoutMillis = 5_000)
                chip("Test pool").assertIsOn()
                chip("Test gym").assertIsOff()
            }

            launchApp { koin -> assertEquals(listOf("Test gym", "Test pool"), koin.places().map { it.name.value }) }
        }

    @Test
    fun `AC-95 a new place that can't be stored stays in the dialog and can be saved again`() =
        runFlow {
            launchApp { koin -> koin.addPlace("Test gym") }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_place BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp { koin ->
                openForm()
                tap(Res.string.bowel_place_new)
                nameField().performTextInput("Test pool")
                tap(Res.string.bowel_place_save)
                shown(Res.string.bowel_place_failed)
                nameField().assert(hasEditableText("Test pool"))
                assertEquals(listOf("Test gym"), koin.places().map { it.name.value })

                changeDatabase(addon.id, "DROP TRIGGER refuse")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilExactlyOneExists(hasText("Test pool") and isToggleable(), timeoutMillis = 5_000)
                chip("Test pool").assertIsOn()
            }

            launchApp { koin -> assertEquals(listOf("Test gym", "Test pool"), koin.places().map { it.name.value }) }
        }

    @Test
    fun `AC-95 AC-107 a new name that can't be stored stays in the dialog and the old one is kept`() =
        runFlow {
            launchApp { koin -> koin.addPlace("Test gym") }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE UPDATE ON bowel_place BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp {
                openSettings()
                edit("Test gym")
                nameField().performTextReplacement("Test pool")
                tap(Res.string.bowel_place_save)
                shown(Res.string.bowel_place_failed)
                nameField().assert(hasEditableText("Test pool"))
            }

            launchApp { koin -> assertEquals(listOf("Test gym"), koin.places().map { it.name.value }) }
        }

    @Test
    fun `AC-95 the 30th place can be added and after it or with more from an import no other`() =
        runFlow {
            launchApp { koin -> repeat(29) { koin.addPlace("Test place $it") } }

            launchApp {
                openSettings()
                // Below a long list, so this also scrolls there (AC-60).
                waitUntilExactlyOneExists(hasText(getString(Res.string.bowel_place_new)), timeoutMillis = 5_000)
                onNodeWithText(getString(Res.string.bowel_place_new)).performScrollTo().assertIsDisplayed()
                tap(Res.string.bowel_place_new)
                nameField().performTextInput("Test last")
                tap(Res.string.bowel_place_save)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                shown(Res.string.bowel_place_full)
                onNodeWithText(getString(Res.string.bowel_place_new)).assertDoesNotExist()
            }
            // Only an import can bring a 31st.
            changeDatabase(
                addon.id,
                "INSERT INTO bowel_place (id, name, createdAt, updatedAt) " +
                    "VALUES ('00000000-0000-0000-0000-000000000031', 'Test imported', 1, 1)",
            )

            launchApp { koin ->
                assertEquals(31, koin.places().size)
                openForm()
                shown(Res.string.bowel_place_full)
                onNodeWithText(getString(Res.string.bowel_place_new)).assertDoesNotExist()
                pressBack()
                openSettings()
                shown(Res.string.bowel_place_full)
                onNodeWithText(getString(Res.string.bowel_place_new)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-96 AC-107 AC-108 the settings count several entries and name the number that lose their place`() =
        runFlow {
            launchApp { koin ->
                val gym = koin.addPlace("Test gym")
                val home = Place.BuiltIn(PlaceTag.HOME)
                listOf(home, home, Place.BuiltIn(PlaceTag.WORK), gym, gym, null).forEach { koin.add(draft(it)) }
            }

            launchApp {
                openSettings()
                val two = getPluralString(Res.plurals.bowel_place_entries, 2, 2)
                val one = getPluralString(Res.plurals.bowel_place_entries, 1, 1)
                val none = getPluralString(Res.plurals.bowel_place_entries, 0, 0)
                waitUntilExactlyOneExists(hasText("Test gym") and hasText(two), timeoutMillis = 5_000)
                onNode(hasText(getString(Res.string.bowel_tag_home)) and hasText(two)).assertExists()
                val work = getString(Res.string.bowel_tag_work)
                onNode(hasText(work) and hasText(getString(Res.string.bowel_place_company, one))).assertExists()
                onNode(hasText(getString(Res.string.bowel_tag_friends_home)) and hasText(none)).assertExists()
                // Only the user's own place can be edited.
                onAllNodes(hasText(getString(Res.string.bowel_place_edit)) and hasClickAction()).assertCountEquals(1)
                onNodeWithText(getString(Res.string.bowel_pay_line)).assertExists()
                assertBelowEachOther(
                    getString(Res.string.bowel_pay_line),
                    getString(Res.string.bowel_settings_guess),
                    getString(Res.string.bowel_places),
                    getString(Res.string.bowel_tag_home),
                    getString(Res.string.bowel_tag_work),
                    getString(Res.string.bowel_tag_friends_home),
                    "Test gym",
                    getString(Res.string.bowel_place_new),
                )

                edit("Test gym")
                nameField().assert(hasEditableText("Test gym"))
                tap(Res.string.bowel_place_delete)
                val lose = getPluralString(Res.plurals.bowel_place_delete_text, 2, 2)
                waitUntilExactlyOneExists(hasText(lose), timeoutMillis = 5_000)
            }
        }

    @Test
    fun `AC-108 a delete that failed can be tried again`() =
        runFlow {
            launchApp { koin -> koin.add(draft(koin.addPlace("Test gym"))) }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp {
                openSettings()
                edit("Test gym")
                tap(Res.string.bowel_place_delete)
                tap(Res.string.bowel_delete_confirm)
                shown(Res.string.bowel_place_failed)
                tap(Res.string.bowel_cancel)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)

                // Asked again, the old failure is gone.
                edit("Test gym")
                tap(Res.string.bowel_place_delete)
                val question = getString(Res.string.bowel_place_delete_title, "Test gym")
                waitUntilExactlyOneExists(hasText(question), timeoutMillis = 5_000)
                onNodeWithText(getString(Res.string.bowel_place_failed)).assertDoesNotExist()
                tap(Res.string.bowel_delete_confirm)
                shown(Res.string.bowel_place_failed)

                changeDatabase(addon.id, "DROP TRIGGER refuse")
                tap(Res.string.bowel_delete_confirm)
                waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
                waitUntilDoesNotExist(hasText("Test gym"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                assertEquals(emptyList(), koin.places())
                assertNull(koin.entries().single().place)
            }
        }

    @Test
    fun `AC-96 the failure message goes once a setting is saved`() =
        runFlow {
            launchApp { koin -> koin.addPlace("Test gym") }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_settings BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp {
                openSettings()
                onNode(guessSwitch()).performScrollTo().performClick()
                shown(Res.string.bowel_settings_failed)
                changeDatabase(addon.id, "DROP TRIGGER refuse")
                onNode(guessSwitch()).performScrollTo().performClick()
                waitUntilExactlyOneExists(guessSwitch() and isOff(), timeoutMillis = 5_000)
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_settings_failed)), timeoutMillis = 5_000)
            }

            launchApp { koin -> assertEquals(false, koin.guesses()) }
        }

    @Test
    fun `AC-99 the switch turns the guess on a new entry off and on again`() =
        runFlow {
            launchApp {
                openSettings()
                onNode(guessSwitch()).performScrollTo().performClick()
                waitUntilExactlyOneExists(guessSwitch() and isOff(), timeoutMillis = 5_000)
                pressBack()
                openForm()
                shown(Res.string.bowel_sat_unset)
                onNodeWithText(getString(Res.string.bowel_sat_guess)).assertDoesNotExist()

                pressBack()
                openSettings()
                onNode(guessSwitch()).performScrollTo().performClick()
                waitUntilExactlyOneExists(guessSwitch() and isOn(), timeoutMillis = 5_000)
                pressBack()
                openForm()
                shown(Res.string.bowel_sat_guess)
            }

            launchApp { koin ->
                assertEquals(true, koin.guesses())
                openForm()
                shown(Res.string.bowel_sat_guess)
            }
        }

    @Test
    fun `AC-50 the settings say that they can't be loaded and offer nothing to change`() =
        runFlow {
            launchApp { koin ->
                // Any change, so that there is a row of settings.
                assertNull(koin.get<BowelSettingsRepository>().change { it.copy(guessMinutes = false) })
                koin.add(draft(koin.addPlace("Test gym")))
            }
            val damages =
                listOf(
                    "UPDATE bowel_settings SET payCurrency = 'XXX'" to
                        "UPDATE bowel_settings SET payCurrency = 'EUR'",
                    "UPDATE bowel_place SET name = ''" to "UPDATE bowel_place SET name = 'Test gym'",
                    // The number of entries at each place can't be worked out then.
                    "UPDATE bowel_entry SET ratingHalfPoints = 99" to
                        "UPDATE bowel_entry SET ratingHalfPoints = 7",
                )

            damages.forEach { (damage, repair) ->
                changeDatabase(addon.id, damage)
                launchApp {
                    openGear()
                    shown(Res.string.bowel_load_failed)
                    onNodeWithText(getString(Res.string.bowel_settings_guess)).assertDoesNotExist()
                    onNodeWithText(getString(Res.string.bowel_places)).assertDoesNotExist()
                    onNodeWithText(getString(Res.string.bowel_place_new)).assertDoesNotExist()
                }
                changeDatabase(addon.id, repair)
            }

            launchApp { koin ->
                assertEquals(false, koin.guesses())
                assertEquals(listOf("Test gym"), koin.places().map { it.name.value })
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private fun draft(place: Place?) =
        EntryDraft(
            occurredAt = NOW,
            rating = rating(7),
            kinds = setOf(EntryKind.LONG),
            place = place,
            description = checkNotNull(EntryDescription.of("Test note")),
        )

    private suspend fun Koin.add(draft: EntryDraft) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, TimeZone.UTC))
    }

    private suspend fun Koin.addPlace(name: String): Place.Own {
        val added = get<PlaceRepository>().add(checkNotNull(PlaceName.of(name)), emptyList())
        return assertIs<Outcome.Success<Place.Own>>(added).value
    }

    private suspend fun Koin.places(): List<Place.Own> {
        val places = get<PlaceRepository>().places.first()
        return assertIs<Outcome.Success<List<Place.Own>>>(places).value
    }

    private suspend fun Koin.entries(): List<BowelEntry> {
        val entries = get<BowelEntryRepository>().entries.first()
        return assertIs<Outcome.Success<List<BowelEntry>>>(entries).value
    }

    private suspend fun Koin.guesses(): Boolean {
        val settings = get<BowelSettingsRepository>().settings.first()
        return assertIs<Outcome.Success<BowelSettings>>(settings).value.guessMinutes
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(Res.string.bowel_pull)
        shown(Res.string.bowel_rating_none)
    }

    private suspend fun ComposeUiTest.openSettings() {
        openGear()
        shown(Res.string.bowel_places)
    }

    private suspend fun ComposeUiTest.openGear() {
        val gear = hasContentDescription(getString(Res.string.bowel_settings))
        waitUntilExactlyOneExists(gear, timeoutMillis = 5_000)
        onNode(gear).performClick()
        shown(Res.string.bowel_settings)
    }

    /** What is typed in a field, which is not the text around it. */
    private fun hasEditableText(text: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text))

    /** The choice on the form. */
    private fun ComposeUiTest.chip(name: String) = onNode(hasText(name) and isToggleable())

    private fun ComposeUiTest.assertBelowEachOther(vararg texts: String) {
        val tops = texts.map { onNodeWithText(it).fetchSemanticsNode().positionInRoot.y }
        assertEquals(tops.sorted().distinct(), tops, texts.joinToString())
    }

    private fun ComposeUiTest.edit(place: String) {
        val edit = hasContentDescription("Edit $place")
        waitUntilExactlyOneExists(edit, timeoutMillis = 5_000)
        onNode(edit).performScrollTo().performClick()
        waitUntilExactlyOneExists(hasSetTextAction() and hasAnyAncestor(isDialog()), timeoutMillis = 5_000)
    }

    private fun ComposeUiTest.nameField() = onNode(hasSetTextAction() and hasAnyAncestor(isDialog()))

    private suspend fun guessSwitch() = hasText(getString(Res.string.bowel_settings_guess)) and isToggleable()

    private suspend fun ComposeUiTest.button(text: StringResource) =
        onNode(hasText(getString(text)) and hasClickAction())

    private suspend fun ComposeUiTest.shown(text: StringResource) =
        waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.tap(text: StringResource) {
        val button = hasText(getString(text)) and hasClickAction()
        waitUntilExactlyOneExists(button, timeoutMillis = 5_000)
        val node = onNode(button)
        runCatching { node.performScrollTo() }
        node.performClick()
    }
}
