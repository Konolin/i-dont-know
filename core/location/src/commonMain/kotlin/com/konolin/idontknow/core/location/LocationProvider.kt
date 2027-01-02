package com.konolin.idontknow.core.location

import kotlin.time.Duration

/**
 * The phone's position, once, while the app is on screen (ADR-0018). Ask only after the user has tapped for it, and log
 * nothing of what comes back.
 */
public interface LocationProvider {
    /** Whether location is switched on for the whole phone. Ask this first. */
    public suspend fun isLocationEnabled(): Boolean

    /** What may be asked for without showing anything. */
    public suspend fun permissionState(): LocationPermissionState

    /** Opens the phone's settings page of this app, where a blocked permission can be allowed again. */
    public fun openAppSettings()

    /**
     * Shows the system's prompt where it still shows one, and answers with what came of it. Call it on the main thread.
     */
    public suspend fun requestPermission(): LocationPermissionState

    /**
     * Looks for the position for at most [timeout]. Cancel the call to stop looking, which every screen does when it is
     * left. Only for a granted permission.
     */
    public suspend fun currentPosition(timeout: Duration): PositionResult
}

/** Whether the app may read the position. */
public sealed interface LocationPermissionState {
    /** It may: exactly if [isPrecise], and otherwise only roughly. */
    public data class Granted(
        val isPrecise: Boolean,
    ) : LocationPermissionState

    /** Asking may bring up the system's prompt. */
    public data object CanAsk : LocationPermissionState

    /** The system refuses without asking. Only its settings for the app can change that. */
    public data object Blocked : LocationPermissionState
}

/** What came of looking for the position. */
public sealed interface PositionResult {
    /** Where the phone is, [accuracyMeters] around the point. The accuracy is more than zero. */
    public data class Position(
        /** Degrees north of the equator, from -90 to 90. */
        val latitude: Double,
        /** Degrees east of Greenwich, from -180 to 180. */
        val longitude: Double,
        /** How far from the point the phone may be. */
        val accuracyMeters: Double,
    ) : PositionResult {
        /** Says nothing of where: a position never gets into a log. */
        override fun toString(): String = "Position(hidden)"
    }

    /** No position with an accuracy arrived in time, or the phone said that there is none. */
    public data object Unavailable : PositionResult
}
