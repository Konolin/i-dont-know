package com.konolin.idontknow

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.StaticConfig
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class CrashLogTest {
    private val before = Thread.getDefaultUncaughtExceptionHandler()
    private val written = mutableListOf<String>()
    private val seenByAndroid = mutableListOf<Throwable>()
    private val crash = IllegalStateException("Test note 1", IllegalArgumentException("Test note 2"))

    @AfterTest
    fun restore() = Thread.setDefaultUncaughtExceptionHandler(before)

    @Test
    fun `a crash is noted with its kinds and place and nobody gets a message`() {
        crashWith { message -> written += message }

        assertContains(
            written.single(),
            "crash: java.lang.IllegalStateException < java.lang.IllegalArgumentException at ",
        )
        assertContains(written.single(), "com.konolin.idontknow.CrashLogTest")
        val everything = written.single() + seenByAndroid.single().stackTraceToString()
        assertFalse("Test note" in everything, everything)
    }

    @Test
    fun `Android still ends the app when the note can't be written`() {
        assertFailsWith<OutOfMemoryError> { crashWith { throw OutOfMemoryError() } }

        assertEquals(1, seenByAndroid.size)
    }

    private fun crashWith(write: (String) -> Unit) {
        Thread.setDefaultUncaughtExceptionHandler { _, error -> seenByAndroid += error }
        val writer =
            object : LogWriter() {
                override fun log(
                    severity: Severity,
                    message: String,
                    tag: String,
                    throwable: Throwable?,
                ) = write(message)
            }
        logCrashes(Logger(StaticConfig(logWriterList = listOf(writer))))
        Thread.getDefaultUncaughtExceptionHandler()?.uncaughtException(Thread.currentThread(), crash)
    }
}
