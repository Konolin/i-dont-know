package com.konolin.idontknow.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.provider.Settings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android's location, from `LocationManager` and not from Google Play services (ADR-0018). The app's activity attaches
 * its prompt to the [ScreenPermissionLauncher] that this module binds.
 */
public fun androidLocationModule(context: Context): Module =
    module {
        single { ScreenPermissionLauncher() }
        single<LocationPermissionLauncher> { get<ScreenPermissionLauncher>() }
        single<LocationProvider> {
            PhoneLocationProvider(AndroidLocation(context.applicationContext), get(), get())
        }
    }

private class AndroidLocation(
    private val context: Context,
) : PhoneLocation {
    private val manager = context.getSystemService(LocationManager::class.java)

    override val isOn get() = manager.isLocationEnabled
    override val isPreciseGranted get() = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
    override val isApproximateGranted get() = isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)

    override fun isOn(provider: String) =
        hasProvider(provider, Build.VERSION.SDK_INT) && manager.isProviderEnabled(provider)

    override fun openAppSettings(): Boolean {
        val page = Uri.fromParts("package", context.packageName, null)
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, page)
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            // smell-ok: Android says a phone may lack the page, and false says that
            false
        }
    }

    private fun isGranted(permission: String) =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    /**
     * What [provider] reports. Ends at once if the phone or the permission doesn't allow it. Lint can't see that it is
     * only asked for with a granted permission, and that a refusal is caught.
     */
    @SuppressLint("MissingPermission")
    override fun fixes(provider: String): Flow<Fix> =
        callbackFlow {
            var stop = {}
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val signal = CancellationSignal()
                    manager.getCurrentLocation(provider, signal, context.mainExecutor) { location ->
                        // Null if the provider gave up.
                        location?.let { trySend(it.toFix()) }
                        close()
                    }
                    stop = signal::cancel
                } else {
                    val listener = OneFix(onFix = { trySend(it.toFix()) }, onDisabled = { close() })
                    manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    stop = { manager.removeUpdates(listener) }
                }
            } catch (_: SecurityException) {
                // smell-ok: GPS refuses an approximate permission on older phones, and the network still answers
                close()
            } catch (_: IllegalArgumentException) {
                // smell-ok: a phone without this provider
                close()
            }
            awaitClose { stop() }
        }

    private fun Location.toFix() = Fix(latitude, longitude, if (hasAccuracy()) accuracy.toDouble() else null)
}

/** Android 10 calls all four methods, which only later versions give a body of their own. */
private class OneFix(
    private val onFix: (Location) -> Unit,
    private val onDisabled: () -> Unit,
) : LocationListener {
    override fun onLocationChanged(location: Location) = onFix(location)

    override fun onProviderEnabled(provider: String) = Unit

    override fun onProviderDisabled(provider: String) = onDisabled()

    @Deprecated("Android 10 still calls it")
    override fun onStatusChanged(
        provider: String?,
        status: Int,
        extras: Bundle?,
    ) = Unit
}
