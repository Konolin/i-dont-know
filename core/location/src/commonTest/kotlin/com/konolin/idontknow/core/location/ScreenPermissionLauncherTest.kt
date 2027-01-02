package com.konolin.idontknow.core.location

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalCoroutinesApi::class)
class ScreenPermissionLauncherTest {
    private val launcher = ScreenPermissionLauncher()

    private class Prompt(
        var explains: Boolean = false,
    ) : PermissionPrompt {
        var shown = 0

        override fun wouldExplain() = explains

        override fun show() {
            shown++
        }
    }

    @Test
    fun `AC-30 and AC-31 an exact or a rough grant is told apart`() =
        runTest {
            assertEquals(
                LocationPermissionState.Granted(isPrecise = true),
                ask(Prompt(), answer(precise = true, approximate = true)),
            )
            assertEquals(
                LocationPermissionState.Granted(isPrecise = false),
                ask(Prompt(), answer(approximate = true)),
            )
        }

    @Test
    fun `AC-32 a refusal that the system would explain can be asked again`() =
        runTest {
            // The first refusal, and the second, which is for good from then on.
            assertEquals(LocationPermissionState.CanAsk, ask(Prompt(), answer(explains = true)))
            assertEquals(LocationPermissionState.CanAsk, ask(Prompt(explains = true), answer()))
        }

    @Test
    fun `AC-33 a refusal that the system explains neither before nor after is a block`() =
        runTest {
            assertEquals(LocationPermissionState.Blocked, ask(Prompt(), answer()))
        }

    @Test
    fun `a prompt that can't answer any more ends the wait without a block`() =
        runTest {
            assertEquals(LocationPermissionState.CanAsk, ask(Prompt(), null))
        }

    @Test
    fun `asking waits for a screen that can show the prompt`() =
        runTest {
            val prompt = Prompt()
            val earlier = Prompt()
            launcher.attach(earlier)
            launcher.detach(earlier)

            val asked = async { launcher.request() }
            runCurrent()
            assertFalse(asked.isCompleted)

            launcher.attach(prompt)
            // A screen that is gone takes nothing from the one that is there.
            launcher.detach(earlier)
            runCurrent()
            launcher.onAnswer(answer(precise = true))

            assertEquals(LocationPermissionState.Granted(isPrecise = true), asked.await())
            assertEquals(0 to 1, earlier.shown to prompt.shown)
        }

    @Test
    fun `a request that was given up does not get the answer of the next one`() =
        runTest {
            val prompt = Prompt()
            launcher.attach(prompt)
            val givenUp = async { launcher.request() }
            runCurrent()
            givenUp.cancel()
            runCurrent()

            launcher.onAnswer(answer())
            val next = async { launcher.request() }
            runCurrent()
            assertFalse(next.isCompleted)
            launcher.onAnswer(answer(precise = true))

            assertEquals(LocationPermissionState.Granted(isPrecise = true), next.await())
        }

    @Test
    fun `a second request waits for the first and then shows a prompt of its own`() =
        runTest {
            val prompt = Prompt()
            launcher.attach(prompt)
            val first = async { launcher.request() }
            val second = async { launcher.request() }
            runCurrent()
            assertEquals(1, prompt.shown)

            launcher.onAnswer(answer(approximate = true))
            runCurrent()
            assertEquals(LocationPermissionState.Granted(isPrecise = false), first.await())
            assertFalse(second.isCompleted)
            assertEquals(2, prompt.shown)

            launcher.onAnswer(answer(precise = true))
            assertEquals(LocationPermissionState.Granted(isPrecise = true), second.await())
        }

    private fun TestScope.ask(
        prompt: Prompt,
        answer: PermissionAnswer?,
    ): LocationPermissionState {
        launcher.attach(prompt)
        val asked = async { launcher.request() }
        runCurrent()
        launcher.onAnswer(answer)
        runCurrent()
        return asked.getCompleted()
    }

    private fun answer(
        precise: Boolean = false,
        approximate: Boolean = false,
        explains: Boolean = false,
    ) = PermissionAnswer(precise, approximate, explains)

    @Test
    fun `what Android reports is read as it was given`() {
        val rough = permissionAnswer(mapOf("fine" to false, "coarse" to true), "fine", "coarse", wouldExplain = true)

        assertEquals(PermissionAnswer(isPreciseGranted = false, isApproximateGranted = true, true), rough)
    }

    @Test
    fun `a request that Android broke off is no refusal`() {
        assertEquals(null, permissionAnswer(emptyMap(), "fine", "coarse", wouldExplain = false))
    }
}
