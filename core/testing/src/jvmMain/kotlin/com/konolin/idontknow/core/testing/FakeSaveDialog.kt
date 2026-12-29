package com.konolin.idontknow.core.testing

import com.konolin.idontknow.core.storage.DialogFileSaver
import com.konolin.idontknow.core.storage.PickedPlace
import com.konolin.idontknow.core.storage.SaveDialog
import okio.Buffer
import okio.FileSystem
import okio.ForwardingSink
import okio.IOException
import okio.Path
import okio.SYSTEM
import okio.Sink

/**
 * The phone's save dialog, with the user in front of it. Everything behind it is real: attach it to the app's
 * [DialogFileSaver]. After a restart of the app attach it to the new one.
 */
public class FakeSaveDialog : SaveDialog {
    /** The name suggested in the open dialog, or null if none is open. */
    @Volatile
    public var openWith: String? = null
        private set

    /** Whether the phone has a save dialog at all. */
    public var exists: Boolean = true

    override fun open(name: String): Boolean {
        if (exists) openWith = name
        return exists
    }

    /** The user picks [place], on a phone where [saver] is the running app's. */
    public fun pick(
        saver: DialogFileSaver,
        place: PickedPlace,
    ) {
        openWith = null
        saver.onPicked(place)
    }

    /** The user closes the dialog. */
    public fun cancel(saver: DialogFileSaver) {
        openWith = null
        saver.onPicked(null)
    }
}

/** A place on the phone outside the app, which is the file at [path]. */
public class FakePickedPlace(
    private val path: Path,
    /** After how many bytes the disk is full. */
    private val space: Long = Long.MAX_VALUE,
) : PickedPlace {
    override fun isEmpty(): Boolean = FileSystem.SYSTEM.metadata(path).size == 0L

    override fun write(): Sink =
        object : ForwardingSink(FileSystem.SYSTEM.sink(path)) {
            private var left = space

            override fun write(
                source: Buffer,
                byteCount: Long,
            ) {
                val fitting = minOf(left, byteCount)
                super.write(source, fitting)
                left -= fitting
                if (fitting < byteCount) throw IOException("disk full")
            }
        }

    override fun delete(): Unit = FileSystem.SYSTEM.delete(path)
}
