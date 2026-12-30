package com.konolin.idontknow.addons.boweltracker.ui.drawing

import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.kindLine
import kotlin.test.Test
import kotlin.test.assertEquals

/** The keys are the ones of the spec's table of texts. */
class DuckLineTextTest {
    @Test
    fun `AC-71 every kind and every pair of kinds has the text that is named after it`() {
        val kinds = EntryKind.entries
        kinds.forEachIndexed { index, first ->
            assertEquals("bowel_line_${first.inKey}", kindLine(listOf(first)).text.key)
            kinds.drop(index + 1).forEach { second ->
                assertEquals("bowel_line_${first.inKey}_${second.inKey}", kindLine(listOf(second, first)).text.key)
            }
        }
    }

    @Test
    fun `AC-70 every rating has its own text`() {
        val keys = (0..10).map { DuckLine.ForRating(checkNotNull(Rating.ofHalfPoints(it))).text.key }
        assertEquals((0..10).map { "bowel_rating_$it" }, keys)
    }

    @Test
    fun `AC-59 and AC-71 the lines that no kind or rating names have their own text`() {
        // Each duck has a greeting of its own.
        val hellos = Duck.entries.map { "bowel_duck_${it.name.lowercase()}_hello" }
        assertEquals(hellos, Duck.entries.map { DuckLine.Hello(it).text.key })
        assertEquals("bowel_line_ask", DuckLine.Ask.text.key)
        assertEquals("bowel_line_none", DuckLine.NoKind.text.key)
        assertEquals("bowel_line_many", DuckLine.ManyKinds.text.key)
        assertEquals("bowel_line_all", DuckLine.AllKinds.text.key)
    }

    @Test
    fun `AC-87 every number of minutes has the line for its range up to and including its end`() {
        val expected =
            mapOf(
                1 to "bowel_sat_line_2",
                2 to "bowel_sat_line_2",
                3 to "bowel_sat_line_5",
                5 to "bowel_sat_line_5",
                6 to "bowel_sat_line_10",
                10 to "bowel_sat_line_10",
                11 to "bowel_sat_line_15",
                15 to "bowel_sat_line_15",
                16 to "bowel_sat_line_25",
                25 to "bowel_sat_line_25",
                26 to "bowel_sat_line_more",
                180 to "bowel_sat_line_more",
            )
        assertEquals(expected, expected.keys.associateWith(::keyAfter))
    }

    private fun keyAfter(minutes: Int) = DuckLine.ForMinutes(checkNotNull(Minutes.of(minutes))).text.key

    private val EntryKind.inKey get() = name.lowercase()
}
