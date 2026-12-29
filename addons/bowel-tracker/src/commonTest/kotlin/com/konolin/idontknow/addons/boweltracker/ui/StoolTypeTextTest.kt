package com.konolin.idontknow.addons.boweltracker.ui

import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import kotlin.test.Test
import kotlin.test.assertEquals

/** The keys are the ones of the spec's table of texts. */
class StoolTypeTextTest {
    @Test
    fun `AC-89 every type has the texts that are numbered like it`() {
        StoolType.entries.forEach { type ->
            val key = "bowel_type_${type.number}"
            assertEquals(key, type.texts.name.key)
            assertEquals("${key}_looks", type.texts.looks.key)
            assertEquals("${key}_line", type.texts.line.key)
        }
    }
}
