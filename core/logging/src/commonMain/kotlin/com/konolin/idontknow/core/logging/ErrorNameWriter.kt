package com.konolin.idontknow.core.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity

/**
 * Passes everything on to [target], but replaces an exception with its class name. SQLite and JSON errors quote the
 * values they failed on, and a cause or a stack trace repeats the message, so none of them may reach a file.
 */
internal class ErrorNameWriter(
    private val target: LogWriter,
) : LogWriter() {
    override fun isLoggable(
        tag: String,
        severity: Severity,
    ): Boolean = target.isLoggable(tag, severity)

    override fun log(
        severity: Severity,
        message: String,
        tag: String,
        throwable: Throwable?,
    ) {
        val text = if (throwable == null) message else "$message (${throwable::class.simpleName ?: "unnamed error"})"
        target.log(severity, text, tag, throwable = null)
    }
}
