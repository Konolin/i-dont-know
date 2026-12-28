package com.konolin.idontknow.core.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.StaticConfig
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Binds the app's one [Logger], which writes to [writers] and nowhere else: not to the system log, which other tools on
 * the phone can read, and never off the phone (ADR-0013).
 *
 * Log ids, states and kinds of error. Exceptions reach the writers as their class name only, because their messages can
 * quote what the user typed.
 */
public fun loggingModule(writers: List<LogWriter>): Module =
    module {
        single {
            Logger(
                config = StaticConfig(minSeverity = Severity.Info, logWriterList = writers.map(::ErrorNameWriter)),
                tag = "app",
            )
        }
    }
