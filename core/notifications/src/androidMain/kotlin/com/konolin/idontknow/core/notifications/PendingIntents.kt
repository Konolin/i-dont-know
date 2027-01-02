package com.konolin.idontknow.core.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

internal const val ACTION_ALARM = "com.konolin.idontknow.notifications.ALARM"
internal const val ACTION_BUTTON = "com.konolin.idontknow.notifications.BUTTON"

/** Between the two keys of [open]'s identifier. No key holds it. */
internal const val SHOWN_SEPARATOR = " "

// The identifier holds the keys, and Android tells two of these apart by it, unlike by extras.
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

/** What opens the app for [key] from the notification [shown], which the tap takes away. */
internal fun open(
    context: Context,
    key: BackgroundKey,
    shown: BackgroundKey,
): PendingIntent {
    // Both in the identifier: two notifications may open the same screen, and each takes itself away.
    val intent =
        Intent(context, NotificationOpenActivity::class.java)
            .setIdentifier(key.encode() + SHOWN_SEPARATOR + shown.encode())
    return PendingIntent.getActivity(context, 0, intent, FLAGS)
}
