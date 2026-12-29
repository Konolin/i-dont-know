package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.time.Instant
import kotlin.uuid.Uuid

/** One visit, as it is stored. */
data class BowelEntry(
    val id: Uuid,
    val occurredAt: Instant,
    /** IANA id of the time zone the entry was logged in. The phone may not know it any more (AC-45). */
    val timeZoneId: String,
    val rating: Rating,
    val kinds: Set<EntryKind>,
    val stoolType: StoolType?,
    val minutes: Minutes?,
    val place: Place?,
    /** What the user earned in an hour when this was saved. Only entries at Work have one (AC-100). */
    val pay: HourlyPay?,
    val location: EntryLocation?,
    val description: EntryDescription,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** What the user fills in for an entry. The rest of a [BowelEntry] is worked out when it is stored. */
data class EntryDraft(
    val occurredAt: Instant,
    val rating: Rating,
    val kinds: Set<EntryKind> = emptySet(),
    val stoolType: StoolType? = null,
    val minutes: Minutes? = null,
    val place: Place? = null,
    val location: EntryLocation? = null,
    val description: EntryDescription = EntryDescription.EMPTY,
)

/** Where the phone was. */
data class EntryLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double,
)
