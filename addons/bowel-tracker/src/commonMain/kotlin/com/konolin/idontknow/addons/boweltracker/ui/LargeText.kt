package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

private const val LARGE_TEXT = 1.3f

/** Whether the phone's text is so large that things beside each other have to go below each other (AC-60). */
@Composable
internal fun hasLargeText(): Boolean = LocalDensity.current.fontScale > LARGE_TEXT
