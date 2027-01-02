package com.konolin.idontknow.core.location

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.StaticConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneLocationProviderTest {
    private val phone = Phone()
    private val logged = mutableListOf<String>()
    private val writer =
        object : LogWriter() {
            override fun log(
                severity: Severity,
                message: String,
                tag: String,
                throwable: Throwable?,
            ) {
                logged += message
            }
        }
    private val provider =
        PhoneLocationProvider(
            phone,
            { LocationPermissionState.Blocked },
            Logger(StaticConfig(logWriterList = listOf(writer))),
        )

    private class Phone : PhoneLocation {
        override var isOn = true
        override var isPreciseGranted = false
        override var isApproximateGranted = false
        var on = setOf("fused", "network", "gps")
        var reports: Map<String, Fix> = emptyMap()
        val asked = mutableListOf<String>()

        /** Providers that are on and never report, and how many of them are still listened to. */
        var isSilent = false
        var listening = 0

        var settingsOpened = 0

        var hasSettings = true

        override fun openAppSettings(): Boolean {
            settingsOpened++
            return hasSettings
        }

        override fun isOn(provider: String) = provider in on

        override fun fixes(provider: String): Flow<Fix> {
            asked += provider
            if (isSilent) {
                return flow<Fix> {
                    listening++
                    awaitCancellation()
                }.onCompletion { listening-- }
            }
            return reports[provider]?.let { flowOf(it) } ?: emptyFlow()
        }
    }

    @Test
    fun `AC-34 location off for the whole phone is said`() =
        runTest {
            assertEquals(true, provider.isLocationEnabled())
            phone.isOn = false
            assertEquals(false, provider.isLocationEnabled())
        }

    @Test
    fun `AC-31 what may be read follows from the granted permissions`() =
        runTest {
            assertEquals(LocationPermissionState.CanAsk, provider.permissionState())
            phone.isApproximateGranted = true
            assertEquals(LocationPermissionState.Granted(isPrecise = false), provider.permissionState())
            phone.isPreciseGranted = true
            assertEquals(LocationPermissionState.Granted(isPrecise = true), provider.permissionState())
        }

    @Test
    fun `AC-33 the app's settings are opened on the phone`() {
        provider.openAppSettings()

        assertEquals(1, phone.settingsOpened)
        assertEquals(emptyList(), logged)
    }

    @Test
    fun `a phone without the settings page is only logged`() {
        phone.hasSettings = false

        provider.openAppSettings()

        assertEquals(listOf("location: no settings page"), logged)
    }

    @Test
    fun `asking goes through the app's prompt`() =
        runTest {
            assertEquals(LocationPermissionState.Blocked, provider.requestPermission())
        }

    @Test
    fun `AC-38 a found position comes from the providers that are on and only its finding is logged`() =
        runTest {
            phone.on = setOf("network", "gps")
            phone.reports = mapOf("gps" to Fix(12.5, 34.25, 8.0))

            val result = provider.currentPosition(30.seconds)

            assertEquals(PositionResult.Position(12.5, 34.25, 8.0), result)
            assertEquals(listOf("network", "gps"), phone.asked)
            assertEquals(listOf("location: found"), logged)
        }

    @Test
    fun `AC-35 with no provider on there is no position`() =
        runTest {
            phone.on = emptySet()

            assertEquals(PositionResult.Unavailable, provider.currentPosition(30.seconds))
            assertEquals(listOf("location: unavailable"), logged)
        }

    @Test
    fun `AC-35 the search lasts as long as the caller says and then lets every provider go`() =
        runTest {
            phone.on = setOf("network", "gps")
            phone.isSilent = true

            assertEquals(PositionResult.Unavailable, provider.currentPosition(5.seconds))
            assertEquals(5_000, currentTime)
            assertEquals(listOf("network", "gps"), phone.asked)
            assertEquals(0, phone.listening)
        }
}
