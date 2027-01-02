package com.konolin.idontknow.core.location

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.locationbutton.compose.LocationButtonTextType
import androidx.core.locationbutton.compose.LocationButton as SystemLocationButton

/** See the declaration. */
@Composable
public actual fun LocationButton(
    label: String,
    onAsk: () -> Unit,
    onAnswered: (isPrecise: Boolean) -> Unit,
    modifier: Modifier,
) {
    var isBroken by remember { mutableStateOf(false) }
    if (isBroken) {
        // The system couldn't show its button, which only Android 17 and later ask it to: ours asks instead.
        PlainLocationButton(label, onAsk, modifier)
    } else {
        // Before Android 17 the library draws the button, and a tap goes to `onRequestPermissions`.
        SystemLocationButton(
            modifier = modifier,
            textType = LocationButtonTextType.UsePreciseLocation,
            onRequestPermissions = onAsk,
            onError = { isBroken = true },
            onPermissionResult = onAnswered,
        )
    }
}
