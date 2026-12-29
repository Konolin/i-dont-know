package com.konolin.idontknow.core.security

import platform.Foundation.NSString
import platform.Foundation.precomposedStringWithCanonicalMapping

@Suppress("CAST_NEVER_SUCCEEDS") // Kotlin's String is an NSString on iOS.
internal actual fun String.toNfc(): String = (this as NSString).precomposedStringWithCanonicalMapping
