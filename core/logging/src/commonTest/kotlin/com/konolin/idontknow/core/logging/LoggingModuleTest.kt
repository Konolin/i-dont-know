package com.konolin.idontknow.core.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class LoggingModuleTest {
    private val written = mutableListOf<String>()
    private val writer =
        object : LogWriter() {
            override fun log(
                severity: Severity,
                message: String,
                tag: String,
                throwable: Throwable?,
            ) {
                written += "$severity $tag $message $throwable"
            }
        }
    private val logger = koinApplication { modules(loggingModule(listOf(writer))) }.koin.get<Logger>()

    @Test
    fun `an exception is logged by its class name and never with its message or cause`() {
        val cause = IllegalStateException("Test note 1")

        logger.e(IllegalArgumentException("Test note 2", cause)) { "export failed: fake-addon-1" }

        assertEquals(listOf("Error app export failed: fake-addon-1 (IllegalArgumentException) null"), written)
    }

    @Test
    fun `a message without an exception is written unchanged and debug messages are left out`() {
        logger.d { "opened" }
        logger.i { "added: fake-addon-1" }

        assertEquals(listOf("Info app added: fake-addon-1 null"), written)
    }
}
