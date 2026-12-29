package com.konolin.idontknow.core.storage

import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * What is left of a record the user deleted (ADR-0023). Every addon's database lists this entity, and deleting a record
 * removes its row and adds one here in the same transaction. Exports leave this table out.
 */
@Entity(tableName = "deleted_record")
public data class DeletedRecordEntity(
    /** The id the record had. */
    @PrimaryKey val id: Uuid,
    /** When it was deleted: never earlier than the record's last `updatedAt` plus 1 ms. */
    @ColumnInfo(name = "deletedAt") val deletedAt: Instant,
)

/** Access to the `deleted_record` table; every addon's database has a function that returns it. */
@Dao
public interface DeletedRecordDao {
    /** Remembers that a record was deleted. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public suspend fun insert(record: DeletedRecordEntity)

    /** Forgets that the record with this [id] was deleted, because it is back. */
    @Query("DELETE FROM deleted_record WHERE id = :id")
    public suspend fun remove(id: Uuid)

    /** All of them, oldest first. */
    @Query("SELECT * FROM deleted_record ORDER BY deletedAt, id")
    public suspend fun all(): List<DeletedRecordEntity>
}
