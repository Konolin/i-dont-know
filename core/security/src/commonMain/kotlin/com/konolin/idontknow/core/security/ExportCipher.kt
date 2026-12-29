package com.konolin.idontknow.core.security

import com.konolin.idontknow.core.addonapi.AddonId

/**
 * Turns an addon's export into a file that opens on any phone with the passphrase alone, and back (ADR-0019, spec 000
 * AC-42 and AC-43). Both take about a second, on a background thread.
 */
public interface ExportCipher {
    /** The whole file for [json], or null if the phone's cryptography failed. Every call gives a different file. */
    public suspend fun encrypt(
        addon: AddonId,
        json: ByteArray,
        passphrase: Passphrase,
    ): ByteArray?

    /** Opens a [file] that may come from anywhere. */
    public suspend fun decrypt(
        file: ByteArray,
        passphrase: Passphrase,
    ): DecryptResult
}

/** Answer of [ExportCipher.decrypt]. */
public sealed interface DecryptResult {
    /** Written by this app, or by someone who knows the passphrase. The content still has to be checked. */
    public class Success(
        /** Whose export it is. It may be an addon this version of the app doesn't have. */
        public val addonId: String,
        /** What the addon exported. Personal data: keep it in memory only. */
        public val json: ByteArray,
    ) : DecryptResult

    /** Not a file of [ExportCipher.encrypt], or of a later version of the app. */
    public data object NotAnExport : DecryptResult

    /** The passphrase is wrong or the file was changed. Nothing can tell which. */
    public data object WrongPassphrase : DecryptResult

    /** The phone's cryptography failed before the passphrase could be tried. */
    public data object Failed : DecryptResult
}
