package com.konolin.idontknow.addons.addontemplate.data

import kotlinx.serialization.Serializable

internal const val FORMAT_VERSION = 1

/**
 * The export file of format version 1. Once released it never changes; a new format gets its own classes.
 *
 * No property has a default value: a value equal to its default would be left out of the file, and the import rejects a
 * file with a missing key.
 */
@Serializable
internal class NotesExportV1(
    val formatVersion: Int,
    val notes: List<NoteExportV1>,
)

@Serializable
internal class NoteExportV1(
    val id: String,
    val text: String,
    /** Milliseconds since 1970, UTC, like every time here. */
    val createdAt: Long,
    val updatedAt: Long,
)

internal fun NoteEntity.toExport() =
    NoteExportV1(
        id = id.toString(),
        text = text,
        createdAt = createdAt.toEpochMilliseconds(),
        updatedAt = updatedAt.toEpochMilliseconds(),
    )
