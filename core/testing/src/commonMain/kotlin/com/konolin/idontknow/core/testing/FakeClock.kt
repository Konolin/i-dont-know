package com.konolin.idontknow.core.testing

import kotlin.time.Clock
import kotlin.time.Instant

/** A clock that stands still until a test moves it. */
public class FakeClock(
    /** The time it shows. */
    public var time: Instant,
) : Clock {
    override fun now(): Instant = time
}
