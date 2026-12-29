package com.konolin.idontknow.addons.addontemplate.data

import com.konolin.idontknow.addons.addontemplate.NotesUnderTest
import com.konolin.idontknow.addons.addontemplate.domain.Notes
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.core.testing.FakeClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.SYSTEM
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** What [com.konolin.idontknow.core.testing.AddonContractTests] doesn't know about notes. */
class NoteStorageTest {
    private val now = Instant.fromEpochMilliseconds(1_767_225_600_123)
    private val clock = FakeClock(now)

    @Test
    fun `the export has this format`() =
        storageTest {
            val second = addRecord(now)
            val first = addRecord(now - 1.hours)

            val json = assertIs<ExportResult.Success>(data.export()).json.decodeToString()

            assertEquals(
                """{"formatVersion":1,"notes":[""" +
                    """{"id":"$first","text":"Test note","createdAt":1767222000123,"updatedAt":1767222000123},""" +
                    """{"id":"$second","text":"Test note","createdAt":1767225600123,"updatedAt":1767225600123}]}""",
                json,
            )
        }

    @Test
    fun `notes are listed newest first`() =
        storageTest {
            val middle = addRecord(now)
            val oldest = addRecord(now - 1.hours)
            val newest = addRecord(now + 1.hours)

            val listed = assertIs<Notes.Loaded>(repository.notes.first()).notes

            assertEquals(listOf(newest, middle, oldest), listed.map { it.id })
        }

    @Test
    fun `a note deleted after the clock was set back counts as deleted later than it was changed`() =
        storageTest {
            val id = addRecord(now)
            clock.time = now - 1.hours

            deleteRecord(id)

            val deleted = database.read(emptyList()) { it.deletedRecords().all() }.single()
            assertEquals(now + 1.milliseconds, deleted.deletedAt)
        }

    @Test
    fun `a database that can't be read is a failure and never looks empty`() =
        storageTest {
            // SQLite can't open a directory.
            FileSystem.SYSTEM.createDirectories(root / "databases" / "addon-template.db" / "in-the-way")

            assertEquals(Exportable.UNKNOWN, data.exportable())
            assertEquals(ExportResult.Failure(AddonDataFailure.STORAGE), data.export())
            assertEquals(TodayStatus.Unknown, data.today())
            assertEquals(DeleteResult.Failure(AddonDataFailure.STORAGE), data.deleteAllData())
        }

    private fun storageTest(test: suspend NotesUnderTest.() -> Unit) =
        runTest {
            val notes = NotesUnderTest(clock)
            try {
                notes.test()
            } finally {
                notes.close()
            }
        }
}
