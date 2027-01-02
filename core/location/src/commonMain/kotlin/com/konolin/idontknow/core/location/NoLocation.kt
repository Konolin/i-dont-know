package com.konolin.idontknow.core.location

import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Duration

/** A phone whose location the app can't read, as on a platform that has no provider yet (iOS, DEC-0014). */
public fun noLocationModule(): Module = module { single<LocationProvider> { NoLocationProvider } }

private object NoLocationProvider : LocationProvider {
    override suspend fun isLocationEnabled(): Boolean = false

    override suspend fun permissionState(): LocationPermissionState = LocationPermissionState.Blocked

    override fun openAppSettings(): Unit = Unit

    override suspend fun requestPermission(): LocationPermissionState = LocationPermissionState.Blocked

    override suspend fun currentPosition(timeout: Duration): PositionResult = PositionResult.Unavailable
}
