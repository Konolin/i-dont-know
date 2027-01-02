package com.konolin.idontknow.core.notifications

import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import kotlin.time.Instant

/** Android's `AlarmManager`. The alarms wake the phone, also while it is idle. */
internal class AndroidAlarms(
    private val context: Context,
) : Alarms {
    private val manager = context.getSystemService(AlarmManager::class.java)

    override val canBeExact: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()

    override val isExactUpToUser: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    override fun set(
        key: BackgroundKey,
        at: Instant,
        isExact: Boolean,
    ): Boolean {
        val wake = broadcast(context, ACTION_ALARM, key)
        val time = at.toEpochMilliseconds()
        // The permission can go between the question and the call, and an inexact alarm needs none.
        val isSetExact =
            isExact &&
                canBeExact &&
                isTaken { manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, wake) }
        return isSetExact || isTaken { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, wake) }
    }

    /** Whether Android took the alarm that [setting] sets. */
    private fun isTaken(setting: () -> Unit): Boolean =
        try {
            setting()
            true
        } catch (_: SecurityException) {
            // smell-ok: the permission was taken away this moment; false says the alarm isn't set
            false
        } catch (_: IllegalStateException) {
            // smell-ok: Android refuses an app with very many alarms; false says the alarm isn't set
            false
        }

    override fun cancel(key: BackgroundKey) = manager.cancel(broadcast(context, ACTION_ALARM, key))

    override fun openExactSettings(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val page = Uri.fromParts("package", context.packageName, null)
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, page)
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            // smell-ok: a phone may lack the page, and false says that
            false
        }
    }
}
