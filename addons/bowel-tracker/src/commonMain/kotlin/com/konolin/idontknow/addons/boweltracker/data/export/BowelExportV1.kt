package com.konolin.idontknow.addons.boweltracker.data.export

import kotlinx.serialization.Serializable

/**
 * The export file of format version 1. Once released it never changes; a new format gets its own classes.
 *
 * No property has a default value: a value equal to its default would be left out of the file, and the import rejects a
 * file with a missing key. Times are milliseconds since 1970, UTC. Codes are those of the plan of spec 001 (Storage).
 */
@Serializable
internal class BowelExportV1(
    val formatVersion: Int,
    /** Null if no setting was ever changed. */
    val settings: BowelSettingsExportV1?,
    val places: List<BowelPlaceExportV1>,
    val entries: List<BowelEntryExportV1>,
) {
    companion object {
        const val FORMAT_VERSION = 1
    }
}

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class BowelSettingsExportV1(
    val id: String,
    val duck: String?,
    val payAmountHundredths: Long?,
    val payCurrency: String,
    val payPeriod: String,
    val hoursPerDay: Int,
    val guessMinutes: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
internal class BowelPlaceExportV1(
    val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class BowelEntryExportV1(
    val id: String,
    val occurredAt: Long,
    val timeZoneId: String,
    val ratingHalfPoints: Int,
    val kinds: List<String>,
    val stoolType: Int?,
    val minutes: Int?,
    val tag: String?,
    val placeId: String?,
    val payPerHourTenThousandths: Long?,
    val payCurrency: String?,
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Double?,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
)
