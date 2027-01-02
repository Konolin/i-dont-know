package com.konolin.idontknow.core.testing

import com.konolin.idontknow.core.location.LocationPermissionState
import com.konolin.idontknow.core.location.LocationProvider
import com.konolin.idontknow.core.location.PositionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Duration

/** A made-up position, nowhere that anyone lives. */
public val FAKE_POSITION: PositionResult.Position = PositionResult.Position(12.5, 34.25, accuracyMeters = 8.0)

/** A phone whose location a test sets. Bind it with [module]. */
public class FakeLocationProvider : LocationProvider {
    /** Whether location is on for the whole phone. */
    public var isOn: Boolean = true

    /**
     * What may be read now. [LocationPermissionState.Blocked] stands for a phone that refuses without showing its
     * prompt, which [permissionState] can't tell, as on Android.
     */
    public var permission: LocationPermissionState = LocationPermissionState.CanAsk

    /** What the user answers when the prompt is shown. */
    public var answer: LocationPermissionState = LocationPermissionState.Granted(isPrecise = true)

    /** What the phone finds. Leave it open to keep the phone looking, and complete it when it has found something. */
    public var found: CompletableDeferred<PositionResult> = CompletableDeferred(FAKE_POSITION)

    /** How often the prompt was shown. */
    public var prompts: Int = 0
        private set

    /** How often the phone started to look. */
    public var searches: Int = 0
        private set

    /** How many of those were given up by the app before they ended. */
    public var cancelled: Int = 0
        private set

    /** How often the app's settings were opened. */
    public var settingsOpened: Int = 0
        private set

    /** Binds this as the app's [LocationProvider]. */
    public fun module(): Module = module { single<LocationProvider> { this@FakeLocationProvider } }

    override suspend fun isLocationEnabled(): Boolean = isOn

    override suspend fun permissionState(): LocationPermissionState =
        if (permission == LocationPermissionState.Blocked) LocationPermissionState.CanAsk else permission

    override fun openAppSettings() {
        settingsOpened++
    }

    override suspend fun requestPermission(): LocationPermissionState {
        if (permission == LocationPermissionState.Blocked) return permission
        prompts++
        permission = answer
        return permission
    }

    override suspend fun currentPosition(timeout: Duration): PositionResult {
        searches++
        return try {
            withTimeoutOrNull(timeout) { found.await() } ?: PositionResult.Unavailable
        } catch (cancellation: CancellationException) {
            cancelled++
            throw cancellation
        }
    }
}
