package com.konolin.idontknow.core.storage

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import okio.IOException
import okio.Sink
import okio.sink

/** The document at [uri], which Android's save dialog has created. */
public class PickedDocument(
    private val resolver: ContentResolver,
    private val uri: Uri,
) : PickedPlace {
    override fun isEmpty(): Boolean =
        ask {
            // Reads instead of asking for the size, which a cloud drive may not know.
            resolver.openInputStream(uri)?.use { it.read() == -1 } ?: false
        }

    override fun write(): Sink =
        ask {
            // "wt" also cuts off a longer file that was there. "w" may leave its end.
            resolver.openOutputStream(uri, "wt")?.sink() ?: throw IOException("nothing to write to")
        }

    override fun delete(): Unit =
        ask {
            if (!DocumentsContract.deleteDocument(resolver, uri)) throw IOException("not deleted")
        }

    /** Another app answers, for example a cloud drive, and what it throws arrives here as any kind of exception. */
    @Suppress("TooGenericExceptionCaught")
    private fun <R> ask(block: () -> R): R =
        try {
            block()
        } catch (error: RuntimeException) {
            throw IOException("the app that owns the place failed", error)
        }
}
