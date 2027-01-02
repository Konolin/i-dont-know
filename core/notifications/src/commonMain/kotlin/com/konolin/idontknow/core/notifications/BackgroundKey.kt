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

/** How many parts a key without a record has; one with a record has its id after them. */
private const val PARTS_WITHOUT_ID = 2

/** The key that [text] holds, or null if it isn't one. What comes from outside the code is not trusted. */
public fun decodeBackgroundKey(text: String?): BackgroundKey? {
    val parts = text?.split(SEPARATOR).orEmpty()
    val recordId = parts.getOrNull(PARTS_WITHOUT_ID)?.let { Uuid.parseOrNull(it) }
    val isShaped = parts.size == PARTS_WITHOUT_ID || (parts.size == PARTS_WITHOUT_ID + 1 && recordId != null)
    return if (isShaped) keyOrNull(parts.first(), parts[1], recordId) else null
}

private fun keyOrNull(
    addon: String,
    kind: String,
    recordId: Uuid?,
): BackgroundKey? =
    try {
        BackgroundKey(AddonId(addon), kind, recordId)
    } catch (_: IllegalArgumentException) {
        // smell-ok: null is the answer for text that is no key
        null
    }
