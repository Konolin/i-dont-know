package com.konolin.idontknow

import androidx.compose.ui.window.ComposeUIViewController
import org.koin.core.KoinApplication
import platform.UIKit.UIViewController

/** Hosts [App] for the Swift wrapper in `iosApp`. PascalCase because Swift reads it like a type. */
@Suppress("ktlint:standard:function-naming", "FunctionNaming")
fun MainViewController(
    shell: KoinApplication,
    version: String,
): UIViewController = ComposeUIViewController { App(shell, version) }
