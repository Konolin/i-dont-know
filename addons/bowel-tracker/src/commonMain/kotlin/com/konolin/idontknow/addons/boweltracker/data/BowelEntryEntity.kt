package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** The columns are described in the plan of spec 001 (Storage). `toDomain` checks what the types here don't say. */
@Entity(tableName = "bowel_entry")
data class BowelEntryEntity(
    @PrimaryKey val id: Uuid,
    val occurredAt: Instant,
    val timeZoneId: String,
    val ratingHalfPoints: Int,
    /** Names of `EntryKind` in its order, with a comma between them. */
    val kinds: String,
    val stoolType: Int?,
    val minutes: Int?,
    /** Name of a `PlaceTag`. Null when [placeId] is set. */
    val tag: String?,
    /** Id in `bowel_place`. Not a foreign key: deleting a place clears it here in the same transaction. */
    val placeId: Uuid?,
    /** Only with the tag `WORK`. */
    val payPerHourTenThousandths: Long?,
    val payCurrency: String?,
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Double?,
    val description: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** An entry with the name of its own place, read in one query so that the two always fit together. */
data class BowelEntryRow(
    @Embedded val entry: BowelEntryEntity,
    val placeName: String?,
)
