package com.konolin.idontknow.core.notifications

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** An alarm has gone off, or a button that leaves the app closed was tapped. */
internal class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val host = context.applicationContext as? NotificationHost ?: return
        when (intent.action) {
            ACTION_ALARM -> inBackground { host.deliverAlarm(intent.identifier) }
            ACTION_BUTTON -> inBackground { host.deliverButton(intent.identifier) }
        }
    }
}

/** What the phone says when alarms have to be set again (spec 004 AC-95, AC-98). */
private val RESCHEDULE =
    setOf(
        Intent.ACTION_BOOT_COMPLETED,
        Intent.ACTION_TIME_CHANGED,
        Intent.ACTION_TIMEZONE_CHANGED,
        Intent.ACTION_MY_PACKAGE_REPLACED,
        AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
    )

internal class SystemReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val host = context.applicationContext as? NotificationHost ?: return
        if (intent.action in RESCHEDULE) inBackground { host.rescheduleAll() }
    }
}

/** Keeps the process alive until [work] is done. */
private fun BroadcastReceiver.inBackground(work: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
        try {
            work()
        } finally {
            pending.finish()
        }
    }
}
