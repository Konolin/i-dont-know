package com.konolin.idontknow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.app_title
import org.jetbrains.compose.resources.stringResource

/**
 * The whole app, shared by Android and iOS. For now an empty screen with the app's name, which proves that Compose and
 * string resources work on both; the shell with its bars and navigation replaces it in 000 T4.
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = stringResource(Res.string.app_title))
            }
        }
    }
}
