package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.BowelTrackerAddon
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_king_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_remove
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_new
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.core.security.DecryptResult
import com.konolin.idontknow.core.security.ExportCipher
import com.konolin.idontknow.core.security.Passphrase
import com.konolin.idontknow.core.storage.DialogFileSaver
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FakeLocationProvider
import com.konolin.idontknow.core.testing.FakePickedPlace
import com.konolin.idontknow.core.testing.FakeSaveDialog
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.export_done
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_today
import com.konolin.idontknow.resources.remove_delete
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant
import com.konolin.idontknow.addons.boweltracker.resources.Res as BowelRes

/** Logs two entries in the app as it ships, takes them out with the export and removes the addon with its data. */
@OptIn(ExperimentalTestApi::class)
class BowelTrackerFlowTest {
    private val bowel = BowelTrackerAddon()
    private val dialog = FakeSaveDialog()
    private val clock = FakeClock(Instant.parse("2026-12-07T10:00:00Z"))

    @Test
    fun `AC-42 AC-43 and AC-69 what was logged leaves in the export and only there`() =
        runShellTest(bowel, clock = clock, location = FakeLocationProvider().module()) {
            val target = root / "picked"
            launchApp { koin ->
                koin.addToHouse(bowel)
                koin.payPerHour()
                tap(bowel.displayName)
                logEverything()
                logAtANewPlace()
                chooseKing()
            }

            launchApp { koin ->
                // AC-69: nothing of what was logged is on Home, on Today or on the way to the export.
                assertNothingLogged()
                openTab(Res.string.nav_today)
                assertNothingLogged()
                koin.get<DialogFileSaver>().attach(dialog)
                openExport()
                assertNothingLogged()
                tap(bowel.displayName)
                assertNothingLogged(waitFor = hasSetTextAction())
                type(PASSPHRASE_15, repeated = PASSPHRASE_15)
                continueButton().performClick()
                waitUntil(timeoutMillis = 5_000) { dialog.openWith != null }
                dialog.pick(koin.get(), FakePickedPlace(target))
                waitUntilShown(Res.string.export_done)
                assertNothingLogged(waitFor = hasText(getString(Res.string.export_done)))

                val saved = FileSystem.SYSTEM.read(target) { readByteArray() }
                val opened = koin.get<ExportCipher>().decrypt(saved, assertNotNull(Passphrase.of(PASSPHRASE_15)))
                val json = assertIs<DecryptResult.Success>(opened).json.decodeToString()
                mapOf(
                    "ratingHalfPoints" to "10",
                    "kinds" to "[\"EASY\"]",
                    "stoolType" to "3",
                    "tag" to "\"WORK\"",
                    "description" to "\"Test note\"",
                    "name" to "\"Test gym\"",
                    "duck" to "\"KING\"",
                    "payAmountHundredths" to "2000",
                    "payCurrency" to "\"EUR\"",
                ).forEach { (key, value) -> assertContains(json, "\"$key\":$value") }
                // The position that was asked for on the first entry.
                assertContains(json, "\"latitude\":12.5")
                assertContains(json, "\"longitude\":34.25")
                // Both entries have their minutes.
                assertFalse("\"minutes\":null" in json.substringAfter("\"entries\""))
            }

            launchApp {
                openTab(Res.string.nav_addons)
                tap(Res.string.addons_remove)
                tap(Res.string.remove_delete)
                waitUntilShown(Res.string.addons_add)
                tap(Res.string.addons_add)
                waitUntilShown(Res.string.addons_added)
                openTab(Res.string.nav_home)
                tap(bowel.displayName)
                waitUntilShown(BowelRes.string.bowel_list_empty)
                tap(BowelRes.string.bowel_all_entries)
                waitUntilShown(BowelRes.string.bowel_list_empty)
            }
        }

    private suspend fun Koin.payPerHour() {
        val pay = PaySettings(checkNotNull(PayAmount.ofHundredths(2000)), Currency.EUR, PayPeriod.HOUR)
        assertNull(get<BowelSettingsRepository>().change { it.copy(pay = pay) })
    }

    /** From the room: an entry rated 5 at Work with every field the form has. */
    private suspend fun ComposeUiTest.logEverything() {
        openForm()
        press(BowelRes.string.bowel_rating_more)
        onNode(hasText("Easy") and hasClickAction()).performScrollTo().performClick()
        val work = hasText("Work") and isToggleable()
        onNode(work).performScrollTo().performClick()
        onNode(work).assertIsOn()
        onNode(hasText("What came out", substring = true) and hasClickAction()).performScrollTo().performClick()
        waitUntilExactlyOneExists(hasText("Baguette", substring = true), timeoutMillis = 5_000)
        onNode(hasText("Baguette", substring = true) and hasClickAction()).performClick()
        press(BowelRes.string.bowel_sat_more)
        onNodeWithText(getString(BowelRes.string.bowel_location_use)).performScrollTo().performClick()
        val remove = hasText(getString(BowelRes.string.bowel_location_remove))
        waitUntilExactlyOneExists(remove, timeoutMillis = 5_000)
        onNode(hasSetTextAction()).performScrollTo().performTextInput("Test note")
        save()
    }

    /** From the room: an entry at a place that is added on the form. */
    private suspend fun ComposeUiTest.logAtANewPlace() {
        openForm()
        press(BowelRes.string.bowel_rating_more)
        press(BowelRes.string.bowel_sat_more)
        onNodeWithText(getString(BowelRes.string.bowel_place_new)).performScrollTo().performClick()
        waitUntilExactlyOneExists(isDialog(), timeoutMillis = 5_000)
        onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextInput("Test gym")
        tap(BowelRes.string.bowel_place_save)
        waitUntilDoesNotExist(isDialog(), timeoutMillis = 5_000)
        save()
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(BowelRes.string.bowel_pull)
        val more = hasContentDescription(getString(BowelRes.string.bowel_rating_more))
        waitUntilExactlyOneExists(more, timeoutMillis = 5_000)
    }

    private suspend fun ComposeUiTest.press(label: StringResource) {
        onNodeWithContentDescription(getString(label)).performScrollTo().performClick()
        waitForIdle()
    }

    /** Saves and leaves what the entry brought, if it brought something, for the room. */
    private suspend fun ComposeUiTest.save() {
        tap(BowelRes.string.bowel_save)
        waitUntilDoesNotExist(hasText(getString(BowelRes.string.bowel_save)), timeoutMillis = 5_000)
        val done = hasText(getString(BowelRes.string.bowel_found_done))
        val room = hasText(getString(BowelRes.string.bowel_pull))
        waitUntil(timeoutMillis = 5_000) {
            onAllNodes(done).fetchSemanticsNodes().isNotEmpty() || onAllNodes(room).fetchSemanticsNodes().isNotEmpty()
        }
        if (onAllNodes(done).fetchSemanticsNodes().isNotEmpty()) tap(BowelRes.string.bowel_found_done)
        waitUntilShown(BowelRes.string.bowel_pull)
    }

    /** King came with the first entry, which was rated 5. */
    private suspend fun ComposeUiTest.chooseKing() {
        onNode(hasContentDescription("Ducks") and hasClickAction()).performClick()
        val king = hasContentDescription("King") and hasClickAction()
        waitUntilExactlyOneExists(king, timeoutMillis = 5_000)
        onNode(king).performScrollTo().performClick()
        onNode(hasText(getString(BowelRes.string.bowel_duck_use)) and hasClickAction()).performScrollTo().performClick()
        waitUntilExactlyOneExists(hasText("On the toilet now"), timeoutMillis = 5_000)
        onNodeWithContentDescription("Back").performClick()
        waitUntilShown(BowelRes.string.bowel_duck_king_hello)
    }

    /** Waits for the screen, then checks it for what only the addon's own screens show (AC-69). */
    private suspend fun ComposeUiTest.assertNothingLogged(waitFor: SemanticsMatcher? = null) {
        waitUntilAtLeastOneExists(waitFor ?: hasText(getString(bowel.displayName)), timeoutMillis = 5_000)
        listOf(
            "Easy",
            "Occupied",
            "my throne",
            "Work",
            "Baguette",
            "Sat for",
            "Test note",
            "Test gym",
            "King",
            "Ghost wipe",
            "EUR",
            "€",
        ).forEach {
            onNode(hasText(it, substring = true)).assertDoesNotExist()
            onNode(hasContentDescription(it, substring = true)).assertDoesNotExist()
        }
    }
}
