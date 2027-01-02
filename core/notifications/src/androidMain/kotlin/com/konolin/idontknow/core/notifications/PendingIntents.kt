package com.konolin.idontknow.core.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

internal const val ACTION_ALARM = "com.konolin.idontknow.notifications.ALARM"
internal const val ACTION_BUTTON = "com.konolin.idontknow.notifications.BUTTON"

/** The key of the notification that a tap takes away. */
internal const val EXTRA_SHOWN = "shown"

// The identifier holds the key, and Android tells two of these apart by it, unlike by extras.
private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

/** What wakes [AlarmReceiver] with [key], for an alarm or for a button that leaves the app closed. */
internal fun broadcast(
    context: Context,
    action: String,
    key: BackgroundKey,
): PendingIntent {
    val intent = Intent(context, AlarmReceiver::class.java).setAction(action).setIdentifier(key.encode())
    return PendingIntent.getBroadcast(context, 0, intent, FLAGS)
}

/** What opens the app for [key] from the notification [shown]. */
internal fun open(
    context: Context,
    key: BackgroundKey,
    shown: BackgroundKey,
): PendingIntent {
    val intent =
        Intent(context, NotificationOpenActivity::class.java)
            .setIdentifier(key.encode())
            .putExtra(EXTRA_SHOWN, shown.encode())
    return PendingIntent.getActivity(context, 0, intent, FLAGS)
}
