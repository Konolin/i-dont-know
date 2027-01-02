package com.konolin.idontknow.core.notifications

import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Instant

/** A phone the app can't remind, as on a platform that has no alarms and notifications yet (iOS, DEC-0014). */
public fun noNotificationsModule(): Module =
    module {
        single<Alarms> { NoAlarms }
        single<Notifications> { NoNotifications }
        single<NotificationPermission> { NotificationPermission { false } }
    }

private object NoAlarms : Alarms {
    override val canBeExact: Boolean = false

    override val isExactUpToUser: Boolean = false

    override fun set(
        key: BackgroundKey,
        at: Instant,
        isExact: Boolean,
    ): Boolean = false

    override fun cancel(key: BackgroundKey): Unit = Unit

    override fun openExactSettings(): Boolean = false
}

private object NoNotifications : Notifications {
    override val areAllowed: Boolean = false

    override fun isChannelOn(channelId: String): Boolean = false

    override fun show(notification: AppNotification): Boolean = false

    override fun cancel(key: BackgroundKey): Unit = Unit

    override fun openSettings(): Boolean = false
}
