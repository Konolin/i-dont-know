package com.konolin.idontknow.core.notifications

import com.konolin.idontknow.core.addonapi.AddonId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.uuid.Uuid

private const val ID = "00000000-0000-0000-0000-000000000001"

class BackgroundKeyTest {
    @Test
    fun `AC-115 a key is read back with the addon and kind and id it was made of`() {
        val aboutARecord = BackgroundKey(AddonId("test-addon"), "test-kind", Uuid.parse(ID))
        val aboutNone = BackgroundKey(AddonId("test-addon"), "test-kind")

        assertEquals(aboutARecord, decodeBackgroundKey(aboutARecord.encode()))
        assertEquals(aboutNone, decodeBackgroundKey(aboutNone.encode()))
        // What the refusals below differ from by one thing each.
        assertEquals(aboutARecord, decodeBackgroundKey("test-addon/test-kind/$ID"))
        assertEquals(aboutNone, decodeBackgroundKey("test-addon/test-kind"))
    }

    @Test
    fun `AC-115 text that is not a key is refused`() {
        val refused =
            listOf(
                null,
                "",
                "test-addon",
                "test-addon/test-kind/$ID/more",
                "test-addon/test-kind/",
                "test-addon/test-kind/not-an-id",
                "test-addon/test-kind/${ID}0",
                "/test-kind",
                "Test Addon/test-kind",
                "test-addon/",
                "test-addon//$ID",
                "test-addon/Test-Kind",
                "test-addon/test kind",
                "test-addon/test-kind\n",
            )

        for (text in refused) assertNull(decodeBackgroundKey(text), "read as a key: $text")
    }

    @Test
    fun `a key whose text could not be read back cannot be built`() {
        assertFailsWith<IllegalArgumentException> { BackgroundKey(AddonId("test-addon"), "test/kind") }
        assertFailsWith<IllegalArgumentException> { BackgroundKey(AddonId("test-addon"), "") }
    }
}
