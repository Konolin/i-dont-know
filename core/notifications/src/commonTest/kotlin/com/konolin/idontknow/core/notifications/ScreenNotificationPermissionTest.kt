package com.konolin.idontknow.core.notifications

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ScreenNotificationPermissionTest {
    /** What the phone says. */
    private var isAllowed = false

    private val permission = ScreenNotificationPermission { isAllowed }

    private class Prompt : NotificationPrompt {
        var shown = 0

        override fun show() {
            shown++
        }
    }

    @Test
    fun `AC-96 an app that may show notifications already does not ask and needs no screen`() =
        runTest {
            isAllowed = true
            val prompt = Prompt()

            val withoutScreen = async { permission.request() }
            runCurrent()
            assertTrue(withoutScreen.isCompleted)
            assertTrue(withoutScreen.await())

            permission.attach(prompt)
            val withScreen = async { permission.request() }
            runCurrent()
            assertTrue(withScreen.isCompleted)
            assertTrue(withScreen.await())
            assertEquals(0, prompt.shown)
        }

    @Test
    fun `AC-96 the answer is what the phone says after the prompt`() =
        runTest {
            val prompt = Prompt()
            permission.attach(prompt)

            val refused = async { permission.request() }
            runCurrent()
            assertEquals(1, prompt.shown)
            assertFalse(refused.isCompleted)
            permission.onAnswer()
            assertFalse(refused.await())

            val allowed = async { permission.request() }
            runCurrent()
            assertEquals(2, prompt.shown)
            assertFalse(allowed.isCompleted)
            isAllowed = true
            permission.onAnswer()
            assertTrue(allowed.await())
        }

    @Test
    fun `AC-96 asking waits for a screen that can show the prompt`() =
        runTest {
            val earlier = Prompt()
            val prompt = Prompt()
            permission.attach(earlier)
            permission.detach(earlier)

            val asked = async { permission.request() }
            runCurrent()
            assertFalse(asked.isCompleted)

            permission.attach(prompt)
            // A screen that is gone takes nothing from the one that is there.
            permission.detach(earlier)
            runCurrent()
            assertEquals(0 to 1, earlier.shown to prompt.shown)

            // An open prompt still answers after its screen is no longer visible.
            permission.detach(prompt)
            isAllowed = true
            permission.onAnswer()
            assertTrue(asked.await())
        }

    @Test
    fun `AC-96 a phone that answers without showing a prompt is not waited for`() =
        runTest {
            permission.attach { permission.onAnswer() }

            val asked = async { permission.request() }
            runCurrent()

            assertTrue(asked.isCompleted)
            assertFalse(asked.await())
        }

    @Test
    fun `a request that was given up does not block or answer the next one`() =
        runTest {
            val prompt = Prompt()
            permission.attach(prompt)
            val givenUp = async { permission.request() }
            runCurrent()
            givenUp.cancel()
            runCurrent()

            // The answer to the prompt of the request that is gone.
            permission.onAnswer()
            val next = async { permission.request() }
            runCurrent()
            assertEquals(2, prompt.shown)
            assertFalse(next.isCompleted)

            isAllowed = true
            permission.onAnswer()
            assertTrue(next.await())
        }

    @Test
    fun `a second request waits for the first and then shows a prompt of its own`() =
        runTest {
            val prompt = Prompt()
            permission.attach(prompt)
            val first = async { permission.request() }
            val second = async { permission.request() }
            runCurrent()
            assertEquals(1, prompt.shown)

            // The first is broken off. That is no reason for the second to go without asking.
            permission.onAnswer()
            runCurrent()
            assertFalse(first.await())
            assertFalse(second.isCompleted)
            assertEquals(2, prompt.shown)

            isAllowed = true
            permission.onAnswer()
            assertTrue(second.await())
        }

    @Test
    fun `AC-96 a second request does not ask again once the first was allowed`() =
        runTest {
            val prompt = Prompt()
            permission.attach(prompt)
            val first = async { permission.request() }
            val second = async { permission.request() }
            runCurrent()

            isAllowed = true
            permission.onAnswer()
            runCurrent()

            assertTrue(first.await())
            assertTrue(second.isCompleted)
            assertTrue(second.await())
            assertEquals(1, prompt.shown)
        }
}
