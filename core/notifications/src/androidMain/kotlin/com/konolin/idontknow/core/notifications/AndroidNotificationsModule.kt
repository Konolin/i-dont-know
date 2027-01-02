package com.konolin.idontknow.core.notifications

import android.content.Context
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android's alarms and notifications. The app's activity attaches its prompt to the [ScreenNotificationPermission]
 * that this module binds, and its `Application` implements [NotificationHost]. [smallIcon] is the drawable that the
 * status bar shows.
 */
public fun androidNotificationsModule(
    context: Context,
    smallIcon: Int,
): Module =
    module {
        single<Alarms> { AndroidAlarms(context.applicationContext) }
        single<Notifications> { AndroidNotifications(context.applicationContext, smallIcon) }
        single {
            val notifications = get<Notifications>()
            ScreenNotificationPermission { notifications.areAllowed }
        }
        single<NotificationPermission> { get<ScreenNotificationPermission>() }
    }
