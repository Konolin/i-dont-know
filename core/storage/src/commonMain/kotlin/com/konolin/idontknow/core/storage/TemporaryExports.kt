package com.konolin.idontknow.core.storage

import co.touchlab.kermit.Logger
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path
import okio.SYSTEM

/** The export that waits in [ProtectedFiles.exportTemp] until the user has picked a place for it. */
public class TemporaryExports(
    private val files: ProtectedFiles,
    private val log: Logger,
) {
    /**
     * Writes a file that holds [encrypted] and returns where it is, or null if that isn't possible. Only encrypted
     * bytes belong here: data that is readable must not touch the disk.
     */
    public suspend fun write(encrypted: ByteArray): Path? =
        withContext(files.io) {
            val file = files.exportTemp / "export"
            answerStorageFailure(log, "write temporary export", failed = null) {
                files.prepare()
                FileSystem.SYSTEM.write(file) { write(encrypted) }
                file
            } ?: null.also { deleteAll() }
        }

    /** Deletes what [write] has written. What can't be deleted now is deleted at the next start. */
    public suspend fun delete(): Unit = withContext(files.io) { deleteAll() }

    /** [delete] without waiting for another thread: at the start it clears what an earlier run has left (AC-33). */
    public fun deleteAll(): Unit =
        answerStorageFailure(log, "delete temporary export", failed = Unit) {
            FileSystem.SYSTEM.deleteRecursively(files.exportTemp, mustExist = false)
        }
}
