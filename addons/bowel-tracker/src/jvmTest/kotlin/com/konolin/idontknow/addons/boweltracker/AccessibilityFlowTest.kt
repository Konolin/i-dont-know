package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.text.TextLayoutResult
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_add_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_calendar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days

/**
 * Every screen of the addon, with entries on it: what can be tapped has a label and 48 dp of its own. The dialogs and
 * the type picker are checked where they are tested.
 */
@OptIn(ExperimentalTestApi::class)
class AccessibilityFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-46 every screen has labels and room to tap`() = verifyEveryScreen(fontScale = 1f)

    @Test
    fun `AC-46 and AC-60 every screen keeps them with large text`() = verifyEveryScreen(fontScale = 2f)

    private fun verifyEveryScreen(fontScale: Float) =
        withPhoneIn("UTC") {
            runAddonFlowTest(addon, FakeClock(NOW), fontScale = fontScale) {
                launchApp { koin -> koin.seed() }

                launchApp {
                    // The room.
                    waitFor(button(Res.string.bowel_pull))
                    assertScreenIsAccessible()
                    // What the duck says covers nothing of the mirror.
                    val words = onNode(hasText(getString(Res.string.bowel_duck_classic_hello))).fetchSemanticsNode()
                    val mirror = onNode(button(Res.string.bowel_stats)).fetchSemanticsNode()
                    assertFalse(words.boundsInRoot.overlaps(mirror.boundsInRoot), "The bubble is over the mirror")

                    open(button(Res.string.bowel_all_entries))
                    waitFor(heading(Res.string.bowel_all_entries))
                    assertScreenIsAccessible()

                    open(hasText("Yesterday") and hasClickAction())
                    waitFor(hasText(getString(Res.string.bowel_detail_rating)))
                    assertScreenIsAccessible()

                    open(button(Res.string.bowel_edit))
                    waitFor(heading(Res.string.bowel_form_edit_title))
                    assertScreenIsAccessible()
                    pressBack()
                    pressBack()
                    pressBack()

                    open(hasContentDescription(getString(Res.string.bowel_settings)) and hasClickAction())
                    waitFor(heading(Res.string.bowel_settings))
                    assertScreenIsAccessible()
                    pressBack()

                    open(button(Res.string.bowel_stats))
                    listOf(
                        Res.string.bowel_stats_calendar,
                        Res.string.bowel_stats_company,
                        Res.string.bowel_stats_tiers,
                    ).forEach { tab ->
                        waitFor(statsTab(tab))
                        open(statsTab(tab))
                        waitForIdle()
                        assertScreenIsAccessible()
                    }
                    pressBack()

                    open(button(Res.string.bowel_trophies))
                    waitFor(heading(Res.string.bowel_trophies))
                    assertScreenIsAccessible()
                    pressBack()

                    open(hasContentDescription("Ducks") and hasClickAction())
                    waitFor(hasText("From your entries"))
                    assertScreenIsAccessible()
                    pressBack()

                    // The form for a new entry, and what a first full roll brings.
                    open(button(Res.string.bowel_pull))
                    waitFor(heading(Res.string.bowel_form_add_title))
                    assertScreenIsAccessible()
                    open(hasContentDescription(getString(Res.string.bowel_rating_more)))
                    waitForIdle()
                    open(button(Res.string.bowel_save))
                    waitFor(button(Res.string.bowel_found_done))
                    assertScreenIsAccessible()
                }
            }
        }

    /** Entries at work with pay and minutes, so that every tab of the stats has something on it. */
    private suspend fun Koin.seed() {
        val pay = PaySettings(checkNotNull(PayAmount.ofHundredths(2000)), Currency.EUR, PayPeriod.HOUR)
        assertNull(get<BowelSettingsRepository>().change { it.copy(pay = pay) })
        (1..3).forEach { day ->
            val draft = entry(back = day.days, halves = 6, minutes = 10, kinds = setOf(EntryKind.EASY))
            add(draft.copy(place = Place.BuiltIn(PlaceTag.WORK)))
        }
    }

    /** Labels and room to tap (AC-46), and no text cut short by the box it is in (AC-60). */
    private fun ComposeUiTest.assertScreenIsAccessible() {
        assertTapTargetsAreAccessible()
        val texts = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
        val nodes = onAllNodes(texts, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(nodes.isNotEmpty(), "Nothing on this screen has a text")
        runOnIdle {
            nodes.forEach { node ->
                val layouts = mutableListOf<TextLayoutResult>()
                node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
                layouts.forEach { assertFalse(isCut(it), "'${it.layoutInput.text}' is cut off") }
            }
        }
    }

    /**
     * Whether text is left out. Only lines are looked at: the sizes in the layout that a plain text reports are not
     * the ones it is drawn with.
     */
    private fun isCut(text: TextLayoutResult): Boolean =
        text.multiParagraph.didExceedMaxLines || (0 until text.lineCount).any { text.isLineEllipsized(it) }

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
