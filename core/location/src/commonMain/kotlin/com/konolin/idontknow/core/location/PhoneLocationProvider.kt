package com.konolin.idontknow.core.location

import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.merge
import kotlin.time.Duration

/** What a platform's location service is asked, and no more, so that the rules around it run in tests. */
internal interface PhoneLocation {
    val isOn: Boolean
    val isPreciseGranted: Boolean
    val isApproximateGranted: Boolean

    /** Whether the phone has [provider] and it is switched on. */
    fun isOn(provider: String): Boolean

    /** What [provider] reports. Ends if it gives up, and stops listening once nothing collects it. */
    fun fixes(provider: String): Flow<Fix>

    /** False where the phone has no such page. */
    fun openAppSettings(): Boolean
}

/** [LocationProvider] on top of a [PhoneLocation], with the app's own prompt. */
internal class PhoneLocationProvider(
    private val phone: PhoneLocation,
    private val launcher: LocationPermissionLauncher,
    private val log: Logger,
) : LocationProvider {
    override suspend fun isLocationEnabled(): Boolean = phone.isOn

    override suspend fun permissionState(): LocationPermissionState =
        if (phone.isPreciseGranted || phone.isApproximateGranted) {
            LocationPermissionState.Granted(phone.isPreciseGranted)
        } else {
            // Whether the system would still ask is only known after asking.
            LocationPermissionState.CanAsk
        }

    override suspend fun requestPermission(): LocationPermissionState = launcher.request()

    override fun openAppSettings() {
        if (!phone.openAppSettings()) log.w { "location: no settings page" }
    }

    override suspend fun currentPosition(timeout: Duration): PositionResult {
        val fixes = providersToAsk(phone::isOn).map(phone::fixes).merge()
        val result = firstValidFix(fixes, timeout)
        // Only whether there is one: a position never gets into the log.
        log.i { "location: ${if (result is PositionResult.Position) "found" else "unavailable"}" }
        return result
    }
}
