package com.konolin.idontknow.core.location

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** See the declaration. */
@Composable
public actual fun LocationButton(
    label: String,
    onAsk: () -> Unit,
    onAnswered: (isPrecise: Boolean) -> Unit,
    modifier: Modifier,
): Unit = PlainLocationButton(label, onAsk, modifier)
