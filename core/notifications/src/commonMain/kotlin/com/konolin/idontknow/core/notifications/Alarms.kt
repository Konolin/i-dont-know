package com.konolin.idontknow.core.notifications

import kotlin.time.Instant

/**
 * The phone's alarms. An alarm wakes the app at a time, also while it is closed, and hands its key to the addon's
 * [BackgroundAddon.alarm]. A restart of the phone forgets them all, so an addon sets them again in
 * [BackgroundAddon.reschedule].
 */
public interface Alarms {
    /** Whether the app may set alarms for the exact minute. */
    public val canBeExact: Boolean

    /** Whether the user decides that, on a page of the phone. Without one there is nothing to explain or to open. */
    public val isExactUpToUser: Boolean

    /**
     * Sets the alarm of [key] for [at], in place of an earlier one of the same key. With [isExact] it goes off on that
     * minute if [canBeExact] allows it, and otherwise around then, which can be an hour later or more.
     *
     * False if the phone didn't take it.
     */
    public fun set(
        key: BackgroundKey,
        at: Instant,
        isExact: Boolean,
    ): Boolean

    /** Takes back the alarm of [key], if there is one. */
    public fun cancel(key: BackgroundKey)

    /** Opens the phone's page where exact alarms are allowed. False if the phone has none. */
    public fun openExactSettings(): Boolean
}
