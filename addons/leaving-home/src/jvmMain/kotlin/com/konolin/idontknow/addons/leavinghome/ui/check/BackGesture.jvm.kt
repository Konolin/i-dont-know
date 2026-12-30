package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.ui.Modifier

// The desktop, which runs the tests, has no such gesture.
internal actual fun Modifier.keptFromBackGesture(): Modifier = this
