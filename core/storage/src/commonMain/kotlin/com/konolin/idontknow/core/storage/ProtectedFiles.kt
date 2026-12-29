package com.konolin.idontknow.core.storage

import com.konolin.idontknow.core.addonapi.AddonId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import okio.FileSystem
import okio.Path
import okio.SYSTEM

/**
 * The one directory that holds everything the app stores: databases, the list of added addons, the log and unfinished
 * exports. Nothing is written anywhere else, so protecting [root] protects all of it (spec 000 AC-36).
 *
 * On Android [root] is app-private and excluded from backup by the manifest. While an iPhone is locked, reads and
 * writes here fail and work again after unlocking: they are errors, never empty data (ADR-0007).
 */
public class ProtectedFiles(
    /** An app-private directory that only this class fills. */
    public val root: Path,
    /** Runs everything that reads or writes files, so that no screen waits for the disk. */
    internal val io: CoroutineDispatcher,
) {
    /** Where the on-device log is written. */
    public val logs: Path = root / "logs"

    /** Where an encrypted export waits until the user has picked a place for it. */
    public val exportTemp: Path = root / "export-tmp"

    private val open = MutableStateFlow(emptyList<suspend () -> Unit>())

    internal val addedAddons: Path = root / "added-addons.json"
    private val databases: Path = root / "databases"

    /**
     * Creates the directories. Called at start before anything is written, and again before a file is created, so an
     * app that started on a full disk works once there is space.
     *
     * @throws okio.IOException if that isn't possible now.
     */
    public fun prepare() {
        listOf(root, logs, exportTemp, databases).forEach { FileSystem.SYSTEM.createDirectories(it) }
    }

    /**
     * Closes every file that is open under [root], without deleting anything. The app never needs it, because Android
     * ends the whole process; a test does, before it starts the app again on the same files.
     */
    public suspend fun close() {
        open.value.forEach { it() }
    }

    /** Runs [action] in [close]. */
    internal fun onClose(action: suspend () -> Unit) {
        open.update { it + action }
    }

    internal fun database(addon: AddonId): Path = databases / "$addon.db"

    /** The files SQLite and Room keep beside the database of [addon]: `-wal`, `-shm` and `.lck`. */
    internal fun databaseSiblings(addon: AddonId): List<Path> {
        val name = database(addon).name
        // An addon id has no dot, so another addon's file never starts like this.
        // `list` throws where `listOrNull` would say "none" and leave user data behind.
        if (!FileSystem.SYSTEM.exists(databases)) return emptyList()
        return FileSystem.SYSTEM
            .list(databases)
            .filter { it.name.startsWith("$name-") || it.name.startsWith("$name.") }
    }
}
