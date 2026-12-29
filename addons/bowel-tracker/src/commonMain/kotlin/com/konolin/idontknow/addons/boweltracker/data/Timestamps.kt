package com.konolin.idontknow.addons.boweltracker.data

import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** Now, but always later than [previous], also when the phone's clock was set back since (AC-25, AC-40). */
internal fun Clock.nowAfter(previous: Instant): Instant = maxOf(now(), previous + 1.milliseconds)
