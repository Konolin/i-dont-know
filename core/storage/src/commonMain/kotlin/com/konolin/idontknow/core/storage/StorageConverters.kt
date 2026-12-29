package com.konolin.idontknow.core.storage

import androidx.room3.ColumnTypeConverter
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * How ids and times are stored in every addon's database: `@ColumnTypeConverters(StorageConverters::class)` on the
 * database class. Ours rather than Room's, so that no Room upgrade can change what is in existing files.
 */
public object StorageConverters {
    /** Ids are text in the standard form with dashes. */
    @ColumnTypeConverter
    public fun toText(id: Uuid): String = id.toString()

    /** The reverse of [toText]. */
    @ColumnTypeConverter
    public fun toUuid(text: String): Uuid = Uuid.parse(text)

    /** Times are milliseconds since 1970, UTC. */
    @ColumnTypeConverter
    public fun toMilliseconds(time: Instant): Long = time.toEpochMilliseconds()

    /** The reverse of [toMilliseconds]. */
    @ColumnTypeConverter
    public fun toInstant(milliseconds: Long): Instant = Instant.fromEpochMilliseconds(milliseconds)
}
