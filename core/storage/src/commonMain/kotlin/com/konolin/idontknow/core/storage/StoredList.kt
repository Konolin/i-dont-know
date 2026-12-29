package com.konolin.idontknow.core.storage

import androidx.datastore.core.okio.OkioSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import okio.BufferedSink
import okio.BufferedSource

/** Content of the file with the added addons. */
internal sealed interface StoredList {
    data class Ids(
        val ids: List<String>,
    ) : StoredList

    /** The file is there but isn't a list of texts. */
    data object Damaged : StoredList
}

/**
 * Reads and writes the list as a JSON array. A damaged file is a value, not an exception: DataStore would throw on
 * every later write too, and the user could never add an addon again.
 */
internal object StoredListSerializer : OkioSerializer<StoredList> {
    private val format = ListSerializer(String.serializer())

    override val defaultValue: StoredList = StoredList.Ids(emptyList())

    override suspend fun readFrom(source: BufferedSource): StoredList {
        val text = source.readUtf8()
        return try {
            StoredList.Ids(Json.decodeFromString(format, text))
        } catch (_: SerializationException) {
            StoredList.Damaged
        }
    }

    override suspend fun writeTo(
        t: StoredList,
        sink: BufferedSink,
    ) {
        // Only a change is ever written, and every change starts from a list.
        val ids = (t as? StoredList.Ids)?.ids.orEmpty()
        sink.writeUtf8(Json.encodeToString(format, ids))
    }
}
