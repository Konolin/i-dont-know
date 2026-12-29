package com.konolin.idontknow.core.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.SYSTEM
import okio.buffer
import okio.use
import kotlin.time.Clock

private const val DEFAULT_MAX_BYTES = 256L * 1024

/**
 * Appends one line per message to `app.log` in [directory], which the shell passes in and creates. Lines are written
 * at once, so the last one before a crash is there.
 *
 * When the app starts with a log over [maxBytes], that file becomes `app-old.log` and replaces the one before it, so
 * the log never grows without end.
 */
public class FileLogWriter(
    private val directory: Path,
    private val clock: Clock = Clock.System,
    private val maxBytes: Long = DEFAULT_MAX_BYTES,
) : LogWriter() {
    private val file = directory / "app.log"

    init {
        ignoringFullDisk {
            val size = FileSystem.SYSTEM.metadataOrNull(file)?.size ?: 0
            if (size > maxBytes) FileSystem.SYSTEM.atomicMove(file, directory / "app-old.log")
        }
    }

    override fun log(
        severity: Severity,
        message: String,
        tag: String,
        throwable: Throwable?,
    ) {
        val line = "${clock.now()} $severity $tag ${message.replace('\n', ' ')}\n"
        ignoringFullDisk {
            FileSystem.SYSTEM
                .appendingSink(file)
                .buffer()
                .use { it.writeUtf8(line) }
        }
    }

    private inline fun ignoringFullDisk(write: () -> Unit) {
        try {
            write()
        } catch (_: IOException) {
            // smell-ok: this is the log, so nowhere is left to report it; the app goes on without
        }
    }
}
