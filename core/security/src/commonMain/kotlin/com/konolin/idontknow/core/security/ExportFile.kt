package com.konolin.idontknow.core.security

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.Buffer
import kotlin.io.encoding.Base64

// Version 1 of the export file, byte for byte in docs/specs/000-addon-platform/plan.md (Export and delete). Files are
// kept for years, so nothing here may change: a new version gets its own classes.

internal const val KEY_ITERATIONS = 600_000
internal const val SALT_BYTES = 16
private const val VERSION = 1
private const val KDF_NAME = "PBKDF2-HMAC-SHA256"

/** Bounds for a file from anywhere, so a changed one can't keep the phone busy for hours. */
private val acceptedIterations = KEY_ITERATIONS..2_000_000
private const val MAX_HEADER_BYTES = 1024
private const val NONCE_BYTES = 12
private const val TAG_BYTES = 16

// Without debug info, because error messages would quote the file.
@OptIn(ExperimentalSerializationApi::class)
private val json = Json { exceptionsWithDebugInfo = false }

/** The part of the file anyone can read. No property has a default value, or it would be left out of the file. */
@Serializable
internal class ExportHeader(
    val fileFormatVersion: Int,
    val addonId: String,
    val kdf: KeyDerivation,
) {
    constructor(addonId: String, salt: ByteArray) :
        this(VERSION, addonId, KeyDerivation(KDF_NAME, KEY_ITERATIONS, Base64.encode(salt)))

    fun toBytes(): ByteArray = json.encodeToString(this).encodeToByteArray()
}

/** How the key is made from the passphrase. */
@Serializable
internal class KeyDerivation(
    val name: String,
    val iterations: Int,
    val salt: String,
)

/** An export file taken apart. */
internal class ExportFile(
    val addonId: String,
    val iterations: Int,
    val salt: ByteArray,
    /** Exactly as in the file, because the encryption also protects these bytes. */
    val header: ByteArray,
    /** Nonce, ciphertext and tag. */
    val encrypted: ByteArray,
)

internal fun writeExportFile(
    header: ByteArray,
    encrypted: ByteArray,
): ByteArray =
    Buffer()
        .writeInt(header.size)
        .write(header)
        .write(encrypted)
        .readByteArray()

/** Null if [bytes] isn't a version 1 export file. */
internal fun readExportFile(bytes: ByteArray): ExportFile? {
    val file = Buffer().write(bytes)
    val headerLength = if (file.size < Int.SIZE_BYTES) 0 else file.readInt()
    if (headerLength !in 1..MAX_HEADER_BYTES || file.size < headerLength + NONCE_BYTES + TAG_BYTES) return null

    val headerBytes = file.readByteArray(headerLength.toLong())
    return try {
        val header = json.decodeFromString<ExportHeader>(headerBytes.decodeToString())
        val salt = Base64.decode(header.kdf.salt)
        ExportFile(header.addonId, header.kdf.iterations, salt, headerBytes, encrypted = file.readByteArray())
            .takeIf {
                header.fileFormatVersion == VERSION &&
                    header.kdf.name == KDF_NAME &&
                    it.iterations in acceptedIterations &&
                    it.salt.size == SALT_BYTES
            }
    } catch (_: IllegalArgumentException) {
        // Not our JSON, or not Base64. Both throw this or a subclass of it.
        null
    }
}
