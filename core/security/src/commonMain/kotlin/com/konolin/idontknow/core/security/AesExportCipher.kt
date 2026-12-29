package com.konolin.idontknow.core.security

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.AddonId
import dev.whyoleg.cryptography.BinarySize.Companion.bytes
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.algorithms.PBKDF2
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.random.CryptographyRandom
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

private const val KEY_BYTES = 32

/** AES-256-GCM with a key from PBKDF2, both done by the phone's own cryptography (ADR-0019). */
internal class AesExportCipher(
    private val dispatcher: CoroutineDispatcher,
    private val log: Logger,
) : ExportCipher {
    private val algorithms = CryptographyProvider.Default

    override suspend fun encrypt(
        addon: AddonId,
        json: ByteArray,
        passphrase: Passphrase,
    ): ByteArray? =
        withContext(dispatcher) {
            orNull(onError = { log.e(it) { "encrypt failed" } }) {
                val salt = CryptographyRandom.nextBytes(SALT_BYTES)
                val header = ExportHeader(addon.value, salt).toBytes()
                // Makes a new nonce for every call and puts it first, as the format wants it.
                val encrypted = key(passphrase, salt, KEY_ITERATIONS).cipher().encrypt(json, associatedData = header)
                writeExportFile(header, encrypted)
            }
        }

    override suspend fun decrypt(
        file: ByteArray,
        passphrase: Passphrase,
    ): DecryptResult =
        withContext(dispatcher) {
            val parts = readExportFile(file) ?: return@withContext DecryptResult.NotAnExport
            val key =
                orNull(onError = { log.e(it) { "make key failed" } }) { key(passphrase, parts.salt, parts.iterations) }
                    ?: return@withContext DecryptResult.Failed
            val json =
                // Nothing went wrong in the app, so this is no error in the log.
                orNull(onError = { log.i { "decrypt: wrong passphrase or changed file" } }) {
                    key.cipher().decrypt(parts.encrypted, associatedData = parts.header)
                }
            if (json == null) DecryptResult.WrongPassphrase else DecryptResult.Success(parts.addonId, json)
        }

    private suspend fun key(
        passphrase: Passphrase,
        salt: ByteArray,
        iterations: Int,
    ): AES.GCM.Key {
        val derivation = algorithms.get(PBKDF2).secretDerivation(SHA256, iterations, KEY_BYTES.bytes, salt)
        val bytes = derivation.deriveSecretToByteArray(passphrase.text.encodeToByteArray())
        return algorithms.get(AES.GCM).keyDecoder().decodeFromByteArray(AES.Key.Format.RAW, bytes)
    }

    // Every platform's cryptography throws its own types, also for a wrong key.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <R> orNull(
        onError: (Exception) -> Unit,
        block: suspend () -> R,
    ): R? =
        try {
            block()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            // smell-ok: the types differ, as said above
            onError(error)
            null
        }
}
