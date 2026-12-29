package com.konolin.idontknow.addons.addontemplate.domain

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface NoteRepository {
    /** The notes now and after every change. After [Notes.Failed] it ends: collect it again to try again. */
    val notes: Flow<Notes>

    /** Answers null when the note is saved. */
    suspend fun add(text: NoteText): AddonTemplateError?

    /** Answers null when the note is gone. */
    suspend fun delete(id: Uuid): AddonTemplateError?
}

sealed interface Notes {
    /** Newest first. */
    data class Loaded(
        val notes: List<Note>,
    ) : Notes

    /** The notes can't be read now. That isn't the same as having none. */
    data class Failed(
        val error: AddonTemplateError,
    ) : Notes
}

/** What can go wrong without being a bug. */
sealed interface AddonTemplateError {
    /** The database couldn't be read or written, for example because the phone is full. Nothing was changed. */
    data object StorageFailed : AddonTemplateError
}
