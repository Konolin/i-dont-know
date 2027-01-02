package com.konolin.idontknow.core.location

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The button that the user taps to give the position away, once.
 *
 * On Android it is the system's own button, with its words "Use precise location" (ADR-0018), and [label] is not used.
 * Elsewhere it is a plain button that says [label].
 *
 * A tap calls [onAsk] where the app has to ask for the permission itself, if it still needs it. Where the system's
 * button asks by itself, [onAnswered] says afterwards whether the exact position may be read.
 */
@Composable
public expect fun LocationButton(
    label: String,
    onAsk: () -> Unit,
    onAnswered: (isPrecise: Boolean) -> Unit,
    modifier: Modifier = Modifier,
)

/** The button of a platform that has none of its own. */
@Composable
internal fun PlainLocationButton(
    label: String,
    onAsk: () -> Unit,
    modifier: Modifier,
) {
    Button(onClick = onAsk, modifier = modifier) { Text(label) }
}
