package com.konolin.idontknow.addons.boweltracker.ui.form

import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.core.location.LocationPermissionState
import com.konolin.idontknow.core.location.LocationProvider
import com.konolin.idontknow.core.location.PositionResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** How long the phone gets to find itself (AC-35). */
private val LONGEST_SEARCH = 30.seconds

/**
 * A turned phone stops the screen and starts it again at once, so the app only counts as gone once the screen stays
 * stopped this long.
 */
private val SCREEN_RESTART = 700.milliseconds

/** Where looking for the phone's position stands. */
enum class Locating {
    IDLE,
    FINDING,
    DENIED,
    BLOCKED,
    OFF,
    UNAVAILABLE,
}

/**
 * Looks for one position for the form, and only after a tap (AC-27 to AC-36). It runs in [scope], so leaving the form
 * ends it. What it finds goes to [attach] and is kept nowhere else (AC-38).
 */
internal class LocationSearch(
    private val provider: LocationProvider,
    private val scope: CoroutineScope,
    private val attach: (EntryLocation?) -> Unit,
) {
    private val locating = MutableStateFlow(Locating.IDLE)
    val state: StateFlow<Locating> = locating.asStateFlow()

    private var search: Job? = null
    private var leaving: Job? = null
    private val onScreen = MutableStateFlow(true)

    /** The app's own button was tapped: ask for the permission where it isn't there yet. */
    fun ask() =
        start {
            var permission = provider.permissionState()
            if (permission !is LocationPermissionState.Granted) permission = provider.requestPermission()
            when (permission) {
                is LocationPermissionState.Granted -> null
                LocationPermissionState.CanAsk -> Locating.DENIED
                LocationPermissionState.Blocked -> Locating.BLOCKED
            }
        }

    /** The system's button asked by itself (Android 17 and later). A rough position will do too (AC-31). */
    fun answered(isPrecise: Boolean) =
        start {
            val isGranted = isPrecise || provider.permissionState() is LocationPermissionState.Granted
            if (isGranted) null else Locating.DENIED
        }

    fun show() {
        leaving?.cancel()
        onScreen.value = true
    }

    /** The app went to the background: nothing is looked for there (AC-36, AC-38). An open prompt stays. */
    fun hide() {
        leaving?.cancel()
        leaving =
            scope.launch {
                delay(SCREEN_RESTART)
                onScreen.value = false
                if (locating.value == Locating.FINDING) cancel()
            }
    }

    /** Ends what is under way and takes back what the last search said. */
    fun cancel() {
        search?.cancel()
        locating.value = Locating.IDLE
    }

    /** Takes the position off the form again (AC-37, AC-48). */
    fun remove() {
        cancel()
        attach(null)
    }

    fun openSettings() = provider.openAppSettings()

    /** [refusal] gets the permission, and answers with why not, or null once it is there. */
    private fun start(refusal: suspend () -> Locating?) {
        if (search?.isActive == true) return
        search =
            scope.launch {
                locating.value = if (provider.isLocationEnabled()) refusal() ?: find() else Locating.OFF
            }
    }

    private suspend fun find(): Locating {
        // A permission that arrives while the app is away is used once it is back: never look from there (AC-38).
        onScreen.first { it }
        locating.value = Locating.FINDING
        val position = provider.currentPosition(LONGEST_SEARCH) as? PositionResult.Position
        val location = position?.let { EntryLocation.of(it.latitude, it.longitude, it.accuracyMeters) }
        location?.let(attach)
        return if (location == null) Locating.UNAVAILABLE else Locating.IDLE
    }
}
