package com.konolin.idontknow.core.notifications

import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.core.addonapi.AddonId
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class NotificationHostTest {
    private class Addon : BackgroundAddon {
        val alarms = mutableListOf<BackgroundKey>()
        val buttons = mutableListOf<BackgroundKey>()

        override suspend fun reschedule(isAdded: Boolean) = error("Nothing is delivered this way")

        override suspend fun alarm(key: BackgroundKey) {
            alarms += key
        }

        override suspend fun button(key: BackgroundKey) {
            buttons += key
        }

        override suspend fun screensFor(key: BackgroundKey): List<NavKey> = error("Nothing is delivered this way")
    }

    private val first = Addon()
    private val second = Addon()

    private val host =
        object : NotificationHost {
            override fun backgroundAddon(id: AddonId): BackgroundAddon? =
                mapOf(AddonId("first-addon") to first, AddonId("second-addon") to second)[id]

            override suspend fun rescheduleAll() = error("Nothing is delivered this way")

            override fun opened(key: BackgroundKey) = error("Nothing is delivered this way")
        }

    private val key =
        BackgroundKey(AddonId("second-addon"), "test-kind", Uuid.parse("00000000-0000-0000-0000-000000000001"))

    @Test
    fun `an alarm reaches the alarm of the addon that its key names and no other`() =
        runTest {
            host.deliverAlarm(key.encode())

            assertEquals(listOf(key), second.alarms)
            assertEquals(emptyList(), second.buttons)
            assertEquals(emptyList(), first.alarms + first.buttons)
        }

    @Test
    fun `a button reaches the button of the addon that its key names and no other`() =
        runTest {
            host.deliverButton(key.encode())

            assertEquals(listOf(key), second.buttons)
            assertEquals(emptyList(), second.alarms)
            assertEquals(emptyList(), first.alarms + first.buttons)
        }

    @Test
    fun `AC-115 an addon that is gone and text that is not a key do nothing`() =
        runTest {
            for (text in listOf("gone-addon/test-kind", "second-addon/not a kind", "", null)) {
                host.deliverAlarm(text)
                host.deliverButton(text)
            }

            assertEquals(emptyList(), first.alarms + first.buttons + second.alarms + second.buttons)
        }
}
