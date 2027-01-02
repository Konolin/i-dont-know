package com.konolin.idontknow.core.location

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

private val Limit = 30.seconds

/** A made-up place. */
private fun fix(accuracy: Double?) = Fix(12.5, 34.25, accuracy)

@OptIn(ExperimentalCoroutinesApi::class)
class FixesTest {
    private var listening = 0

    @Test
    fun `the fused provider is asked alone where it is on`() {
        assertEquals(listOf("fused"), providersToAsk { true })
    }

    @Test
    fun `without the fused provider the network and GPS are asked together`() {
        assertEquals(listOf("network", "gps"), providersToAsk { it != "fused" })
        assertEquals(listOf("gps"), providersToAsk { it == "gps" })
        assertEquals(emptyList(), providersToAsk { false })
    }

    @Test
    fun `AC-35 a report without a usable accuracy is not a position`() =
        runTest {
            val unusable =
                listOf(
                    fix(null),
                    fix(0.0),
                    fix(-1.0),
                    fix(Double.NaN),
                    fix(Double.POSITIVE_INFINITY),
                    Fix(91.0, 34.25, 8.0),
                    Fix(12.5, 181.0, 8.0),
                    Fix(Double.NaN, 34.25, 8.0),
                )

            unusable.forEach { assertEquals(PositionResult.Unavailable, firstValidFix(flowOf(it), Limit), "$it") }
            assertEquals(
                PositionResult.Position(12.5, 34.25, 8.0),
                firstValidFix(flowOf(fix(null), fix(8.0), fix(2.0)), Limit),
            )
        }

    @Test
    fun `the first usable report of any provider wins and ends the search`() =
        runTest {
            val slow = provider(after = 20, fix(5.0))
            val quick = provider(after = 2, fix(40.0))

            val result = firstValidFix(merge(slow, quick), Limit)

            assertEquals(PositionResult.Position(12.5, 34.25, 40.0), result)
            assertEquals(2_000, currentTime)
            assertEquals(0, listening)
        }

    @Test
    fun `AC-35 after the time limit the search ends without a position`() =
        runTest {
            val result = firstValidFix(provider(after = 31, fix(5.0)), Limit)

            assertEquals(PositionResult.Unavailable, result)
            assertEquals(30_000, currentTime)
            assertEquals(0, listening)
        }

    @Test
    fun `AC-35 a phone that has nothing to ask says so at once`() =
        runTest {
            assertEquals(PositionResult.Unavailable, firstValidFix(emptyFlow(), Limit))
            assertEquals(0, currentTime)
        }

    @Test
    fun `AC-36 a search that is cancelled stops listening`() =
        runTest {
            val search = async { firstValidFix(provider(after = 20, fix(5.0)), Limit) }
            runCurrent()
            assertEquals(1, listening)

            search.cancel()
            runCurrent()

            assertEquals(0, listening)
        }

    @Test
    fun `AC-38 a position says nothing of where it is when printed`() {
        assertEquals("Position(hidden)", PositionResult.Position(12.5, 34.25, 8.0).toString())
        assertEquals("Fix(hidden)", fix(8.0).toString())
    }

    /** A provider that reports [fix] after [after] seconds, and counts as [listening] until it is let go. */
    private fun provider(
        after: Int,
        fix: Fix,
    ): Flow<Fix> =
        callbackFlow {
            listening++
            launch {
                delay(after.seconds)
                trySend(fix)
            }
            awaitClose { listening-- }
        }

    @Test
    fun `the fused provider is only asked about from Android 12`() {
        assertEquals(false, hasProvider(FUSED_PROVIDER, sdk = 30))
        assertEquals(true, hasProvider(FUSED_PROVIDER, sdk = 31))
        assertEquals(true, hasProvider("gps", sdk = 29))
    }
}
