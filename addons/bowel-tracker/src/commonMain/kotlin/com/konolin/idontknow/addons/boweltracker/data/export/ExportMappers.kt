package com.konolin.idontknow.addons.boweltracker.data.export

import com.konolin.idontknow.addons.boweltracker.data.BowelEntryRow
import com.konolin.idontknow.addons.boweltracker.data.BowelPlaceEntity
import com.konolin.idontknow.addons.boweltracker.data.BowelSettingsEntity
import com.konolin.idontknow.addons.boweltracker.data.toDomain

// Each of these goes through `toDomain`, which fails for a row that can't be read. The import would refuse it, and then
// the whole backup would be worth nothing.

internal fun BowelEntryRow.toExport(): BowelEntryExportV1 {
    val kinds = toDomain().kinds
    return with(entry) {
        BowelEntryExportV1(
            id = id.toString(),
            occurredAt = occurredAt.toEpochMilliseconds(),
            timeZoneId = timeZoneId,
            ratingHalfPoints = ratingHalfPoints,
            kinds = kinds.sorted().map { it.name },
            stoolType = stoolType,
            minutes = minutes,
            tag = tag,
            placeId = placeId?.toString(),
            payPerHourTenThousandths = payPerHourTenThousandths,
            payCurrency = payCurrency,
            latitude = latitude,
            longitude = longitude,
            accuracyMeters = accuracyMeters,
            description = description,
            createdAt = createdAt.toEpochMilliseconds(),
            updatedAt = updatedAt.toEpochMilliseconds(),
        )
    }
}

internal fun BowelPlaceEntity.toExport(): BowelPlaceExportV1 =
    BowelPlaceExportV1(
        id = id.toString(),
        name = toDomain().name.value,
        createdAt = createdAt.toEpochMilliseconds(),
        updatedAt = updatedAt.toEpochMilliseconds(),
    )

internal fun BowelSettingsEntity.toExport(): BowelSettingsExportV1 {
    toDomain()
    return BowelSettingsExportV1(
        id = id.toString(),
        duck = duck,
        payAmountHundredths = payAmountHundredths,
        payCurrency = payCurrency,
        payPeriod = payPeriod,
        hoursPerDay = hoursPerDay,
        guessMinutes = guessMinutes,
        createdAt = createdAt.toEpochMilliseconds(),
        updatedAt = updatedAt.toEpochMilliseconds(),
    )
}
