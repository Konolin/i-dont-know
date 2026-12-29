package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.HourlyPay
import com.konolin.idontknow.addons.boweltracker.domain.HoursPerDay
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import kotlin.time.Instant
import kotlin.uuid.Uuid

private const val KIND_SEPARATOR = ","

// Every `toDomain` here throws an [UnreadableRowException] for a row that breaks a rule of the plan (Storage).

internal fun BowelEntryRow.toDomain(): BowelEntry =
    BowelEntry(
        id = entry.id,
        occurredAt = entry.occurredAt,
        timeZoneId = entry.timeZoneId,
        rating = readable("ratingHalfPoints", Rating.ofHalfPoints(entry.ratingHalfPoints)),
        kinds = readKinds(entry.kinds),
        stoolType = entry.stoolType?.let { readable("stoolType", StoolType.ofNumber(it)) },
        minutes = entry.minutes?.let { readable("minutes", Minutes.of(it)) },
        place = readPlace(),
        pay = entry.readPay(),
        location = entry.readLocation(),
        description = readable("description", EntryDescription.of(entry.description)),
        createdAt = entry.createdAt,
        updatedAt = entry.updatedAt,
    )

private fun readKinds(stored: String): Set<EntryKind> =
    if (stored.isEmpty()) {
        emptySet()
    } else {
        stored.split(KIND_SEPARATOR).mapTo(mutableSetOf()) { readName<EntryKind>("kinds", it) }
    }

private fun BowelEntryRow.readPlace(): Place? {
    val tag = entry.tag
    val placeId = entry.placeId
    return when {
        tag != null && placeId != null -> throw UnreadableRowException("tag and placeId")
        tag != null -> Place.BuiltIn(readName<PlaceTag>("tag", tag))
        placeId != null -> Place.Own(placeId, readable("placeId", placeName?.let(PlaceName::of)))
        else -> null
    }
}

private fun BowelEntryEntity.readPay(): HourlyPay? {
    if (payPerHourTenThousandths == null && payCurrency == null) return null
    val amount = payPerHourTenThousandths?.takeIf { it > 0 && tag == PlaceTag.WORK.name }
    val currency = readable("payCurrency", payCurrency)
    return HourlyPay(readable("payPerHourTenThousandths", amount), readName<Currency>("payCurrency", currency))
}

private fun BowelEntryEntity.readLocation(): EntryLocation? {
    if (latitude == null && longitude == null && accuracyMeters == null) return null
    val location =
        EntryLocation.of(
            latitude = readable("latitude", latitude),
            longitude = readable("longitude", longitude),
            accuracyMeters = readable("accuracyMeters", accuracyMeters),
        )
    return readable("latitude, longitude or accuracyMeters", location)
}

/** The codes in the database and in export files are the names of the enum's entries. */
private inline fun <reified T : Enum<T>> readName(
    column: String,
    name: String,
): T = readable(column, enumValues<T>().find { it.name == name })

internal fun BowelEntry.toEntity(): BowelEntryEntity =
    BowelEntryEntity(
        id = id,
        occurredAt = occurredAt,
        timeZoneId = timeZoneId,
        ratingHalfPoints = rating.halfPoints,
        kinds = kinds.sorted().joinToString(KIND_SEPARATOR) { it.name },
        stoolType = stoolType?.number,
        minutes = minutes?.value,
        tag = (place as? Place.BuiltIn)?.tag?.name,
        placeId = (place as? Place.Own)?.id,
        payPerHourTenThousandths = pay?.tenThousandths,
        payCurrency = pay?.currency?.name,
        latitude = location?.latitude,
        longitude = location?.longitude,
        accuracyMeters = location?.accuracyMeters,
        description = description.value,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

internal fun BowelPlaceEntity.toDomain(): Place.Own = Place.Own(id, readable("name", PlaceName.of(name)))

internal fun BowelSettingsEntity.toDomain(): BowelSettings =
    BowelSettings(
        duck = duck?.let { readName<Duck>("duck", it) },
        pay =
            PaySettings(
                amount = payAmountHundredths?.let { readable("payAmountHundredths", PayAmount.ofHundredths(it)) },
                currency = readName<Currency>("payCurrency", payCurrency),
                period = readName<PayPeriod>("payPeriod", payPeriod),
                hoursPerDay = readable("hoursPerDay", HoursPerDay.of(hoursPerDay)),
            ),
        guessMinutes = guessMinutes,
    )

internal fun BowelSettings.toEntity(
    id: Uuid,
    createdAt: Instant,
    updatedAt: Instant,
): BowelSettingsEntity =
    BowelSettingsEntity(
        id = id,
        duck = duck?.name,
        payAmountHundredths = pay.amount?.hundredths,
        payCurrency = pay.currency.name,
        payPeriod = pay.period.name,
        hoursPerDay = pay.hoursPerDay.value,
        guessMinutes = guessMinutes,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
