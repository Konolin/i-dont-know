package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_before
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_paid
import com.konolin.idontknow.addons.boweltracker.resources.bowel_currency_other
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_new
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_calendar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_none
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days

/**
 * Every screen, dialog and picker of the addon, with entries and an own place: what can be tapped has a label and 48 dp
 * of its own, and no text loses lines or has a word broken in two.
 */
private const val PLACE = "Test gym"

@OptIn(ExperimentalTestApi::class)
class AccessibilityFlowTest {
    private val addon = BowelTrackerAddon()

    /** The phone's back button, of the app that is running. */
    private lateinit var back: () -> Unit

    @Test
    fun `AC-46 every screen has labels and room to tap`() = verifyEveryScreen(fontScale = 1f)

    @Test
    fun `AC-46 and AC-60 every screen keeps them with large text`() = verifyEveryScreen(fontScale = 2f)

    private fun verifyEveryScreen(fontScale: Float) =
        withPhoneIn("UTC") {
            runAddonFlowTest(addon, FakeClock(NOW), fontScale = fontScale) {
                launchApp { koin -> koin.seed() }

                launchApp {
                    back = ::pressBack
                    theRoom()
                    anEntry()
                    theSettings()
                    theStats()
                    theCollections()
                    aNewEntry()
                }
            }
        }

    /** The room, which the app opens on. */
    private suspend fun ComposeUiTest.theRoom() {
        waitFor(button(Res.string.bowel_pull))
        waitFor(hasText(getString(Res.string.bowel_duck_classic_hello)))
        assertScreenIsAccessible()
        // What the duck says covers nothing of the mirror.
        val words = onNode(hasText(getString(Res.string.bowel_duck_classic_hello))).fetchSemanticsNode()
        val mirror = onNode(button(Res.string.bowel_stats)).fetchSemanticsNode()
        assertFalse(words.boundsInRoot.overlaps(mirror.boundsInRoot), "The bubble is over the mirror")
    }

    /** The list, one entry, its question before a delete, and its form with the pickers. */
    private suspend fun ComposeUiTest.anEntry() {
        open(button(Res.string.bowel_all_entries))
        waitFor(heading(Res.string.bowel_all_entries))
        assertScreenIsAccessible()

        open(hasText("Yesterday") and hasClickAction())
        waitFor(hasText(getString(Res.string.bowel_detail_rating)))
        assertScreenIsAccessible()

        open(button(Res.string.bowel_delete))
        dialog(close = button(Res.string.bowel_cancel))

        open(button(Res.string.bowel_edit))
        waitFor(heading(Res.string.bowel_form_edit_title))
        assertScreenIsAccessible()
        open(button(Res.string.bowel_date_change))
        dialog(close = button(Res.string.bowel_cancel))
        open(button(Res.string.bowel_time_change))
        dialog(close = button(Res.string.bowel_cancel))
        open(hasContentDescription(getString(Res.string.bowel_rating_more)))
        back()
        // The question before the change is thrown away.
        dialog(close = button(Res.string.bowel_discard))
        back()
        back()
    }

    /** The settings with their two dialogs and the one of a place. */
    private suspend fun ComposeUiTest.theSettings() {
        open(hasContentDescription(getString(Res.string.bowel_settings)) and hasClickAction())
        waitFor(heading(Res.string.bowel_settings))
        waitFor(button(Res.string.bowel_currency_other))
        assertScreenIsAccessible()
        open(button(Res.string.bowel_currency_other))
        dialog(close = button(Res.string.bowel_cancel))
        open(hasContentDescription("Edit $PLACE"))
        waitFor(isDialog())
        assertScreenIsAccessible()
        open(button(Res.string.bowel_place_delete))
        waitFor(hasText("Delete $PLACE?"))
        dialog(close = button(Res.string.bowel_cancel))
        back()
    }

    /** Each tab of the stats with what it loads. */
    private suspend fun ComposeUiTest.theStats() {
        open(button(Res.string.bowel_stats))
        listOf(
            Res.string.bowel_stats_calendar to
                hasContentDescription(getString(Res.string.bowel_calendar_before)),
            Res.string.bowel_stats_company to hasText(getString(Res.string.bowel_company_paid)),
            Res.string.bowel_stats_tiers to hasText(getString(Res.string.bowel_tier_empty)),
        ).forEach { (tab, content) ->
            open(statsTab(tab))
            waitUntilAtLeastOneExists(content, timeoutMillis = 5_000)
            assertScreenIsAccessible()
        }
        back()
    }

    /** The cabinet and the bath. */
    private suspend fun ComposeUiTest.theCollections() {
        open(button(Res.string.bowel_trophies))
        waitFor(heading(Res.string.bowel_trophies))
        assertScreenIsAccessible()
        back()

        open(hasContentDescription("Ducks") and hasClickAction())
        waitFor(hasText("From your entries"))
        assertScreenIsAccessible()
        back()
    }

    /** The form for a new entry, and what a first full roll brings. */
    private suspend fun ComposeUiTest.aNewEntry() {
        open(button(Res.string.bowel_pull))
        waitFor(heading(Res.string.bowel_form_add_title))
        assertScreenIsAccessible()
        open(button(Res.string.bowel_place_new))
        dialog(close = button(Res.string.bowel_cancel))
        open(hasText(getString(Res.string.bowel_type_none), substring = true) and hasClickAction())
        waitFor(hasText("Baguette", substring = true))
        assertScreenIsAccessible()
        back()
        open(hasContentDescription(getString(Res.string.bowel_rating_more)))
        waitForIdle()
        open(button(Res.string.bowel_save))
        waitFor(button(Res.string.bowel_found_done))
        assertScreenIsAccessible()
    }

    /** Entries at work with pay and minutes, so that every tab of the stats has something on it. */
    private suspend fun Koin.seed() {
        val pay = PaySettings(checkNotNull(PayAmount.ofHundredths(2000)), Currency.EUR, PayPeriod.HOUR)
        assertNull(get<BowelSettingsRepository>().change { it.copy(pay = pay) })
        val own = get<PlaceRepository>().add(checkNotNull(PlaceName.of(PLACE)), emptyList())
        assertIs<Outcome.Success<Place.Own>>(own)
        (1..3).forEach { day ->
            val draft = entry(back = day.days, halves = 6, minutes = 10, kinds = setOf(EntryKind.EASY))
            add(draft.copy(place = Place.BuiltIn(PlaceTag.WORK)))
        }
    }

    /** Checks the dialog that has just been opened, and closes it with [close]. */
    private fun ComposeUiTest.dialog(close: SemanticsMatcher) {
        waitFor(isDialog())
        assertScreenIsAccessible()
        onNode(close and hasAnyAncestor(isDialog())).performClick()
        waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
    }

    /** Labels and room to tap (AC-46), and every text with its lines and its words whole (AC-60). */
    private fun ComposeUiTest.assertScreenIsAccessible() {
        assertTapTargetsAreAccessible()
        assertTextsAreWhole()
    }

    private suspend fun button(label: StringResource) = hasText(getString(label)) and hasClickAction()

    private suspend fun heading(title: StringResource) = hasText(getString(title)) and isHeading()

    private fun ComposeUiTest.waitFor(matcher: SemanticsMatcher) =
        waitUntilExactlyOneExists(matcher, timeoutMillis = 5_000)

    /** Taps what [matcher] finds, scrolled to first where the screen scrolls. */
    private fun ComposeUiTest.open(matcher: SemanticsMatcher) {
        waitFor(matcher)
        if (onAllNodes(matcher and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()) {
            onNode(matcher).performScrollTo()
        }
        onNode(matcher).performClick()
        waitForIdle()
    }
}
