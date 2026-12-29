package com.konolin.idontknow.core.storage

import kotlinx.coroutines.flow.Flow
import okio.Path

/** Puts a file where the user wants it, through the phone's own save dialog. The only way a file leaves the app. */
public interface UserFileSaver {
    /**
     * Says that a place was picked for a [save] that is no longer waiting, because the phone had stopped the app behind
     * the dialog. Nothing was saved there. Collect this from the start of the app: only then is
     * the empty file that the dialog has made there deleted too.
     */
    public val lostSaves: Flow<Unit>

    /**
     * Asks the user for a place, suggesting [name], and copies [file] there. A file that is already there is replaced.
     * [file] itself is left alone.
     */
    public suspend fun save(
        file: Path,
        name: String,
    ): FileSaveResult
}

/** Answer of [UserFileSaver.save]. */
public enum class FileSaveResult {
    /** The whole file is where the user wanted it. */
    SAVED,

    /** The user closed the dialog. */
    CANCELLED,

    /** The file isn't there, or not all of it. What had been written was deleted, if the phone allowed that. */
    FAILED,
}
