// What is done with what a phone reports, apart from the phone itself, so that tests can run it.
package com.konolin.idontknow.core.location

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

/** The provider that mixes all the others, where a phone has it. */
internal const val FUSED_PROVIDER: String = "fused"

private val SingleProviders = listOf("network", "gps")

/** A report of one provider, which may leave out how accurate it is. */
internal data class Fix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double?,
) {
    override fun toString(): String = "Fix(hidden)"
}

/** The first Android version with the fused provider: 12. */
private const val FIRST_FUSED_SDK = 31

/** Whether an Android of this [sdk] level knows [provider] at all. Asking about one it doesn't know fails. */
internal fun hasProvider(
    provider: String,
    sdk: Int,
): Boolean = provider != FUSED_PROVIDER || sdk >= FIRST_FUSED_SDK

/**
 * Which providers to listen to: the fused one if it is on, and otherwise the network and GPS together, as GPS alone
 * mostly fails indoors.
 */
internal fun providersToAsk(isOn: (String) -> Boolean): List<String> =
    if (isOn(FUSED_PROVIDER)) listOf(FUSED_PROVIDER) else SingleProviders.filter(isOn)

/** The first of [fixes] that says how accurate it is. Stops listening once it has one, or after [timeout]. */
internal suspend fun firstValidFix(
    fixes: Flow<Fix>,
    timeout: Duration,
): PositionResult =
    withTimeoutOrNull(timeout) { fixes.mapNotNull { it.toPosition() }.firstOrNull() } ?: PositionResult.Unavailable

private fun Fix.toPosition(): PositionResult.Position? {
    val accuracy = accuracyMeters ?: return null
    // Also false for a value that is not a number.
    val isValid = accuracy > 0 && accuracy.isFinite() && latitude in -90.0..90.0 && longitude in -180.0..180.0
    return if (isValid) PositionResult.Position(latitude, longitude, accuracy) else null
}
