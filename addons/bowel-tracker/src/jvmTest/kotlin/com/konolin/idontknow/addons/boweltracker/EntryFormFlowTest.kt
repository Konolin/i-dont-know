package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.AT_HOME
import com.konolin.idontknow.addons.boweltracker.data.BUILT_IN_NAMES
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.placeName
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_tag
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_keep_editing
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_hard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_ask
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_hard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_picker_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_8
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_9
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_in_future
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import com.konolin.idontknow.core.ui.resources.nav_back
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** Adding and editing an entry on the form, down to the database file. It is Monday 7 Dec 2026, 10:00 UTC. */
@OptIn(ExperimentalTestApi::class)
class EntryFormFlowTest {
    private val addon = BowelTrackerAddon()
    private val clock = FakeClock(NOW + 37.seconds)

    /** Where it is 01:00 of the same day, so that the entry's own zone shows. */
    private val elsewhere = TimeZoneContext.System.get("America/Anchorage")

    /** The days and numbers of Material's pickers are found by the words it gives them. */
    private val locale = Locale.getDefault()

    @BeforeTest
    fun useEnglish() = Locale.setDefault(Locale.US)

    @AfterTest
    fun restoreLocale() = Locale.setDefault(locale)

    @Test
    fun `AC-12 AC-22 and AC-49 an entry is stored as it was filled in, with the time the form opened at`() =
        runFlow {
            launchApp {
                openForm()
                shown(Res.string.bowel_form_add_title)
                shown(Res.string.bowel_rating_none)
                shown(Res.string.bowel_line_ask)
                button(Res.string.bowel_save).assertIsNotEnabled()

                // AC-16, AC-17 and AC-70: the first step down starts from a full roll.
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                shown(Res.string.bowel_rating_9)
                onNodeWithText("Roll left: 4.5 of 5").assertExists()
                button(Res.string.bowel_save).assertIsEnabled()
                // AC-62 and AC-71.
                tap(Res.string.bowel_kind_long)
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_line_easy_long)
                tap(Res.string.bowel_tag_home)
                onNode(hasSetTextAction()).performScrollTo().performTextInput("Test note")
                assertTapTargetsAreAccessible()

                // Later than the form opened: the entry keeps the time it opened at, and it isn't checked.
                clock.time -= 1.hours
                button(Res.string.bowel_save).performClick()
                // AC-74: the long one brings a trophy, which is shown before the list.
                shown(Res.string.bowel_trophy_side_quest)
                tap(Res.string.bowel_found_done)
                shown(Res.string.bowel_all_entries)
                waitUntilExactlyOneExists(
                    hasContentDescription("4.5 of 5") and hasClickAction(),
                    timeoutMillis = 5_000,
                )
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertEquals(NOW + 37.seconds, entry.occurredAt)
                assertEquals(rating(9), entry.rating)
                assertEquals(setOf(EntryKind.EASY, EntryKind.LONG), entry.kinds)
                assertEquals(AT_HOME, entry.place)
                assertEquals("Test note", entry.description.value)

                // And after the restart the list and the detail show what was filled in.
                openList()
                val row = hasText("Today") and hasClickAction()
                waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
                onNode(row).assertTextContains("Morning, Home").performClick()
                waitUntilExactlyOneExists(hasText("Test note"), timeoutMillis = 5_000)
                onNodeWithText("10:00, morning").assertExists()
                listOf("4.5 of 5", "Easy, Long", "Home").forEach { onNodeWithText(it).assertExists() }
            }
        }

    @Test
    fun `AC-22 a second tap on save stores nothing more`() =
        runFlow {
            launchApp {
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                val save = button(Res.string.bowel_save)
                mainClock.autoAdvance = false
                save.performClick()
                save.performClick()
                mainClock.autoAdvance = true
                shown(Res.string.bowel_all_entries)
            }

            launchApp { koin -> assertEquals(1, koin.entries().size) }
        }

    @Test
    fun `AC-23 a refused write keeps the form with every value`() =
        runFlow {
            launchApp { koin ->
                // So that the database is there.
                val draft = EntryDraft(occurredAt = NOW, rating = rating(2))
                assertIs<Outcome.Success<*>>(koin.get<BowelEntryRepository>().add(draft, elsewhere))
            }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_entry BEGIN SELECT RAISE(ABORT, 'full'); END",
            )

            launchApp {
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                tap(Res.string.bowel_kind_easy)
                button(Res.string.bowel_save).performClick()

                shown(Res.string.bowel_save_failed)
                shown(Res.string.bowel_form_add_title)
                shown(Res.string.bowel_line_easy)
                onNodeWithText("Roll left: 4.5 of 5").assertExists()
                button(Res.string.bowel_save).assertIsEnabled()
            }

            launchApp { koin -> assertEquals(1, koin.entries().size) }
        }

    @Test
    fun `AC-15 a time that is still to come is refused`() =
        runFlow {
            launchApp { koin ->
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_more)).performClick()
                tap(Res.string.bowel_date_change)
                waitUntilExactlyOneExists(hasText("December 8, 2026", substring = true), timeoutMillis = 5_000)
                onNode(hasText("December 8, 2026", substring = true)).performClick()
                onNodeWithText(getString(Res.string.bowel_picker_done)).performClick()

                button(Res.string.bowel_save).performClick()

                onNodeWithText(getString(Res.string.bowel_time_in_future)).assertExists()
                shown(Res.string.bowel_form_add_title)
                assertEquals(emptyList(), koin.entries())
            }
        }

    @Test
    fun `AC-26 leaving a changed form asks first`() =
        runFlow {
            launchApp { koin ->
                openForm()
                // Nothing changed: back leaves at once.
                pressBack()
                shown(Res.string.bowel_all_entries)

                openForm()
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_line_easy)
                pressBack()
                shown(Res.string.bowel_discard_title)
                onNodeWithText(getString(Res.string.bowel_keep_editing)).performClick()
                shown(Res.string.bowel_form_add_title)

                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                onNodeWithText(getString(Res.string.bowel_discard)).performClick()
                shown(Res.string.bowel_all_entries)
                assertEquals(emptyList(), koin.entries())

                // AC-71: what was picked on the discarded form is gone.
                openForm()
                shown(Res.string.bowel_line_ask)
                tap(Res.string.bowel_kind_easy)
                tap(Res.string.bowel_kind_easy)
                shown(Res.string.bowel_line_none)
                // Back where it started, so there is nothing to discard.
                pressBack()
                shown(Res.string.bowel_all_entries)
            }
        }

    @Test
    fun `AC-21 the notes take no more than 500 characters`() =
        runFlow {
            launchApp {
                openForm()
                onNode(hasSetTextAction()).performScrollTo().performTextInput("a".repeat(510))
                onNodeWithText("500 / 500").assertExists()
                onNode(hasSetTextAction()).performTextInput("b")
                onNode(hasSetTextAction()).assertTextContains("a".repeat(500))
            }
        }

    @Test
    fun `AC-24 AC-25 and AC-72 an entry is edited in its own time zone`() =
        runFlow {
            launchApp { koin ->
                val draft = EntryDraft(occurredAt = NOW, rating = rating(8), kinds = setOf(EntryKind.EASY))
                assertIs<Outcome.Success<*>>(koin.get<BowelEntryRepository>().add(draft, elsewhere))
            }

            launchApp {
                openDetail()
                openEditForm()
                shown(Res.string.bowel_rating_8)
                onNodeWithText("Today, 01:00").assertExists()
                clock.time += 1.hours
                onNode(hasSetTextAction()).performScrollTo().performTextInput("Edited note")

                button(Res.string.bowel_save).performClick()

                waitUntilExactlyOneExists(hasText("Edited note"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertEquals("Edited note", entry.description.value)
                assertEquals(NOW, entry.occurredAt)
                assertEquals(elsewhere.id, entry.timeZoneId)
                assertEquals(setOf(EntryKind.EASY), entry.kinds)
                assertEquals(NOW + 37.seconds + 1.hours, entry.updatedAt)
            }
        }

    @Test
    fun `AC-6 a pull of 60 dp on the list opens the form, a shorter one doesn't`() =
        runFlow {
            launchApp {
                openList()
                shown(Res.string.bowel_list_empty)
                // The paper goes back up after each, so two short pulls don't add up.
                repeat(2) { pull(dp = 40) }
                onAllNodesWithText(getString(Res.string.bowel_form_add_title)).assertCountEquals(0)

                // A dp above the limit, so that rounding to pixels can't fall short of it.
                pull(dp = 61)
                shown(Res.string.bowel_form_add_title)
            }
        }

    @Test
    fun `AC-13 and AC-22 a picked date and time are stored in the zone the form opened with`() =
        runFlow(phoneZone = "Europe/Berlin") {
            launchApp {
                openForm()
                // AC-12: now, as clocks show it where the phone is.
                onNodeWithText("Today, 11:00").assertExists()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                pickDay("December 5, 2026")
                pickTime(hour = 21, minute = 40)
                onNodeWithText("Sat 5 Dec, 21:40").assertExists()

                // The phone moves on while the form is open.
                val save = button(Res.string.bowel_save)
                withPhoneIn("Asia/Tokyo") { save.performClick() }
                shown(Res.string.bowel_all_entries)
            }

            launchApp { koin ->
                val entry = koin.entries().single()
                assertEquals(Instant.parse("2026-12-05T20:40:00Z"), entry.occurredAt)
                assertEquals("Europe/Berlin", entry.timeZoneId)
            }
        }

    @Test
    fun `AC-13 a new date on an edited entry is read in the entry's own zone`() =
        runFlow {
            launchApp { koin -> koin.add(EntryDraft(occurredAt = NOW, rating = rating(8))) }

            launchApp {
                openDetail()
                openEditForm()
                pickDay("December 5, 2026")

                button(Res.string.bowel_save).performClick()
                waitUntilExactlyOneExists(hasText("Sat 5 Dec"), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                // 01:00 in Anchorage, as before.
                assertEquals(Instant.parse("2026-12-05T10:00:00Z"), koin.entries().single().occurredAt)
            }
        }

    @Test
    fun `AC-13 and AC-47 the form calls a day Yesterday by the phone's date`() =
        // There it is 00:00 on 8 Dec, and where the entry was logged it was 01:00 on 7 Dec.
        runFlow(phoneZone = "Pacific/Kiritimati") {
            launchApp { koin -> koin.add(EntryDraft(occurredAt = NOW, rating = rating(8))) }

            launchApp {
                openDetail("Yesterday")
                openEditForm()

                onNode(hasText(", 01:00", substring = true)).assertTextEquals("Yesterday, 01:00")
            }
        }

    @Test
    fun `AC-15 the time is checked against the clock at the tap on save`() =
        runFlow {
            launchApp { koin ->
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                pickTime(hour = 10, minute = 30)
                button(Res.string.bowel_save).performClick()
                shown(Res.string.bowel_time_in_future)
                assertEquals(emptyList(), koin.entries())

                pickTime(hour = 10, minute = 30)
                onNodeWithText(getString(Res.string.bowel_time_in_future)).assertDoesNotExist()
                // Later than the form opened, but not later than now any more.
                clock.time += 1.hours
                button(Res.string.bowel_save).performClick()
                shown(Res.string.bowel_all_entries)
            }

            launchApp { koin -> assertEquals(NOW + 30.minutes, koin.entries().single().occurredAt) }
        }

    @Test
    fun `AC-24 AC-25 and AC-49 saving an edit keeps everything that wasn't changed`() =
        runFlow {
            // 02:30 in Berlin for the second time, after the clocks went back, and some seconds.
            val secondTime = Instant.parse("2026-10-25T01:30:42Z")
            var stored: BowelEntry? = null
            launchApp { koin ->
                val gym = koin.addPlace("Test gym")
                val draft =
                    EntryDraft(
                        occurredAt = secondTime,
                        rating = rating(8),
                        kinds = setOf(EntryKind.EASY, EntryKind.LONG),
                        stoolType = StoolType.BAGUETTE,
                        minutes = Minutes.of(12),
                        place = gym,
                        location = EntryLocation.of(latitude = 41.0, longitude = 2.5, accuracyMeters = 12.0),
                        description = checkNotNull(EntryDescription.of("Test note")),
                    )
                koin.add(draft, TimeZoneContext.System.get("Europe/Berlin"))
                stored = koin.entries().single()
            }
            val before = checkNotNull(stored)

            launchApp {
                openDetail("Sun 25 Oct")
                openEditForm()
                onNodeWithText("Sun 25 Oct, 02:30").assertExists()
                button(Res.string.bowel_kind_easy).assertIsOn()
                button(Res.string.bowel_kind_long).assertIsOn()
                choice("Test gym").assertIsOn()
                onNode(hasSetTextAction()).assertTextContains("Test note")
                clock.time += 1.hours
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()

                button(Res.string.bowel_save).performClick()
                waitUntilExactlyOneExists(hasText("3.5 of 5", substring = true), timeoutMillis = 5_000)
            }

            launchApp { koin ->
                val expected = before.copy(rating = rating(7), updatedAt = NOW + 37.seconds + 1.hours)
                assertEquals(expected, koin.entries().single())
            }
        }

    @Test
    fun `AC-23 a refused update keeps the edit on the form and the stored entry as it was`() =
        runFlow {
            var stored: BowelEntry? = null
            launchApp { koin ->
                koin.add(EntryDraft(occurredAt = NOW, rating = rating(8)))
                stored = koin.entries().single()
            }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE UPDATE ON bowel_entry BEGIN SELECT RAISE(ABORT, 'full'); END",
            )

            launchApp {
                openDetail()
                openEditForm()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performClick()
                onNode(hasSetTextAction()).performScrollTo().performTextInput("Edited note")
                button(Res.string.bowel_save).performClick()

                shown(Res.string.bowel_save_failed)
                shown(Res.string.bowel_form_edit_title)
                onNodeWithText("Roll left: 3.5 of 5").assertExists()
                onNode(hasSetTextAction()).assertTextContains("Edited note")
                button(Res.string.bowel_save).assertIsEnabled()
            }

            launchApp { koin -> assertEquals(stored, koin.entries().single()) }
        }

    @Test
    fun `AC-26 changed notes alone ask before leaving, and kinds picked in another order don't`() =
        runFlow {
            var stored: BowelEntry? = null
            launchApp { koin ->
                val draft =
                    EntryDraft(
                        occurredAt = NOW,
                        rating = rating(8),
                        kinds = setOf(EntryKind.EASY, EntryKind.LONG),
                        description = checkNotNull(EntryDescription.of("Test note")),
                    )
                koin.add(draft)
                stored = koin.entries().single()
            }

            launchApp {
                openDetail()
                openEditForm()
                // The same two kinds again, so nothing differs from what the form opened with.
                tap(Res.string.bowel_kind_easy)
                tap(Res.string.bowel_kind_easy)
                // Back goes by what the screen shows, so the screen has to have caught up with the taps.
                waitForIdle()
                pressBack()
                shown(Res.string.bowel_edit)

                openEditForm()
                onNode(hasSetTextAction()).performScrollTo().performTextInput("More")
                waitForIdle()
                pressBack()
                shown(Res.string.bowel_discard_title)
                onNodeWithText(getString(Res.string.bowel_discard)).performClick()
                shown(Res.string.bowel_edit)

                // A new entry with nothing but notes.
                pressBack()
                shown(Res.string.bowel_all_entries)
                tap(Res.string.bowel_pull)
                shown(Res.string.bowel_rating_none)
                onNode(hasSetTextAction()).performScrollTo().performTextInput("Test draft")
                waitForIdle()
                pressBack()
                shown(Res.string.bowel_discard_title)
            }

            launchApp { koin -> assertEquals(stored, koin.entries().single()) }
        }

    @Test
    fun `AC-19 one place at most is stored, and a second tap takes it away`() =
        runFlow {
            var library: Place.Own? = null
            launchApp { koin ->
                koin.addPlace("Test gym")
                library = koin.addPlace("Test library")
            }

            launchApp {
                openForm()
                waitUntilExactlyOneExists(hasText("Test library"), timeoutMillis = 5_000)
                // Built-in ones first, then the user's own in the order they were added.
                val names = listOf("Home", "Work", "Friend's home", "Test gym", "Test library")
                val places = names.map { name -> choice(name).fetchSemanticsNode().positionInRoot }
                assertEquals(
                    places.sortedWith(compareBy({ position -> position.y }, { position -> position.x })),
                    places,
                )
                choice("Home").performScrollTo().performClick()
                choice("Test library").performScrollTo().performClick()
                choice("Home").assertIsOff()
                choice("Test library").assertIsOn()
                onNodeWithContentDescription(getString(Res.string.bowel_rating_less)).performScrollTo().performClick()
                button(Res.string.bowel_save).performClick()
                shown(Res.string.bowel_all_entries)
            }

            launchApp { koin ->
                assertEquals(library, koin.entries().single().place)
                openDetail()
                openEditForm()
                choice("Test library").assertIsOn().performScrollTo().performClick()
                choice("Test library").assertIsOff()
                button(Res.string.bowel_save).performClick()
                shown(Res.string.bowel_detail_no_tag)
            }

            launchApp { koin -> assertNull(koin.entries().single().place) }
        }

    @Test
    fun `AC-17 and AC-71 a tap on the roll rates it, and of three kinds the two picked last are talked about`() =
        runFlow {
            launchApp {
                openForm()
                onNodeWithContentDescription(getString(Res.string.bowel_detail_rating)).performClick()
                onNodeWithText("Roll left: 5 of 5").assertExists()

                tap(Res.string.bowel_kind_round_two)
                tap(Res.string.bowel_kind_easy)
                tap(Res.string.bowel_kind_hard)
                shown(Res.string.bowel_line_easy_hard)

                tap(Res.string.bowel_kind_hard)
                shown(Res.string.bowel_line_easy_round_two)
            }
        }

    @Test
    fun `AC-50 the form says so and offers no save while the settings or the places can't be read`() =
        runFlow {
            launchApp { koin ->
                // Any change, so that there is a row of settings.
                assertNull(koin.get<BowelSettingsRepository>().change { it.copy(guessMinutes = false) })
                koin.addPlace("Test gym")
            }
            changeDatabase(addon.id, "UPDATE bowel_settings SET payCurrency = 'XXX'")

            launchApp {
                tap(Res.string.bowel_pull)
                shown(Res.string.bowel_load_failed)
                onAllNodesWithText(getString(Res.string.bowel_save)).assertCountEquals(0)
            }
            changeDatabase(addon.id, "UPDATE bowel_settings SET payCurrency = 'EUR'")
            changeDatabase(addon.id, "UPDATE bowel_place SET name = ''")

            launchApp {
                tap(Res.string.bowel_pull)
                shown(Res.string.bowel_load_failed)
                onAllNodesWithText(getString(Res.string.bowel_save)).assertCountEquals(0)
            }
        }

    private fun runFlow(
        phoneZone: String = "UTC",
        test: FlowTest.() -> Unit,
    ) = withPhoneIn(phoneZone) { runAddonFlowTest(addon, clock, test) }

    private suspend fun Koin.add(
        draft: EntryDraft,
        timeZone: TimeZone = elsewhere,
    ) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, timeZone))
    }

    private suspend fun Koin.addPlace(name: String): Place.Own {
        val added = get<PlaceRepository>().add(placeName(name), BUILT_IN_NAMES)
        return assertIs<Outcome.Success<Place.Own>>(added).value
    }

    private suspend fun Koin.entries(): List<BowelEntry> {
        val entries = get<BowelEntryRepository>().entries.first()
        return assertIs<Outcome.Success<List<BowelEntry>>>(entries).value
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(Res.string.bowel_pull)
        shown(Res.string.bowel_rating_none)
    }

    private suspend fun ComposeUiTest.openDetail(date: String = "Today") {
        openList()
        val row = hasText(date) and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        onNode(row).performClick()
    }

    /**
     * Opens the form from the detail screen. The title shows before the entry is read, so this waits for the fields.
     */
    private suspend fun ComposeUiTest.openEditForm() {
        tap(Res.string.bowel_edit)
        shown(Res.string.bowel_form_edit_title)
        waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
    }

    private suspend fun ComposeUiTest.shown(text: StringResource) =
        waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.button(text: StringResource) =
        onNode(hasText(getString(text)) and hasClickAction())

    /** Taps a button or a choice, once it is there. */
    private suspend fun ComposeUiTest.tap(text: StringResource) {
        val button = hasText(getString(text)) and hasClickAction()
        waitUntilExactlyOneExists(button, timeoutMillis = 5_000)
        val node = onNode(button)
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    private fun ComposeUiTest.choice(name: String) = onNode(hasText(name) and hasClickAction())

    private suspend fun ComposeUiTest.pickDay(day: String) {
        tap(Res.string.bowel_date_change)
        waitUntilExactlyOneExists(hasText(day, substring = true), timeoutMillis = 5_000)
        onNode(hasText(day, substring = true)).performClick()
        onNodeWithText(getString(Res.string.bowel_picker_done)).performClick()
    }

    private suspend fun ComposeUiTest.pickTime(
        hour: Int,
        minute: Int,
    ) {
        tap(Res.string.bowel_time_change)
        waitUntilExactlyOneExists(isDialog(), timeoutMillis = 5_000)
        // The two fields of the time, the hours before the minutes.
        val fields = onAllNodes(hasSetTextAction() and hasAnyAncestor(isDialog()))
        fields[0].performTextReplacement(hour.toString())
        fields[1].performTextReplacement(minute.toString())
        onNodeWithText(getString(Res.string.bowel_picker_done)).performClick()
    }

    private suspend fun ComposeUiTest.pull(dp: Int) {
        val label = getString(Res.string.bowel_pull)
        onNodeWithText(label).performTouchInput {
            val start = Offset(centerX, centerY)
            // Plus what the touch needs to count as a drag.
            swipe(start, start + Offset(0f, dp.toFloat() * density + viewConfiguration.touchSlop), 500)
        }
    }
}
