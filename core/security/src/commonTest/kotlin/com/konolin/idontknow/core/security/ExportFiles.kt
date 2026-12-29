package com.konolin.idontknow.core.security

import kotlin.test.assertNotNull

/** The file of the test vector in ADR-0019. */
internal fun fixedFile(): ByteArray =
    withHeader(
        """{"fileFormatVersion":1,"addonId":"bowel-tracker","kdf":{"name":"PBKDF2-HMAC-SHA256","iterations":600000,""" +
            """"salt":"AAECAwQFBgcICQoLDA0ODw=="}}""",
        encrypted =
            (
                "a0a1a2a3a4a5a6a7a8a9aaab" +
                    "232a3db237230e8d124486c7337a88445d164a5c3bb00dca9bd021b3bd8df6bb165212b19ebe51a7c35e063837d6df3f"
            ).hexToByteArray(),
    )

/** [header] with its length in front of it, then [encrypted]. */
internal fun withHeader(
    header: String,
    encrypted: ByteArray,
): ByteArray {
    val length =
        header.length
            .toString(radix = 16)
            .padStart(8, '0')
            .hexToByteArray()
    return length + header.encodeToByteArray() + encrypted
}

/** The header of [file], for a header shorter than 256 bytes. */
internal fun headerOf(file: ByteArray): String = file.decodeToString(4, 4 + file[3].toUByte().toInt())

internal fun saltOf(file: ByteArray): String = headerOf(file).substringAfter(""""salt":"""").substringBefore('"')

internal fun passphrase(text: String): Passphrase = assertNotNull(Passphrase.of(text))
