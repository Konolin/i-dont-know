package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.ui.Modifier

internal actual fun Modifier.keptFromBackGesture(): Modifier = systemGestureExclusion()
