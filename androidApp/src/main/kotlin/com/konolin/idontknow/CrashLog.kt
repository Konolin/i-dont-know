package com.konolin.idontknow

import co.touchlab.kermit.Logger

private const val MAX_CAUSES = 5
private const val MAX_FRAMES = 12

/**
 * Notes a crash in the on-device log, then lets Android end the app as usual (ADR-0013). Neither the log nor Android
 * gets an error's message, because it can quote what the user typed, and Android may share its crash reports if the
 * user allowed that for the whole phone.
 */
internal fun logCrashes(log: Logger) {
    val system = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
        val crash = Crash(error)
        try {
            log.a { crash.describe() }
        } finally {
            // Without this the app would hang instead of closing, for example when it is out of memory.
            system?.uncaughtException(thread, crash)
        }
    }
}

/** What may be known about [error]: the kinds of its causes, and where in the code the first one happened. */
private class Crash(
    error: Throwable,
) : RuntimeException(causes(error).joinToString(" < ") { it.javaClass.name }) {
    init {
        stackTrace = causes(error).last().stackTrace
    }

    fun describe(): String =
        "crash: $message at " +
            stackTrace.take(MAX_FRAMES).joinToString(" < ") { "${it.className}.${it.methodName}:${it.lineNumber}" }

    private companion object {
        fun causes(error: Throwable) = generateSequence(error) { it.cause }.take(MAX_CAUSES).toList()
    }
}
