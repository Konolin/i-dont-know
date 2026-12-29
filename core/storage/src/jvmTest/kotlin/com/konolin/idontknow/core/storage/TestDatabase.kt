package com.konolin.idontknow.core.storage

import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity(tableName = "note")
data class NoteEntity(
    @PrimaryKey val id: Uuid,
    val text: String,
    val createdAt: Instant,
)

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: NoteEntity)

    @Query("SELECT text FROM note ORDER BY createdAt")
    suspend fun texts(): List<String>

    @Query("SELECT text FROM note ORDER BY createdAt")
    fun observeTexts(): Flow<List<String>>
}

// No schema export: this database exists only while the test runs.
@Database(entities = [NoteEntity::class, DeletedRecordEntity::class], version = 1, exportSchema = false)
@ColumnTypeConverters(StorageConverters::class)
abstract class TestDatabase : RoomDatabase() {
    abstract fun notes(): NoteDao

    abstract fun deletedRecords(): DeletedRecordDao
}

fun testNote(
    text: String,
    time: Long = 0,
) = NoteEntity(Uuid.random(), text, Instant.fromEpochMilliseconds(time))
