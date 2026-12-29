package com.konolin.idontknow.addons.boweltracker.ui.form

import com.konolin.idontknow.addons.boweltracker.domain.Rating

/** The number as the app writes it: "3" or "3.5", with a dot on every phone (AC-18). */
internal fun Rating.asNumber(): String = if (halfPoints % 2 == 0) "${halfPoints / 2}" else "${halfPoints / 2}.5"
