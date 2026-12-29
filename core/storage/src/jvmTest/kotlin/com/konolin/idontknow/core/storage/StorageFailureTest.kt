package com.konolin.idontknow.core.storage

import androidx.sqlite.SQLiteException
import co.touchlab.kermit.Logger
import co.touchlab.kermit.StaticConfig
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import okio.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StorageFailureTest {
    private val log = Logger(StaticConfig(logWriterList = emptyList()))
    private val expected = listOf(SQLiteException("refused"), IOException("disk full"))

    @Test
    fun `a refusal of the database or the disk becomes the answer`() {
        assertEquals("fine", answerStorageFailure(log, "test", failed = "failed") { "fine" })
        expected.forEach { error ->
            assertEquals("failed", answerStorageFailure(log, "test", failed = "failed") { throw error })
        }
    }

    @Test
    fun `observing shows what was read before the refusal and then the failure`() =
        runTest {
            expected.forEach { error ->
                val observed =
                    flow {
                        emit("fine")
                        throw error
                    }

                assertEquals(listOf("fine", "failed"), observed.answerStorageFailure(log, "test", "failed").toList())
            }
        }

    @Test
    fun `a bug is not hidden`() =
        runTest {
            val bug = IllegalStateException("bug")

            assertFailsWith<IllegalStateException> {
                answerStorageFailure(log, "test", failed = "failed") { throw bug }
            }
            assertFailsWith<IllegalStateException> {
                flow<String> { throw bug }.answerStorageFailure(log, "test", "failed").toList()
            }
        }
}
