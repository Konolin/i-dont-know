package com.konolin.idontknow.core.testing

import com.konolin.idontknow.core.notifications.Alarms
import com.konolin.idontknow.core.notifications.AppNotification
import com.konolin.idontknow.core.notifications.BackgroundKey
import com.konolin.idontknow.core.notifications.NotificationPermission
import com.konolin.idontknow.core.notifications.Notifications
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Instant

/** An alarm as an addon set it. */
public data class SetAlarm(
    /** When it is to go off. */
    public val at: Instant,
    /** Whether the exact minute was asked for. */
    public val isExact: Boolean,
)

/** A phone's alarms, which a test reads. Nothing goes off by itself: the test calls the addon. */
public class FakeAlarms : Alarms {
    /** The alarms that are set now. */
    public val set: MutableMap<BackgroundKey, SetAlarm> = mutableMapOf()

    override var canBeExact: Boolean = true

    /** Whether the phone takes no more alarms. */
    public var isRefusing: Boolean = false

    /** How often the page for exact alarms was opened. */
    public var settingsOpened: Int = 0
        private set

    override fun set(
        key: BackgroundKey,
        at: Instant,
        isExact: Boolean,
    ): Boolean {
        if (isRefusing) return false
        set[key] = SetAlarm(at, isExact)
        return true
    }

    override fun cancel(key: BackgroundKey) {
        set.remove(key)
    }

    override fun openExactSettings(): Boolean {
        settingsOpened++
        return true
    }
}

/** A phone's notifications, which a test reads. It also answers the prompt for them. */
public class FakeNotifications :
    Notifications,
    NotificationPermission {
    /** The notifications that are shown now. */
    public val shown: MutableMap<BackgroundKey, AppNotification> = mutableMapOf()

    override var areAllowed: Boolean = true

    /** What the user answers when the prompt is shown. */
    public var answer: Boolean = true

    /** How often the prompt was shown. */
    public var prompts: Int = 0
        private set

    /** How often the app's settings for notifications were opened. */
    public var settingsOpened: Int = 0
        private set

    override fun show(notification: AppNotification): Boolean {
        if (!areAllowed) return false
        shown[notification.key] = notification
        return true
    }

    override fun cancel(key: BackgroundKey) {
        shown.remove(key)
    }

    override fun openSettings(): Boolean {
        settingsOpened++
        return true
    }

    override suspend fun request(): Boolean {
        if (areAllowed) return true
        prompts++
        areAllowed = answer
        return areAllowed
    }
}

/** Binds [alarms] and [notifications] as the phone's. */
public fun fakeNotificationsModule(
    alarms: FakeAlarms,
    notifications: FakeNotifications,
): Module =
    module {
        single<Alarms> { alarms }
        single<Notifications> { notifications }
        single<NotificationPermission> { notifications }
    }
