package com.konolin.idontknow.core.notifications

/**
 * A notification of an addon. It is the same on the locked and the unlocked screen, so its texts name nothing the user
 * typed or recorded (ADR-0029).
 *
 * @property key What a tap on it opens, and what takes it away again.
 * @property channelId The group the user can switch off in the phone's settings.
 * @property channelName The name of that group there.
 * @property title The one line it says.
 * @property buttons What can be done from it, in order.
 */
public data class AppNotification(
    public val key: BackgroundKey,
    public val channelId: String,
    public val channelName: String,
    public val title: String,
    public val buttons: List<NotificationButton> = emptyList(),
)

/**
 * A button on a notification.
 *
 * @property label What it says.
 * @property key What it hands back.
 * @property opensApp Whether it takes the notification away and shows the app, through [BackgroundAddon.screensFor].
 * Otherwise it goes to [BackgroundAddon.button] and the app stays closed.
 */
public data class NotificationButton(
    public val label: String,
    public val key: BackgroundKey,
    public val opensApp: Boolean = false,
)

/** The notifications the app shows. */
public interface Notifications {
    /** Whether the app may show notifications at all: the user can refuse or switch off all of them. */
    public val areAllowed: Boolean

    /** Whether the user left the group with this [channelId] on, where all are allowed. */
    public fun isChannelOn(channelId: String): Boolean

    /** Shows [notification], in place of one with the same key. False if it can't be seen. */
    public fun show(notification: AppNotification): Boolean

    /** Takes away the notification with this [key], if it is still shown. */
    public fun cancel(key: BackgroundKey)

    /** Opens the phone's settings for the app's notifications. False if the phone has no such page. */
    public fun openSettings(): Boolean
}
