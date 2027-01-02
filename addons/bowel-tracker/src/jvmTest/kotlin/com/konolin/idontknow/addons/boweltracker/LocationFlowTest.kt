package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_blocked
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_denied
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_finding
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_off
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_rationale
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_remove
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_saved
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_unavailable
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_open_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.core.location.LocationPermissionState
import com.konolin.idontknow.core.location.PositionResult
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FakeLocationProvider
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.databaseNumber
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** The position of an entry, from the form to the database file, with a phone whose location the test sets. */
@OptIn(ExperimentalTestApi::class)
class LocationFlowTest {
    private val addon = BowelTrackerAddon()
    private val phone = FakeLocationProvider()

    @Test
    fun `AC-27 AC-29 AC-30 a position is asked for only on a tap and saved with the entry`() {
        val found = CompletableDeferred<PositionResult>()
        phone.found = found

        runFlow {
            launchApp {
                openForm()
                waitUntilShown(Res.string.bowel_location_rationale)
                assertEquals(0, phone.searches)
                assertEquals(0, phone.prompts)
                assertTapTargetsAreAccessible()

                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_finding)
                assertGone(Res.string.bowel_location_use)
                rate()

                found.complete(PositionResult.Position(12.5, 34.25, accuracyMeters = 8.4))
                waitUntilText(getString(Res.string.bowel_location_saved, 8))
                assertGone(Res.string.bowel_location_use)
                save()
            }

            assertEquals(1, entries("latitude = 12.5 AND longitude = 34.25 AND accuracyMeters = 8.4"))
        }
    }

    @Test
    fun `AC-31 an approximate position is saved with its accuracy`() {
        phone.answer = LocationPermissionState.Granted(isPrecise = false)
        phone.found = CompletableDeferred(PositionResult.Position(12.0, 34.0, accuracyMeters = 2000.0))

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilText(getString(Res.string.bowel_location_saved, 2000))
                rate()
                save()
            }

            assertEquals(1, entries("accuracyMeters = 2000.0"))
        }
    }

    @Test
    fun `AC-32 after a refusal the entry is saved without a position`() {
        phone.answer = LocationPermissionState.CanAsk

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_denied)
                waitUntilShown(Res.string.bowel_location_use)
                rate()
                save()
            }

            assertEquals(0, phone.searches)
            assertEquals(1, entries("latitude IS NULL"))
        }
    }

    @Test
    fun `AC-33 a blocked permission leads to the app's settings`() {
        phone.permission = LocationPermissionState.Blocked

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_blocked)
                assertTapTargetsAreAccessible()
                tap(Res.string.bowel_open_settings)

                assertEquals(1, phone.settingsOpened)
                assertEquals(0, phone.searches)
            }
        }
    }

    @Test
    fun `AC-34 with location off for the phone nothing is asked`() {
        phone.isOn = false

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_off)

                assertEquals(0, phone.prompts)
                assertEquals(0, phone.searches)
            }
        }
    }

    @Test
    fun `AC-35 when no position arrives the button can be tapped again`() {
        phone.found = CompletableDeferred(PositionResult.Unavailable)

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_unavailable)

                phone.found = CompletableDeferred(PositionResult.Position(12.5, 34.25, accuracyMeters = 8.0))
                tap(Res.string.bowel_location_use)
                waitUntilText(getString(Res.string.bowel_location_saved, 8))
                assertGone(Res.string.bowel_location_unavailable)
            }
        }
    }

    @Test
    fun `AC-36 going to the background gives the search up`() {
        phone.found = CompletableDeferred()

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_finding)

                leaveApp()
                waitUntil(timeoutMillis = 5_000) { phone.cancelled == 1 }
                returnToApp()

                waitUntilShown(Res.string.bowel_location_use)
                assertGone(Res.string.bowel_location_finding)
                assertEquals(1, phone.searches)
            }
        }
    }

    @Test
    fun `AC-36 AC-30 back from the background the button finds the position again`() {
        phone.found = CompletableDeferred()

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_finding)
                leaveApp()
                waitUntil(timeoutMillis = 5_000) { phone.cancelled == 1 }
                returnToApp()

                phone.found = CompletableDeferred(PositionResult.Position(12.5, 34.25, accuracyMeters = 8.0))
                tap(Res.string.bowel_location_use)
                waitUntilText(getString(Res.string.bowel_location_saved, 8))
                rate()
                save()
            }

            assertEquals(1, entries("latitude = 12.5 AND longitude = 34.25"))
        }
    }

    @Test
    fun `AC-36 leaving the form gives the search up`() {
        phone.found = CompletableDeferred()

        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_finding)

                pressBack()
                waitUntilShown(Res.string.bowel_pull)
                waitUntil(timeoutMillis = 5_000) { phone.cancelled == 1 }
            }
        }
    }

    @Test
    fun `AC-36 saving while the phone is looking saves the entry without a position`() {
        val found = CompletableDeferred<PositionResult>()
        phone.found = found

        runFlow {
            launchApp {
                openForm()
                rate()
                tap(Res.string.bowel_location_use)
                waitUntilShown(Res.string.bowel_location_finding)
                save()
                waitUntil(timeoutMillis = 5_000) { phone.cancelled == 1 }
            }

            assertEquals(1, entries("latitude IS NULL"))
        }
    }

    @Test
    fun `AC-37 AC-38 a removed position is not saved`() =
        runFlow {
            launchApp {
                openForm()
                rate()
                tap(Res.string.bowel_location_use)
                waitUntilText(getString(Res.string.bowel_location_saved, 8))
                assertTapTargetsAreAccessible()
                tap(Res.string.bowel_location_remove)
                waitUntilShown(Res.string.bowel_location_use)
                save()
            }

            assertEquals(1, entries("latitude IS NULL AND longitude IS NULL AND accuracyMeters IS NULL"))
        }

    @Test
    fun `AC-26 an attached position is a change that leaving asks about`() =
        runFlow {
            launchApp {
                openForm()
                tap(Res.string.bowel_location_use)
                waitUntilText(getString(Res.string.bowel_location_saved, 8))

                pressBack()
                waitUntilShown(Res.string.bowel_discard_title)
                tap(Res.string.bowel_discard)
                waitUntilShown(Res.string.bowel_pull)
            }

            launchApp {
                openList()
                waitUntilShown(Res.string.bowel_list_empty)
            }
        }

    @Test
    fun `AC-48 editing keeps the position until it is removed`() =
        runFlow {
            launchApp { koin -> koin.add(EntryLocation.of(12.5, 34.25, 8.0)) }

            launchApp {
                openEdit()
                waitUntilText(getString(Res.string.bowel_location_saved, 8))
                assertGone(Res.string.bowel_location_use)
                rate()
                save()
            }
            assertEquals(1, entries("latitude = 12.5"))

            launchApp {
                openEdit()
                tap(Res.string.bowel_location_remove)
                assertGone(Res.string.bowel_location_remove)
                assertGone(Res.string.bowel_location_use)
                save()
            }
            assertEquals(1, entries("latitude IS NULL"))
            assertEquals(0, phone.searches)
        }

    @Test
    fun `AC-48 editing an entry without a position offers none`() =
        runFlow {
            launchApp { koin -> koin.add(location = null) }

            launchApp {
                openEdit()
                assertGone(Res.string.bowel_location_use)
                assertGone(Res.string.bowel_location_rationale)
                assertGone(Res.string.bowel_location_remove)
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") {
            runAddonFlowTest(addon, FakeClock(NOW), extra = listOf(phone.module()), test = test)
        }

    private fun FlowTest.entries(where: String) =
        databaseNumber(addon.id, "SELECT COUNT(*) FROM bowel_entry WHERE $where")

    private suspend fun Koin.add(location: EntryLocation?) {
        val draft = EntryDraft(occurredAt = NOW, rating = Rating.FULL, location = location)
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, TimeZone.UTC))
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(Res.string.bowel_pull)
        waitUntilShown(Res.string.bowel_location_use)
    }

    private suspend fun ComposeUiTest.openEdit() {
        openList()
        val row = hasText("Today") and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        onNode(row).performClick()
        waitUntilShown(Res.string.bowel_detail_rating)
        tap(Res.string.bowel_edit)
        waitUntilShown(Res.string.bowel_save)
    }

    private suspend fun ComposeUiTest.rate() {
        val more = hasContentDescription(getString(Res.string.bowel_rating_more))
        onNode(more).performScrollTo().performClick()
        waitForIdle()
    }

    private suspend fun ComposeUiTest.save() {
        tap(Res.string.bowel_save)
        waitUntilDoesNotExist(hasText(getString(Res.string.bowel_save)), timeoutMillis = 5_000)
    }

    /** Taps the button with this text, scrolling to it where the form scrolls. */
    private suspend fun ComposeUiTest.tap(text: StringResource) {
        val button = hasText(getString(text)) and hasClickAction()
        waitUntilExactlyOneExists(button, timeoutMillis = 5_000)
        val node = onNode(button)
        // The save button and the dialog's buttons don't scroll.
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    private suspend fun ComposeUiTest.waitUntilShown(text: StringResource) = waitUntilText(getString(text))

    private fun ComposeUiTest.waitUntilText(text: String) =
        waitUntilExactlyOneExists(hasText(text), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.assertGone(text: StringResource) =
        onNodeWithText(getString(text)).assertDoesNotExist()
}
