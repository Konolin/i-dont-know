package com.konolin.idontknow.core.location

import androidx.compose.runtime.Composable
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
    // Before Android 17 the library draws the button, and a tap goes to `onRequestPermissions`.
    SystemLocationButton(
        modifier = modifier,
        textType = LocationButtonTextType.UsePreciseLocation,
        onRequestPermissions = onAsk,
        onPermissionResult = onAnswered,
    )
}
