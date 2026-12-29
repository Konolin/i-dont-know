package com.konolin.idontknow.addons.addontemplate.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import com.konolin.idontknow.addons.addontemplate.domain.Note
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity(tableName = "note")
data class NoteEntity(
    @PrimaryKey val id: Uuid,
    val text: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)

fun NoteEntity.toDomain() = Note(id, text, createdAt)

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: NoteEntity)

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun find(id: Uuid): NoteEntity?

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun delete(id: Uuid)

    @Query("SELECT * FROM note ORDER BY createdAt DESC, id")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM note ORDER BY createdAt, id")
    suspend fun all(): List<NoteEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM note)")
    suspend fun hasAny(): Boolean

    @Query("SELECT MAX(createdAt) FROM note WHERE createdAt >= :start AND createdAt < :end")
    suspend fun latestBetween(
        start: Instant,
        end: Instant,
    ): Instant?
}
