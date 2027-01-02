package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A check. It is open while [endedAt] is null. */
@Entity(tableName = "leaving_check")
data class CheckEntity(
    @PrimaryKey val id: Uuid,
    val listId: Uuid,
    val listName: String?,
    val listCode: String?,
    /** The time zone the check was started in (AC-68). */
    val timeZoneId: String,
    val startedAt: Instant,
    /** When the user left, or when the app closed the check (AC-59). */
    val endedAt: Instant?,
    /** Whether the app closed it, so the user didn't leave with it. */
    val isClosed: Boolean,
    val stamp: String?,
    val summaryDismissed: Boolean,
    val stayHome: Boolean,
    val changedAt: Instant,
    val nudged: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/**
 * One thing in a check. While the check is open it holds only what the user did; the copy of the thing, from [name]
 * to [roomText], is filled when the check ends (AC-57).
 */
@Entity(tableName = "leaving_check_item", indices = [Index("checkId")])
data class CheckItemEntity(
    @PrimaryKey val id: Uuid,
    val checkId: Uuid,
    /** The thing on the list. It may be gone by now. */
    val itemId: Uuid,
    val catalogCode: String?,
    val ownId: Uuid?,
    val isTake: Boolean,
    val position: Int,
    val tickedAt: Instant?,
    /** The state it should be in when ticked, with its degrees or own words: a change takes the tick (AC-51). */
    val tickedState: String?,
    val skipped: Boolean,
    val note: String?,
    val name: String?,
    val picture: String?,
    val kind: String?,
    val wordReady: String?,
    val wordOther: String?,
    val temperature: Int?,
    val state: String?,
    val roomCode: String?,
    val roomText: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** A photo or clip of one thing in a check. The file is beside the database, under a random name. */
@Entity(tableName = "leaving_proof", indices = [Index("checkItemId")])
data class ProofEntity(
    @PrimaryKey val id: Uuid,
    val checkItemId: Uuid,
    val type: String,
    val fileName: String,
    val takenAt: Instant,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** The proof of checked things. */
@Dao
interface ProofDao {
    @Query(
        "DELETE FROM leaving_proof WHERE checkItemId IN (SELECT id FROM leaving_check_item WHERE checkId = :checkId)",
    )
    suspend fun deleteProofOf(checkId: Uuid)
}

@Dao
interface CheckDao {
    @Insert
    suspend fun insertCheck(check: CheckEntity)

    @Insert
    suspend fun insertItem(item: CheckItemEntity)

    @Query("SELECT * FROM leaving_check WHERE id = :id")
    suspend fun find(id: Uuid): CheckEntity?

    /** The checks of a list that haven't ended. */
    @Query("SELECT * FROM leaving_check WHERE listId = :listId AND endedAt IS NULL")
    suspend fun openOf(listId: Uuid): List<CheckEntity>

    @Query("SELECT * FROM leaving_check WHERE endedAt IS NOT NULL ORDER BY endedAt, id")
    suspend fun ended(): List<CheckEntity>

    @Query("SELECT * FROM leaving_check_item ORDER BY checkId, isTake, position, createdAt, id")
    suspend fun items(): List<CheckItemEntity>

    @Query("SELECT * FROM leaving_check_item WHERE checkId = :checkId")
    suspend fun itemsOf(checkId: Uuid): List<CheckItemEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM leaving_check WHERE endedAt IS NOT NULL)")
    suspend fun hasEnded(): Boolean

    /** The latest time the user left between [start] and [end]. A closed check doesn't count (AC-114). */
    @Query("SELECT MAX(endedAt) FROM leaving_check WHERE isClosed = 0 AND endedAt >= :start AND endedAt < :end")
    suspend fun latestLeft(
        start: Instant,
        end: Instant,
    ): Instant?

    @Query("DELETE FROM leaving_check_item WHERE checkId = :checkId")
    suspend fun deleteItemsOf(checkId: Uuid)

    @Query("DELETE FROM leaving_check WHERE id = :id")
    suspend fun delete(id: Uuid)
}

/** What reads the checks that have ended. */
@Dao
interface EndedCheckDao {
    // A summary still up comes before any that was put away: a check from a clock that was ahead must not hide the ones
    // after it.
    @Query(
        """
        SELECT * FROM leaving_check WHERE isClosed = 0 AND endedAt IS NOT NULL
        ORDER BY summaryDismissed, endedAt DESC, id LIMIT 1
        """,
    )
    fun observeLastLeft(): Flow<List<CheckEntity>>

    @Query("SELECT * FROM leaving_check WHERE endedAt IS NOT NULL")
    fun observeAll(): Flow<List<CheckEntity>>

    /** The things of every check that has ended, each check's in the order of [observeItems]. */
    @Query(
        """
        SELECT * FROM leaving_check_item WHERE checkId IN (SELECT id FROM leaving_check WHERE endedAt IS NOT NULL)
        ORDER BY isTake, position, createdAt, id
        """,
    )
    fun observeAllItems(): Flow<List<CheckItemEntity>>

    @Query("SELECT * FROM leaving_check WHERE id = :id AND endedAt IS NOT NULL")
    fun observe(id: Uuid): Flow<List<CheckEntity>>

    @Query("SELECT * FROM leaving_check_item WHERE checkId = :checkId ORDER BY isTake, position, createdAt, id")
    fun observeItems(checkId: Uuid): Flow<List<CheckItemEntity>>

    /** The stamps given last, the latest first (AC-58). */
    @Query("SELECT stamp FROM leaving_check WHERE stamp IS NOT NULL ORDER BY endedAt DESC, id LIMIT 5")
    suspend fun lastStamps(): List<String>

    @Query("SELECT * FROM leaving_check WHERE endedAt IS NOT NULL AND summaryDismissed = 0")
    suspend fun notPutAway(): List<CheckEntity>
}

/** What only a check that hasn't ended needs. */
@Dao
interface OpenCheckDao {
    @Query("SELECT * FROM leaving_check WHERE listId = :listId AND endedAt IS NULL ORDER BY startedAt, id")
    fun observeChecks(listId: Uuid): Flow<List<CheckEntity>>

    @Query(
        """
        SELECT * FROM leaving_check_item WHERE checkId IN
            (SELECT id FROM leaving_check WHERE listId = :listId AND endedAt IS NULL)
        """,
    )
    fun observeItems(listId: Uuid): Flow<List<CheckItemEntity>>

    /** The checks of all lists that haven't ended. */
    @Query("SELECT * FROM leaving_check WHERE endedAt IS NULL ORDER BY startedAt, id")
    suspend fun open(): List<CheckEntity>

    @Query("SELECT * FROM leaving_check WHERE endedAt IS NULL ORDER BY startedAt, id")
    fun observeOpen(): Flow<List<CheckEntity>>

    @Query(
        """
        SELECT EXISTS(SELECT 1 FROM leaving_proof WHERE checkItemId IN
            (SELECT id FROM leaving_check_item WHERE checkId = :checkId))
        """,
    )
    suspend fun hasProof(checkId: Uuid): Boolean

    @Update
    suspend fun updateCheck(check: CheckEntity)

    @Update
    suspend fun updateItem(item: CheckItemEntity)

    @Query("DELETE FROM leaving_check_item WHERE id = :id")
    suspend fun deleteItem(id: Uuid)

    @Query("DELETE FROM leaving_proof WHERE checkItemId = :checkItemId")
    suspend fun deleteProofOfItem(checkItemId: Uuid)
}
