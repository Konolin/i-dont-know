package com.konolin.idontknow.core.addonapi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AddonIdTest {
    @Test
    fun `a kebab-case id is kept as written`() {
        assertEquals("bowel-tracker", AddonId("bowel-tracker").value)
        assertEquals("meals2", AddonId("meals2").value)
    }

    @Test
    fun `an id that could change a file path or an export header is refused`() {
        listOf("", "Meals", "meal tracker", "../meals", "meals/", "meals.db", "-meals", "meals-", "a--b", "meals\"")
            .forEach { id -> assertFailsWith<IllegalArgumentException>(id) { AddonId(id) } }
    }
}
