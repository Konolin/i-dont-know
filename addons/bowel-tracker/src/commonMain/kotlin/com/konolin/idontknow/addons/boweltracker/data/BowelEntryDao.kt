package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Newest first (AC-1). The id only keeps the order the same every time. */
private const val ALL_ENTRIES = """
    SELECT bowel_entry.*, bowel_place.name AS placeName
    FROM bowel_entry LEFT JOIN bowel_place ON bowel_place.id = bowel_entry.placeId
    ORDER BY bowel_entry.occurredAt DESC, bowel_entry.createdAt DESC, bowel_entry.id
"""

@Dao
interface BowelEntryDao {
    @Insert
    suspend fun insert(entry: BowelEntryEntity)

    @Update
    suspend fun update(entry: BowelEntryEntity)

    @Query("DELETE FROM bowel_entry WHERE id = :id")
    suspend fun delete(id: Uuid)

    @Query(
        """
        SELECT bowel_entry.*, bowel_place.name AS placeName
        FROM bowel_entry LEFT JOIN bowel_place ON bowel_place.id = bowel_entry.placeId
        WHERE bowel_entry.id = :id
        """,
    )
    suspend fun find(id: Uuid): BowelEntryRow?

    /** In the order of AC-1. */
    @Query(ALL_ENTRIES)
    fun observeAll(): Flow<List<BowelEntryRow>>

    /** The same as [observeAll], once. */
    @Query(ALL_ENTRIES)
    suspend fun all(): List<BowelEntryRow>

    /**
     * Takes a place off its entries. Each counts as changed [now], or 1 ms after its last change if the phone's clock
     * was set back since.
     */
    @Query(
        """
        UPDATE bowel_entry SET placeId = NULL, updatedAt = MAX(:now, updatedAt + 1)
        WHERE placeId = :placeId
        """,
    )
    suspend fun clearPlace(
        placeId: Uuid,
        now: Instant,
    )

    @Query("SELECT EXISTS(SELECT 1 FROM bowel_entry)")
    suspend fun hasAny(): Boolean

    @Query("SELECT MAX(occurredAt) FROM bowel_entry WHERE occurredAt >= :start AND occurredAt < :end")
    suspend fun latestBetween(
        start: Instant,
        end: Instant,
    ): Instant?
}
