package com.konolin.idontknow.addons.boweltracker

import java.util.TimeZone

/**
 * Runs [block] as on a phone set to [timeZoneId]. The time zone is a setting of the phone that the app asks the system
 * for, so a screen test says which one it means and never takes the computer's.
 */
fun withPhoneIn(
    timeZoneId: String,
    block: () -> Unit,
) {
    val before = TimeZone.getDefault()
    TimeZone.setDefault(TimeZone.getTimeZone(timeZoneId))
    try {
        block()
    } finally {
        TimeZone.setDefault(before)
    }
}
