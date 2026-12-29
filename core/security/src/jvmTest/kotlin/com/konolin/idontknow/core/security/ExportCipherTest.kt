package com.konolin.idontknow.core.security

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.StaticConfig
import com.konolin.idontknow.core.addonapi.AddonId
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ExportCipherTest {
    private val addon = AddonId("fake-addon-1")
    private val json = """{"formatVersion":1,"entries":[]}"""
    private val passphrase = passphrase("a made-up test passphrase")

    private val logged = mutableListOf<Severity>()
    private val writer =
        object : LogWriter() {
            override fun log(
                severity: Severity,
                message: String,
                tag: String,
                throwable: Throwable?,
            ) {
                logged += severity
            }
        }

    @Test
    fun `AC-42 the fixed file of ADR-0019 opens with the passphrase in either Unicode form`() =
        runTest {
            val composed = "caf\u00e9 \u0219i ap\u0103 rece"
            val decomposed = "cafe\u0301 s\u0326i apa\u0306 rece"

            listOf(composed, decomposed).forEach { typed ->
                val opened = assertIs<DecryptResult.Success>(cipher().decrypt(fixedFile(), passphrase(typed)))
                assertEquals("bowel-tracker", opened.addonId)
                assertEquals(json, opened.json.decodeToString())
            }
        }

    @Test
    fun `AC-42 what was encrypted opens again with the passphrase`() =
        runTest {
            val opened = assertIs<DecryptResult.Success>(cipher().decrypt(encrypt(), passphrase))

            assertEquals("fake-addon-1", opened.addonId)
            assertEquals(json, opened.json.decodeToString())
        }

    @Test
    fun `AC-42 another passphrase doesn't open the file`() =
        runTest {
            assertEquals(
                DecryptResult.WrongPassphrase,
                cipher().decrypt(encrypt(), passphrase("a made-up test passphrasf")),
            )
            assertFalse(Severity.Error in logged, "a typo is no error of the app")
        }

    @Test
    fun `AC-42 every file has its own salt and nonce`() =
        runTest {
            val first = encrypt()
            val second = encrypt()

            assertNotEquals(saltOf(first), saltOf(second))
            assertFalse(nonceOf(first).contentEquals(nonceOf(second)))
        }

    @Test
    fun `AC-43 the readable header holds only the version, the addon and how the key is made`() =
        runTest {
            val file = encrypt()

            val header = headerOf(file)
            assertEquals(
                """{"fileFormatVersion":1,"addonId":"fake-addon-1","kdf":{"name":"PBKDF2-HMAC-SHA256",""" +
                    """"iterations":600000,"salt":"${saltOf(file)}"}}""",
                header,
            )
            assertTrue(Regex("[A-Za-z0-9+/]{22}==").matches(saltOf(file)))
            assertFalse("formatVersion\":1,\"entries" in file.decodeToString())
        }

    @Test
    fun `a file that asks for more iterations opens too`() =
        runTest {
            assertIs<DecryptResult.Success>(cipher().decrypt(fileWithIterations(700_000), passphrase))
        }

    @Test
    fun `a changed file doesn't open`() =
        runTest {
            // Made here and not the fixed file, so that this fails when both sides forget to protect the header.
            val file = encrypt()

            // Another addon in the header: the file would be read as that addon's data.
            val renamed = withHeader(headerOf(file).replace("fake-addon-1", "fake-addon-2"), encryptedPartOf(file))
            assertEquals(DecryptResult.WrongPassphrase, cipher().decrypt(renamed, passphrase))

            val changedEnd = file.copyOf().also { it[it.lastIndex] = (it.last() + 1).toByte() }
            assertEquals(DecryptResult.WrongPassphrase, cipher().decrypt(changedEnd, passphrase))

            assertEquals(DecryptResult.WrongPassphrase, cipher().decrypt(file.copyOf(file.size - 1), passphrase))
        }

    @Test
    fun `a file that is no export is not blamed on the passphrase`() =
        runTest {
            val other = "Test file, not an export".encodeToByteArray()

            assertEquals(DecryptResult.NotAnExport, cipher().decrypt(other, passphrase))
        }

    /** Runs the real module on the test's own dispatcher. */
    private fun TestScope.cipher(): ExportCipher =
        koinApplication {
            modules(
                securityModule(StandardTestDispatcher(testScheduler)),
                module { single { Logger(StaticConfig(logWriterList = listOf(writer))) } },
            )
        }.koin.get()

    private suspend fun TestScope.encrypt(): ByteArray =
        assertNotNull(cipher().encrypt(addon, json.encodeToByteArray(), passphrase))

    /** As a later version of the app might make it, because the bounds leave room to raise the number. Not our code. */
    private fun fileWithIterations(iterations: Int): ByteArray {
        val header = headerOf(fixedFile()).replace("600000", "$iterations")
        val salt = ByteArray(16) { it.toByte() }
        val nonce = ByteArray(12)
        val key =
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(PBEKeySpec(passphrase.text.toCharArray(), salt, iterations, 256))
                .encoded
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        cipher.updateAAD(header.encodeToByteArray())
        return withHeader(header, nonce + cipher.doFinal(json.encodeToByteArray()))
    }

    private fun encryptedPartOf(file: ByteArray) = file.copyOfRange(4 + headerOf(file).length, file.size)

    private fun nonceOf(file: ByteArray) = encryptedPartOf(file).copyOf(12)
}
