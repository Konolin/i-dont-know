package com.konolin.idontknow.core.notifications

import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle

/**
 * Where a tap on a notification lands. It is not exported, so no other app can open a screen this way; it hands the key
 * on inside the process and shows the app, whose launcher activity reads nothing of what it is started with (spec 004
 * AC-115).
 */
internal class NotificationOpenActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val host = application as? NotificationHost
        val keys = intent.identifier?.split(SHOWN_SEPARATOR).orEmpty()
        val key = decodeBackgroundKey(keys.firstOrNull())
        if (host != null && key != null) {
            // A tap on a button doesn't take the notification away by itself.
            decodeBackgroundKey(keys.getOrNull(1))?.let { shown ->
                getSystemService(NotificationManager::class.java).cancel(shown.encode(), NOTIFICATION_ID)
            }
            host.opened(key)
            // As the home screen starts it, which names no package: with one, Android would not see that the app is
            // open already and would put a second copy of it on top.
            packageManager
                .getLaunchIntentForPackage(packageName)
                ?.let { startActivity(it.setPackage(null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        finish()
    }
}
