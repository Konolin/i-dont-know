package com.konolin.idontknow

import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.io.path.absolutePathString
import kotlin.io.path.deleteRecursively
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

/** Room 3 with the bundled SQLite driver works in `jvmTest`. The real databases and their tests start in 000 T3. */
class RoomSmokeTest {
    @Test
    fun `a saved row is still there after the database is reopened`() =
        runTest {
            val directory = Files.createTempDirectory("room-smoke")
            val path = directory.resolve("smoke.db").absolutePathString()
            val saved = SmokeEntity(id = Uuid.random().toString(), text = "Test entry 1")
            try {
                open(path).run {
                    dao().insert(saved)
                    close()
                }

                val reopened = open(path)
                assertEquals(listOf(saved), reopened.dao().all())
                reopened.close()
            } finally {
                @OptIn(kotlin.io.path.ExperimentalPathApi::class)
                directory.deleteRecursively()
            }
        }

    private fun open(path: String): SmokeDatabase =
        Room
            .databaseBuilder<SmokeDatabase>(path)
            .setDriver(BundledSQLiteDriver())
            .build()
}

@Entity(tableName = "smoke")
data class SmokeEntity(
    @PrimaryKey val id: String,
    val text: String,
)

@Dao
interface SmokeDao {
    @Insert
    suspend fun insert(entity: SmokeEntity)

    @Query("SELECT * FROM smoke")
    suspend fun all(): List<SmokeEntity>
}

// No schema export: this database exists only while the test runs.
@Database(entities = [SmokeEntity::class], version = 1, exportSchema = false)
abstract class SmokeDatabase : RoomDatabase() {
    abstract fun dao(): SmokeDao
}
