package com.konolin.idontknow.addons.boweltracker.domain

/** What the user can set for this addon. The defaults count until something is changed. */
data class BowelSettings(
    /** The duck the user chose, which may be locked again by now (AC-81). Null until one is chosen. */
    val duck: Duck? = null,
    val pay: PaySettings = PaySettings(),
    /** Whether a new entry starts with a guess of the minutes (AC-99). */
    val guessMinutes: Boolean = true,
)
