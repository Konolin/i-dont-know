package com.konolin.idontknow.core.storage

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import app.cash.turbine.test
import com.konolin.idontknow.core.addonapi.AddonId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class AddonDatabaseHolderTest {
    @get:Rule
    val directory = TemporaryFolder()

    private val databases get() = directory.root.toOkioPath() / "databases"

    @Test
    fun `asking an unused addon answers empty and creates no file`() =
        storageTest { files ->
            val holder = files.holder("notes")

            assertEquals(listOf("nothing"), holder.read(listOf("nothing")) { it.notes().texts() })
            holder.observe(listOf("nothing")) { it.notes().observeTexts() }.test {
                assertEquals(listOf("nothing"), awaitItem())
                cancel()
            }
            holder.closeAndDelete()

            assertFalse(holder.exists())
            assertEquals(emptyList(), fileNames())
        }

    @Test
    fun `data and column formats survive a restart`() {
        val note = testNote("Test note 1", time = 1_767_225_600_123)
        storageTest { files -> files.holder("notes").write { it.notes().insert(note) } }

        storageTest { files ->
            val holder = files.holder("notes")
            assertTrue(holder.exists())
            assertEquals(listOf("Test note 1"), holder.read(emptyList()) { it.notes().texts() })
        }

        // Read without Room: these formats are in every user's file, so they may never change.
        val connection = BundledSQLiteDriver().open((databases / "notes.db").toString())
        val row = connection.prepare("SELECT id, createdAt FROM note")
        row.step()
        assertEquals(note.id.toString(), row.getText(0))
        assertEquals(1_767_225_600_123, row.getLong(1))
        row.close()
        connection.close()
    }

    @Test
    fun `deleting leaves no file and the same holder starts empty again`() =
        storageTest { files ->
            val holder = files.holder("notes")
            holder.write { it.notes().insert(testNote("Test note 1")) }
            assertTrue("notes.db" in fileNames())

            holder.closeAndDelete()
            assertEquals(emptyList(), fileNames())
            assertEquals(emptyList(), holder.read(emptyList()) { it.notes().texts() })

            holder.write { it.notes().insert(testNote("Test note 2")) }
            assertEquals(listOf("Test note 2"), holder.read(emptyList()) { it.notes().texts() })
        }

    @Test
    fun `deleting one addon leaves the others alone also when the id starts the same`() =
        storageTest { files ->
            val notes = files.holder("notes")
            val more = files.holder("notes-2")
            notes.write { it.notes().insert(testNote("Test note 1")) }
            more.write { it.notes().insert(testNote("Test note 2")) }

            notes.closeAndDelete()

            assertFalse(notes.exists())
            assertEquals(listOf("Test note 2"), more.read(emptyList()) { it.notes().texts() })
            assertTrue(fileNames().none { it.startsWith("notes.db") })
        }

    @Test
    fun `a delete waits for a write that is still running`() =
        storageTest { files ->
            val holder = files.holder("notes")
            val canFinish = CompletableDeferred<Unit>()
            val isWriting = CompletableDeferred<Unit>()
            val write =
                async {
                    holder.write { database ->
                        isWriting.complete(Unit)
                        canFinish.await()
                        database.notes().insert(testNote("Test note 1"))
                        database.notes().texts()
                    }
                }
            isWriting.await()
            val delete = launch { holder.closeAndDelete() }
            testScheduler.runCurrent()
            assertFalse(delete.isCompleted)

            canFinish.complete(Unit)

            assertEquals(listOf("Test note 1"), write.await())
            delete.join()
            assertEquals(emptyList(), fileNames())
        }

    @Test
    fun `a write that starts while a delete is waiting is kept`() =
        storageTest { files ->
            val holder = files.holder("notes")
            val canFinish = CompletableDeferred<Unit>()
            val isWriting = CompletableDeferred<Unit>()
            val before =
                launch {
                    holder.write { database ->
                        isWriting.complete(Unit)
                        canFinish.await()
                        database.notes().insert(testNote("Test note 1"))
                    }
                }
            isWriting.await()
            val delete = launch { holder.closeAndDelete() }
            testScheduler.runCurrent()
            val during = launch { holder.write { it.notes().insert(testNote("Test note 2")) } }
            testScheduler.runCurrent()

            canFinish.complete(Unit)
            listOf(before, delete, during).forEach { it.join() }

            assertEquals(listOf("Test note 2"), holder.read(emptyList()) { it.notes().texts() })
        }

    @Test
    fun `an observed query sees the first record then empty after a delete then new records and creates no file`() =
        storageTest { files ->
            val holder = files.holder("notes")
            holder.observe(emptyList()) { it.notes().observeTexts() }.test {
                assertEquals(emptyList(), awaitItem())

                holder.write { it.notes().insert(testNote("Test note 1")) }
                assertEquals(listOf("Test note 1"), awaitItem())

                holder.closeAndDelete()
                assertEquals(emptyList(), awaitItem())
                assertEquals(emptyList(), fileNames())

                holder.write { it.notes().insert(testNote("Test note 2")) }
                assertEquals(listOf("Test note 2"), awaitItem())
                cancel()
            }
        }

    @Test
    fun `after a delete that failed the data is still there and the next one finishes`() =
        storageTest { files ->
            val holder = files.holder("notes")
            holder.write { it.notes().insert(testNote("Test note 1")) }
            // A directory with something in it can't be deleted like a file.
            val stuck = databases / "notes.db-stuck"
            FileSystem.SYSTEM.createDirectories(stuck / "inside")

            assertFailsWith<okio.IOException> { holder.closeAndDelete() }
            assertEquals(listOf("Test note 1"), holder.read(emptyList()) { it.notes().texts() })

            FileSystem.SYSTEM.deleteRecursively(stuck)
            holder.closeAndDelete()
            assertEquals(emptyList(), fileNames())
        }

    @Test
    fun `a write that SQLite refuses is thrown and the next one works`() =
        storageTest { files ->
            val holder = files.holder("notes")
            holder.write { it.notes().texts() }
            sql("CREATE TRIGGER refuse BEFORE INSERT ON note BEGIN SELECT RAISE(ABORT, 'refused'); END")
            assertFailsWith<androidx.sqlite.SQLiteException> {
                holder.write { it.notes().insert(testNote("Test note 1")) }
            }

            sql("DROP TRIGGER refuse")
            holder.write { it.notes().insert(testNote("Test note 2")) }

            assertEquals(listOf("Test note 2"), holder.read(emptyList()) { it.notes().texts() })
        }

    @Test
    fun `deleted records are kept oldest first and can be forgotten`() =
        storageTest { files ->
            val holder = files.holder("notes")
            val first = DeletedRecordEntity(testNote("").id, Instant.fromEpochMilliseconds(1))
            val second = DeletedRecordEntity(testNote("").id, Instant.fromEpochMilliseconds(2))
            holder.write { it.deletedRecords().insert(second) }
            holder.write { it.deletedRecords().insert(first) }
            assertEquals(listOf(first, second), holder.read(emptyList()) { it.deletedRecords().all() })

            holder.write { it.deletedRecords().remove(first.id) }

            assertEquals(listOf(second), holder.read(emptyList()) { it.deletedRecords().all() })
        }

    private fun storageTest(test: suspend TestScope.(ProtectedFiles) -> Unit) =
        runTest {
            val files = ProtectedFiles(directory.root.toOkioPath(), StandardTestDispatcher(testScheduler))
            try {
                test(files)
            } finally {
                files.close()
            }
        }

    private fun ProtectedFiles.holder(addon: String) =
        AddonDatabaseHolder(AddonId(addon), this) { path -> Room.databaseBuilder<TestDatabase>(path) }

    private fun sql(statement: String) {
        val connection = BundledSQLiteDriver().open((databases / "notes.db").toString())
        connection.execSQL(statement)
        connection.close()
    }

    private fun fileNames() =
        FileSystem.SYSTEM
            .listOrNull(databases)
            .orEmpty()
            .map { it.name }
}
