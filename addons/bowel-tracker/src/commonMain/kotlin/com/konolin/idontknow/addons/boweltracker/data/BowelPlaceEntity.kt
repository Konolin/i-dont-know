package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A place the user added. The built-in ones are tags of an entry. */
@Entity(tableName = "bowel_place")
data class BowelPlaceEntity(
    @PrimaryKey val id: Uuid,
    val name: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Dao
interface BowelPlaceDao {
    @Insert
    suspend fun insert(place: BowelPlaceEntity)

    @Update
    suspend fun update(place: BowelPlaceEntity)

    @Query("DELETE FROM bowel_place WHERE id = :id")
    suspend fun delete(id: Uuid)

    @Query("SELECT * FROM bowel_place WHERE id = :id")
    suspend fun find(id: Uuid): BowelPlaceEntity?

    /** In the order they were added. */
    @Query("SELECT * FROM bowel_place ORDER BY createdAt, id")
    fun observeAll(): Flow<List<BowelPlaceEntity>>

    /** The same as [observeAll], once. */
    @Query("SELECT * FROM bowel_place ORDER BY createdAt, id")
    suspend fun all(): List<BowelPlaceEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM bowel_place)")
    suspend fun hasAny(): Boolean
}
