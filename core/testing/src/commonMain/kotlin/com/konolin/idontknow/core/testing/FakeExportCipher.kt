package com.konolin.idontknow.core.testing

import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.security.DecryptResult
import com.konolin.idontknow.core.security.ExportCipher
import com.konolin.idontknow.core.security.Passphrase

/** A phone whose cryptography fails, which the real one never does on demand. Everything else uses the real cipher. */
public class FakeExportCipher : ExportCipher {
    override suspend fun encrypt(
        addon: AddonId,
        json: ByteArray,
        passphrase: Passphrase,
    ): ByteArray? = null

    override suspend fun decrypt(
        file: ByteArray,
        passphrase: Passphrase,
    ): DecryptResult = DecryptResult.NotAnExport
}
