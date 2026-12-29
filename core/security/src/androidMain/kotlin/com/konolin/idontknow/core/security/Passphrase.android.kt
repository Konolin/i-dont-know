package com.konolin.idontknow.core.security

import java.text.Normalizer

internal actual fun String.toNfc(): String = Normalizer.normalize(this, Normalizer.Form.NFC)
