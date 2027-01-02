package com.konolin.idontknow.addons.boweltracker.ui.form

import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.core.location.LocationPermissionState
import com.konolin.idontknow.core.testing.FakeLocationProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * What the screen can't be driven to on the computer: the system's own button of Android 17, which asks by itself, and
 * a prompt that the app goes to the background under.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LocationSearchTest {
    private val phone = FakeLocationProvider()
    private var found: EntryLocation? = null

    private fun TestScope.search() = LocationSearch(phone, backgroundScope) { found = it }

    @Test
    fun `AC-30 a precise answer of the system's button attaches the position`() =
        runTest {
            val search = search()

            search.answered(isPrecise = true)
            testScheduler.runCurrent()

            assertEquals(EntryLocation.of(12.5, 34.25, 8.0), found)
            assertEquals(Locating.IDLE, search.state.value)
        }

    @Test
    fun `AC-31 a rough permission from the system's button is enough`() =
        runTest {
            phone.permission = LocationPermissionState.Granted(isPrecise = false)

            search().answered(isPrecise = false)
            testScheduler.runCurrent()

            assertEquals(EntryLocation.of(12.5, 34.25, 8.0), found)
        }

    @Test
    fun `AC-32 a refusal of the system's button is said`() =
        runTest {
            val search = search()

            search.answered(isPrecise = false)
            testScheduler.runCurrent()

            assertEquals(Locating.DENIED, search.state.value)
            assertEquals(0, phone.searches)
            assertNull(found)
        }

    @Test
    fun `AC-34 with location off the answer of the system's button leads nowhere`() =
        runTest {
            phone.isOn = false
            val search = search()

            search.answered(isPrecise = true)
            testScheduler.runCurrent()

            assertEquals(Locating.OFF, search.state.value)
            assertEquals(0, phone.searches)
        }

    @Test
    fun `AC-28 a permission that is already there is not asked for again`() =
        runTest {
            phone.permission = LocationPermissionState.Granted(isPrecise = true)

            search().ask()
            testScheduler.runCurrent()

            assertEquals(0, phone.prompts)
            assertEquals(1, phone.searches)
        }

    @Test
    fun `AC-30 a second tap before the first is answered asks for one position only`() =
        runTest {
            val search = search()

            search.ask()
            search.ask()
            testScheduler.runCurrent()

            assertEquals(1, phone.prompts)
            assertEquals(1, phone.searches)
        }

    @Test
    fun `AC-38 a permission that arrives in the background is used once the app is back`() =
        runTest {
            val search = search()

            search.hide()
            testScheduler.advanceTimeBy(1_000)
            search.ask()
            testScheduler.runCurrent()

            assertEquals(1, phone.prompts)
            assertEquals(0, phone.searches)
            assertNull(found)

            search.show()
            testScheduler.runCurrent()

            assertEquals(1, phone.searches)
            assertEquals(EntryLocation.of(12.5, 34.25, 8.0), found)
        }

    @Test
    fun `AC-35 the phone gets thirty seconds`() =
        runTest {
            phone.found = CompletableDeferred()
            val search = search()

            search.ask()
            testScheduler.advanceTimeBy(29_999)
            assertEquals(Locating.FINDING, search.state.value)
            testScheduler.advanceTimeBy(2)

            assertEquals(Locating.UNAVAILABLE, search.state.value)
        }

    @Test
    fun `AC-36 a screen that starts again at once keeps the search`() =
        runTest {
            phone.found = CompletableDeferred()
            val search = search()
            search.ask()
            testScheduler.runCurrent()

            search.hide()
            testScheduler.advanceTimeBy(100)
            search.show()
            testScheduler.advanceTimeBy(1_000)

            assertEquals(Locating.FINDING, search.state.value)
            assertEquals(0, phone.cancelled)
        }
}
