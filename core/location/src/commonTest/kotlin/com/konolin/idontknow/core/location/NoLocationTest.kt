package com.konolin.idontknow.core.location

import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.seconds

class NoLocationTest {
    @Test
    fun `a platform without a provider answers that there is no location to be had`() =
        runTest {
            val app = koinApplication { modules(noLocationModule()) }
            val phone = app.koin.get<LocationProvider>()

            assertFalse(phone.isLocationEnabled())
            assertEquals(LocationPermissionState.Blocked, phone.permissionState())
            assertEquals(LocationPermissionState.Blocked, phone.requestPermission())
            assertEquals(PositionResult.Unavailable, phone.currentPosition(30.seconds))
            // There is no settings page to open, and asking for it does no harm.
            phone.openAppSettings()
            app.close()
        }
}
