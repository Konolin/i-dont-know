package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.ui.Modifier

/** A drag that starts here is not taken for the system's swipe back from the edge of the screen. */
internal expect fun Modifier.keptFromBackGesture(): Modifier
