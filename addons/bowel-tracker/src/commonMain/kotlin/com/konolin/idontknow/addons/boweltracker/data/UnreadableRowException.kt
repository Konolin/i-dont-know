package com.konolin.idontknow.addons.boweltracker.data

import okio.IOException

/**
 * A stored row holds something this version of the app never writes. Leaving the row out would also leave it out of the
 * backup without anybody noticing, so reading fails as a whole, like a damaged file (AC-50).
 */
internal class UnreadableRowException(
    /** Which column is wrong. Never what is in it, because this may end up in a log. */
    column: String,
) : IOException("Unreadable: $column")

/** [value], or the failure that [column] can't be read. */
internal fun <T : Any> readable(
    column: String,
    value: T?,
): T = value ?: throw UnreadableRowException(column)
