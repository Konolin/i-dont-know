package com.konolin.idontknow.core.storage

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.konolin.idontknow.core.addonapi.AddonId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.SYSTEM

/**
 * Owns the database of one addon: the only thing that opens it, and the only thing that deletes it. A repository takes
 * the holder and never keeps the database or a DAO, because both are closed when the user erases the addon's data.
 *
 * The file is created by the first [write] and by nothing else, so an addon that was never used, or was erased, has no
 * file, whoever asks. [read] and [observe] answer with their `empty` value until then.
 *
 * Bind it with `single(named("<addon id>"))`: Koin ignores the type argument, so two unnamed holders would replace each
 * other.
 *
 * [builder] makes the Room builder for a path, normally
 * `addonDatabaseBuilder(path, <Name>DatabaseConstructor::initialize)` with the addon's migrations. The holder adds the
 * bundled SQLite driver, the same on every phone.
 *
 * Failures of SQLite or the file system are thrown; the repository maps them to the addon's own error type.
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class AddonDatabaseHolder<T : RoomDatabase>(
    private val addon: AddonId,
    private val files: ProtectedFiles,
    private val builder: (path: String) -> RoomDatabase.Builder<T>,
) {
    /** Held while the database is opened or deleted. A call waits here while [closeAndDelete] runs. */
    private val gate = Mutex()
    private var open: T? = null

    /** Calls and observed queries that are using the database now. */
    private val users = MutableStateFlow(0)

    /** Counts how often the file was created or deleted, so that [observe] knows when to look again. */
    private val fileChanges = MutableStateFlow(0)

    init {
        files.onClose(::close)
    }

    /** Whether the addon has a database file. Never creates one. */
    public suspend fun exists(): Boolean = withContext(files.io) { gate.withLock { fileExists() } }

    /**
     * Runs [query] on the database, or answers [empty] if there is no file yet. Don't call the holder from inside
     * [query]: a delete that waits for it would wait forever.
     */
    public suspend fun <R> read(
        empty: R,
        query: suspend (T) -> R,
    ): R =
        withContext(files.io) {
            val database = gate.withLock { if (fileExists()) enter() else null }
            if (database == null) empty else leaveAfter { query(database) }
        }

    /**
     * Runs [change] on the database, creating the file if needed. Several statements that belong together go in one
     * `withWriteTransaction`. Don't call the holder from inside [change].
     */
    public suspend fun <R> write(change: suspend (T) -> R): R =
        withContext(files.io) {
            var isNew = false
            val database =
                gate.withLock {
                    isNew = !fileExists()
                    files.prepare()
                    enter()
                }
            try {
                leaveAfter { change(database) }
            } finally {
                // Only now is the file really there: Room creates it with the first statement, not when it is built.
                if (isNew) fileChanges.update { it + 1 }
            }
        }

    /**
     * Follows [query]: [empty] while there is no file, then whatever the query emits, and [empty] again after the
     * addon's data is erased.
     */
    public fun <R> observe(
        empty: R,
        query: (T) -> Flow<R>,
    ): Flow<R> =
        fileChanges
            .flatMapLatest {
                flow {
                    val database = gate.withLock { if (fileExists()) enter() else null }
                    if (database == null) emit(empty) else leaveAfter { emitAll(query(database)) }
                }
            }.flowOn(files.io)

    /**
     * Waits for running calls, closes the database and deletes every file of it. The next [write] starts an empty one.
     * Safe to call again after a failure, and when there is no file.
     *
     * @throws okio.IOException if a file can't be deleted.
     */
    public suspend fun closeAndDelete(): Unit =
        withContext(files.io) {
            gate.withLock {
                closeDatabase()
                // The database itself goes last: while it is there, exists() still says so and the user can try again.
                (files.databaseSiblings(addon) + files.database(addon)).forEach { path ->
                    FileSystem.SYSTEM.delete(path, mustExist = false)
                }
            }
        }

    private suspend fun close() = gate.withLock { closeDatabase() }

    /** Call it with [gate] held. */
    private suspend fun closeDatabase() {
        // Observers leave the old database on this, and then wait at the gate until its files are gone.
        fileChanges.update { it + 1 }
        users.first { it == 0 }
        open?.close()
        open = null
    }

    private fun fileExists() = FileSystem.SYSTEM.exists(files.database(addon))

    /**
     * Opens the database if needed and counts one more user. Call it with [gate] held, then [leaveAfter] with nothing
     * that suspends in between: a call cancelled there would count as a user for ever, and block every delete.
     */
    private fun enter(): T {
        val database = open ?: openDatabase().also { open = it }
        users.update { it + 1 }
        return database
    }

    private suspend fun <R> leaveAfter(block: suspend () -> R): R =
        try {
            block()
        } finally {
            users.update { it - 1 }
        }

    private fun openDatabase(): T =
        builder(files.database(addon).toString())
            .setDriver(BundledSQLiteDriver())
            .build()
}
