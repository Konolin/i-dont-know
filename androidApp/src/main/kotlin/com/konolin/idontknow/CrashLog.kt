package com.konolin.idontknow

import co.touchlab.kermit.Logger

private const val MAX_FRAMES = 12

/**
 * Notes a crash in the on-device log, then lets Android end the app as usual (ADR-0013). It writes the kinds of error
 * and where in the code it happened, never an error's message, which can quote what the user typed.
 */
internal fun logCrashes(log: Logger) {
    val system = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
        val causes = generateSequence(error) { it.cause }.take(MAX_FRAMES).toList()
        val kinds = causes.joinToString(" < ") { it.javaClass.name }
        val frames =
            causes.last().stackTrace.take(MAX_FRAMES).joinToString(" < ") {
                "${it.className}.${it.methodName}:${it.lineNumber}"
            }
        log.a { "crash: $kinds at $frames" }
        system?.uncaughtException(thread, error)
    }
}
