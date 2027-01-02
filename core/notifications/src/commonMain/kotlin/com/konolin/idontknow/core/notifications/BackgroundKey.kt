package com.konolin.idontknow.core.notifications

import com.konolin.idontknow.core.addonapi.AddonId
import kotlin.uuid.Uuid

private val kind = Regex("[a-z]+(-[a-z]+)*")

private const val SEPARATOR = "/"

/**
 * All that an alarm, a notification or a button carries: which addon it is for, what it is about and, if it is about
 * one record, that record's id. Never anything the user typed (ADR-0029).
 *
 * @property addon The addon that gets it back.
 * @property kind A word the addon chose, in lowercase kebab-case, such as `reminder`.
 * @property recordId The id of the record it is about, or null.
 */
public data class BackgroundKey(
    public val addon: AddonId,
    public val kind: String,
    public val recordId: Uuid? = null,
) {
    init {
        require(
            com.konolin.idontknow.core.notifications.kind
                .matches(kind),
        ) { "Kinds are lowercase kebab-case: $kind" }
    }

    /** The key as one piece of text, which [decodeBackgroundKey] reads back. */
    public fun encode(): String = listOfNotNull(addon.value, kind, recordId?.toString()).joinToString(SEPARATOR)
}

/** The key that [text] holds, or null if it isn't one. What comes from outside the code is not trusted. */
public fun decodeBackgroundKey(text: String?): BackgroundKey? {
    val parts = text?.split(SEPARATOR)
    if (parts == null || parts.size !in 2..3) return null
    val id = parts.getOrNull(2)
    val recordId = id?.let { Uuid.parseOrNull(it) }
    if (id != null && recordId == null) return null
    return try {
        BackgroundKey(AddonId(parts[0]), parts[1], recordId)
    } catch (_: IllegalArgumentException) {
        // smell-ok: null is the answer for text that is no key
        null
    }
}
