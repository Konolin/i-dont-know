package com.konolin.idontknow.addons.boweltracker.domain

import com.konolin.idontknow.addons.boweltracker.domain.EntryKind.EASY
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind.HARD
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind.LONG
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind.QUICK
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind.SPICY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DuckLineTest {
    @Test
    fun `AC-71 none and one kind have a line of their own`() {
        assertEquals(DuckLine.NoKind, kindLine(emptyList()))
        assertEquals(DuckLine.OneKind(SPICY), kindLine(listOf(SPICY)))
    }

    @Test
    fun `AC-71 a pair has the same line in both orders`() {
        assertEquals(DuckLine.TwoKinds(EASY, LONG), kindLine(listOf(EASY, LONG)))
        assertEquals(DuckLine.TwoKinds(EASY, LONG), kindLine(listOf(LONG, EASY)))
    }

    @Test
    fun `AC-71 for three and four kinds the two picked last count`() {
        assertEquals(DuckLine.TwoKinds(EASY, LONG), kindLine(listOf(SPICY, LONG, EASY)))
        assertEquals(DuckLine.TwoKinds(HARD, QUICK), kindLine(listOf(EASY, SPICY, QUICK, HARD)))
    }

    @Test
    fun `AC-71 five to seven kinds are many and eight are all`() {
        val all = EntryKind.entries
        assertEquals(DuckLine.ManyKinds, kindLine(all.take(5)))
        assertEquals(DuckLine.ManyKinds, kindLine(all.take(7)))
        assertEquals(DuckLine.AllKinds, kindLine(all.reversed()))
    }

    @Test
    fun `AC-70 the duck is unimpressed up to two and a half and happy at 5`() {
        val moods = (0..10).map { Rating.ofHalfPoints(it).duckMood }
        assertEquals(
            List(6) { DuckMood.UNIMPRESSED } + List(4) { DuckMood.CALM } + DuckMood.HAPPY,
            moods,
        )
        assertEquals(DuckMood.CALM, null.duckMood)
    }

    @Test
    fun `AC-70 the duck turns to the wall up to 1`() {
        assertEquals(listOf(0, 1, 2), (0..10).filter { Rating.ofHalfPoints(it).turnsDuckToWall })
        assertFalse(null.turnsDuckToWall)
    }
}
