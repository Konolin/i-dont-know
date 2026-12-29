package com.konolin.idontknow.core.security

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Which files are refused before a key is made. The accepted ones are tested in `ExportCipherTest`. */
class ExportFileTest {
    private val header = headerOf(fixedFile())
    private val shortest = ByteArray(12 + 16)

    @Test
    fun `a file cut off before the end of its tag is no export`() {
        assertNotNull(readExportFile(withHeader(header, shortest)))
        assertNull(readExportFile(withHeader(header, shortest.copyOf(12 + 15))))
        assertNull(readExportFile(ByteArray(0)))
        assertNull(readExportFile(ByteArray(3)))
    }

    @Test
    fun `a header may have 1 to 1024 bytes`() {
        val longId = "a".repeat(1024 - header.length + "bowel-tracker".length)
        assertEquals(longId, readExportFile(withHeader(header.replace("bowel-tracker", longId), shortest))?.addonId)
        assertNull(readExportFile(withHeader(header.replace("bowel-tracker", longId + "a"), shortest)))
        assertNull(readExportFile(withHeader("", shortest)))
        // As a signed number this length is negative.
        assertNull(readExportFile("ffffffff".hexToByteArray() + shortest))
    }

    @Test
    fun `iterations outside the bounds are refused so a file can't keep the phone busy`() {
        fun read(iterations: String) = readExportFile(withHeader(header.replace("600000", iterations), shortest))

        assertNull(read("599999"))
        assertEquals(2_000_000, read("2000000")?.iterations)
        assertNull(read("2000001"))
        assertNull(read("99999999999"))
    }

    @Test
    fun `a header of another kind is refused`() {
        listOf(
            header.replace(""""fileFormatVersion":1""", """"fileFormatVersion":2"""),
            header.replace("SHA256", "SHA1"),
            // 15 bytes, 17 bytes, and not Base64 at all.
            header.replace("AAECAwQFBgcICQoLDA0ODw==", "AAECAwQFBgcICQoLDA0O"),
            header.replace("AAECAwQFBgcICQoLDA0ODw==", "AAECAwQFBgcICQoLDA0ODxA="),
            header.replace("AAECAwQFBgcICQoLDA0ODw==", "!"),
            header.replace(""""addonId":"bowel-tracker",""", ""),
            header.dropLast(1),
        ).forEach { assertNull(readExportFile(withHeader(it, shortest)), it) }
    }
}
