package com.konolin.idontknow.core.security

import kotlin.jvm.JvmInline

/** What locks an export file. It is never stored or logged, and `toString` hides it. */
@JvmInline
public value class Passphrase private constructor(
    /** In Unicode NFC, so the same words typed on another phone give the same key. */
    internal val text: String,
) {
    override fun toString(): String = "Passphrase(hidden)"

    /** Makes a [Passphrase] from what the user typed. */
    public companion object {
        /** In characters as Unicode counts them: an emoji of one code point is one (spec 000 AC-39, AC-42). */
        public const val MIN_LENGTH: Int = 15

        /** Null if [input] is too short. */
        public fun of(input: String): Passphrase? {
            val text = input.toNfc()
            // A code point outside the basic plane is two chars, of which the second is a low surrogate.
            val length = text.count { !it.isLowSurrogate() }
            return if (length >= MIN_LENGTH) Passphrase(text) else null
        }
    }
}

/** The text in Unicode NFC. Every platform has this, but not in common Kotlin. */
internal expect fun String.toNfc(): String
