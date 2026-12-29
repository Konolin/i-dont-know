package com.konolin.idontknow.core.storage

import co.touchlab.kermit.Logger
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.SYSTEM
import okio.Sink
import okio.buffer
import okio.use

/** Opens the phone's save dialog. */
public fun interface SaveDialog {
    /** Shows the dialog and returns at once, or returns false if the phone has none. */
    public fun open(name: String): Boolean
}

/** Where the user wants a file. There is a file already: an older one, or an empty one that the dialog has made. */
public interface PickedPlace {
    /**
     * Whether the file that is there is empty.
     *
     * @throws IOException if it can't be reached.
     */
    public fun isEmpty(): Boolean

    /**
     * Empties the file that is there and writes a new one.
     *
     * @throws IOException if that isn't possible.
     */
    public fun write(): Sink

    /**
     * Removes what is there.
     *
     * @throws IOException if that isn't possible.
     */
    public fun delete()
}

/**
 * [UserFileSaver] for a phone where the app writes the file itself after the user picked a place, as on Android. The
 * dialog belongs to a screen that comes and goes, so the screen calls [attach], [detach] and [onPicked], all on the
 * main thread, as [save] must be too.
 */
public class DialogFileSaver(
    private val files: ProtectedFiles,
    private val log: Logger,
) : UserFileSaver {
    private val oneAtATime = Mutex()
    private var dialog: SaveDialog? = null

    /** The save that waits for the user. */
    private var waiting: Channel<PickedPlace?>? = null

    /** Keeps every one: each may have an empty file to delete. */
    private val lost = Channel<PickedPlace>(Channel.UNLIMITED)

    override val lostSaves: Flow<Unit> =
        lost.receiveAsFlow().map { place ->
            log.w { "save file: picked, but no save is waiting" }
            withContext(NonCancellable + files.io) { discard(place, isIncomplete = false) }
        }

    /** From now on [dialog] is the one to open. */
    public fun attach(dialog: SaveDialog) {
        this.dialog = dialog
    }

    /**
     * Forgets [dialog], unless another one was attached since. If its screen [isGoneForGood], the dialog can't answer
     * any more, and a save that waits for it is cancelled instead of blocking every later one.
     */
    public fun detach(
        dialog: SaveDialog,
        isGoneForGood: Boolean,
    ) {
        if (this.dialog !== dialog) return
        this.dialog = null
        if (isGoneForGood) onPicked(null)
    }

    /** The user answered the dialog, with null for no place. It may be the dialog of an earlier run of the app. */
    public fun onPicked(place: PickedPlace?) {
        val save = waiting
        waiting = null
        when {
            save != null -> save.trySend(place)
            place != null -> lost.trySend(place)
        }
    }

    override suspend fun save(
        file: Path,
        name: String,
    ): FileSaveResult =
        oneAtATime.withLock {
            // Also finds a place that was picked in the moment in which this save was given up.
            val answer = Channel<PickedPlace?>(capacity = 1) { place -> if (place != null) lost.trySend(place) }
            waiting = answer
            if (dialog?.open(name) != true) {
                waiting = null
                log.e { "save file: no dialog" }
                return FileSaveResult.FAILED
            }
            val place =
                try {
                    answer.receive()
                } finally {
                    if (waiting === answer) waiting = null
                    answer.cancel()
                } ?: return FileSaveResult.CANCELLED
            // Once there is a file at that place it gets all of its content, or goes away again.
            withContext(NonCancellable + files.io) { copy(file, place) }
        }

    private fun copy(
        file: Path,
        place: PickedPlace,
    ): FileSaveResult {
        var hasStarted = false
        val isComplete =
            answerStorageFailure(log, "save file", failed = false) {
                val size = FileSystem.SYSTEM.metadata(file).size
                val written =
                    FileSystem.SYSTEM.source(file).use { source ->
                        val sink = place.write()
                        hasStarted = true
                        sink.buffer().use { it.writeAll(source) }
                    }
                written == size
            }
        if (isComplete) return FileSaveResult.SAVED
        discard(place, isIncomplete = hasStarted)
        return FileSaveResult.FAILED
    }

    /**
     * Deletes what looks like a backup and isn't one: a file that was cut off, or the empty one that the dialog has
     * made. An older file that wasn't touched yet stays, because it may be the user's only backup.
     */
    private fun discard(
        place: PickedPlace,
        isIncomplete: Boolean,
    ) = answerStorageFailure(log, "delete incomplete file", failed = Unit) {
        if (isIncomplete || place.isEmpty()) place.delete()
    }
}
