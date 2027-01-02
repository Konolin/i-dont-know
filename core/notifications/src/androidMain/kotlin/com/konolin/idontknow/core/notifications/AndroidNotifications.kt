package com.konolin.idontknow.core.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.provider.Settings

/** A key names its notification, so one number serves them all. */
internal const val NOTIFICATION_ID = 0

/** Android's `NotificationManager`, with [smallIcon] for the status bar. */
internal class AndroidNotifications(
    private val context: Context,
    private val smallIcon: Int,
) : Notifications {
    private val manager = context.getSystemService(NotificationManager::class.java)

    override val areAllowed: Boolean get() = manager.areNotificationsEnabled()

    // A group that doesn't exist yet is on once it is made.
    override fun isChannelOn(channelId: String): Boolean =
        manager.getNotificationChannel(channelId)?.importance != NotificationManager.IMPORTANCE_NONE

    override fun show(notification: AppNotification): Boolean {
        if (!areAllowed) return false
        manager.createNotificationChannel(
            NotificationChannel(
                notification.channelId,
                notification.channelName,
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val isOn = isChannelOn(notification.channelId)
        if (isOn) manager.notify(notification.key.encode(), NOTIFICATION_ID, build(notification))
        return isOn
    }

    private fun build(notification: AppNotification): Notification {
        val builder =
            Notification
                .Builder(context, notification.channelId)
                .setSmallIcon(smallIcon)
                .setContentTitle(notification.title)
                .setCategory(Notification.CATEGORY_REMINDER)
                // The same words on a locked screen, which is why they name nothing (ADR-0029).
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(open(context, notification.key, shown = notification.key))
                .setAutoCancel(true)
        notification.buttons.forEach { button ->
            val tap =
                if (button.opensApp) {
                    open(context, button.key, shown = notification.key)
                } else {
                    broadcast(context, ACTION_BUTTON, button.key)
                }
            builder.addAction(Notification.Action.Builder(null as Icon?, button.label, tap).build())
        }
        return builder.build()
    }

    override fun cancel(key: BackgroundKey) = manager.cancel(key.encode(), NOTIFICATION_ID)

    override fun openSettings(): Boolean {
        val intent =
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            // smell-ok: a phone may lack the page, and false says that
            false
        }
    }
}
