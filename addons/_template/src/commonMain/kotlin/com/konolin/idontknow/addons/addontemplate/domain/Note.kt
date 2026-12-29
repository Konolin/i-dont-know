package com.konolin.idontknow.addons.addontemplate.domain

import kotlin.jvm.JvmInline
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Note(
    val id: Uuid,
    val text: String,
    val createdAt: Instant,
)

/** What the user typed, once it is good enough to save: not blank and not too long. */
@JvmInline
value class NoteText private constructor(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 200

        /** Null if [input] can't be saved. */
        fun of(input: String): NoteText? =
            input.trim().takeIf { it.isNotEmpty() && it.length <= MAX_LENGTH }?.let(::NoteText)
    }
}
