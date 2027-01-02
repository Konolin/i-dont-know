package com.konolin.idontknow.core.notifications

import com.konolin.idontknow.core.addonapi.AddonId

/**
 * How what the phone starts by itself reaches the app. There is no global Koin, so the app's `Application` implements
 * this (ADR-0029).
 */
public interface NotificationHost {
    /** The addon with this [id], or null if the app has none or it does nothing in the background. */
    public fun backgroundAddon(id: AddonId): BackgroundAddon?

    /**
     * The phone restarted, its time or zone changed, the app was updated or exact alarms were allowed. Android says
     * nothing when they are refused again; the next start of the app finds that out.
     */
    public suspend fun rescheduleAll()

    /** The user tapped a notification or a button that shows the app, which comes up next. */
    public fun opened(key: BackgroundKey)
}

/** Hands the alarm that carries [encoded] to its addon. An alarm of an addon that is gone does nothing. */
public suspend fun NotificationHost.deliverAlarm(encoded: String?) {
    val key = decodeBackgroundKey(encoded) ?: return
    backgroundAddon(key.addon)?.alarm(key)
}

/** Hands the button that carries [encoded] to its addon. */
public suspend fun NotificationHost.deliverButton(encoded: String?) {
    val key = decodeBackgroundKey(encoded) ?: return
    backgroundAddon(key.addon)?.button(key)
}
