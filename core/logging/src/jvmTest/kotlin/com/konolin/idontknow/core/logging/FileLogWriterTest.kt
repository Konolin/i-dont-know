package com.konolin.idontknow.core.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toOkioPath
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

class FileLogWriterTest {
    @get:Rule
    val directory = TemporaryFolder()

    private val logs get() = directory.root.toOkioPath()
    private val clock =
        object : Clock {
            override fun now() = Instant.parse("2026-01-15T12:00:00Z")
        }

    @Test
    fun `every message is one line with its time and stays after a restart`() {
        writer().write("added: fake-addon-1")
        writer().write("export failed:\nfake-addon-1")

        assertEquals(
            """
            2026-01-15T12:00:00Z Info app added: fake-addon-1
            2026-01-15T12:00:00Z Info app export failed: fake-addon-1

            """.trimIndent(),
            read(logs / "app.log"),
        )
    }

    @Test
    fun `a log that is too long becomes the old one at the next start and only one old one is kept`() {
        repeat(3) { start ->
            val writer = writer(maxBytes = 60)
            repeat(2) { writer.write("start $start line $it") }
        }

        assertEquals(
            listOf("app-old.log", "app.log"),
            FileSystem.SYSTEM
                .list(logs)
                .map { it.name }
                .sorted(),
        )
        assertEquals(listOf("start 1 line 0", "start 1 line 1"), messages(logs / "app-old.log"))
        assertEquals(listOf("start 2 line 0", "start 2 line 1"), messages(logs / "app.log"))
    }

    @Test
    fun `the app goes on when the log can't be written and lines are written again later`() {
        FileSystem.SYSTEM.createDirectories(logs / "app.log")
        val writer = writer()
        writer.write("lost")

        FileSystem.SYSTEM.delete(logs / "app.log")
        writer.write("written")

        assertEquals(listOf("written"), messages(logs / "app.log"))
    }

    private fun writer(maxBytes: Long = 1_000) = FileLogWriter(logs, clock, maxBytes)

    private fun LogWriter.write(message: String) = log(Severity.Info, message, "app", throwable = null)

    private fun read(file: Path) = FileSystem.SYSTEM.read(file) { readUtf8() }

    private fun messages(file: Path) = read(file).lines().filter { it.isNotEmpty() }.map { it.substringAfter(" app ") }
}
