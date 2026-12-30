package com.konolin.idontknow.addons.boweltracker.ui.stats

import com.konolin.idontknow.addons.boweltracker.domain.DuckMood
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.domain.stats.RatedPlace
import com.konolin.idontknow.addons.boweltracker.domain.stats.Tier
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_a
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_b
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_c
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_d
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_f
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_friends_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_s
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_work
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_a
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_b
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_c
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_d
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_f
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_mostly_evening
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_mostly_morning
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_mostly_night
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_mostly_noon
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_s
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_time_evening
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_time_morning
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_time_night
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_time_noon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class TierTextsTest {
    @Test
    fun `AC-112 the duck of a place is happy at the top and turns to the wall at the bottom`() {
        val looks = (Tier.entries + null).map { it.mood to it.turnsToTheWall }

        assertEquals(
            listOf(
                DuckMood.HAPPY to false,
                DuckMood.HAPPY to false,
                DuckMood.CALM to false,
                DuckMood.UNIMPRESSED to false,
                DuckMood.UNIMPRESSED to true,
                DuckMood.UNIMPRESSED to true,
                DuckMood.CALM to false,
            ),
            looks,
        )
    }

    @Test
    fun `AC-113 each tier has its name and a place without a rank says so`() {
        assertEquals(
            listOf(
                Res.string.bowel_tier_s,
                Res.string.bowel_tier_a,
                Res.string.bowel_tier_b,
                Res.string.bowel_tier_c,
                Res.string.bowel_tier_d,
                Res.string.bowel_tier_f,
                Res.string.bowel_tier_none,
            ),
            (Tier.entries + null).map { it.label },
        )
    }

    @Test
    fun `AC-113 each time of day has its words with and without a kind`() {
        assertEquals(
            listOf(
                Res.string.bowel_tier_mostly_morning to Res.string.bowel_tier_time_morning,
                Res.string.bowel_tier_mostly_noon to Res.string.bowel_tier_time_noon,
                Res.string.bowel_tier_mostly_evening to Res.string.bowel_tier_time_evening,
                Res.string.bowel_tier_mostly_night to Res.string.bowel_tier_time_night,
            ),
            TimeOfDay.entries.map { it.mostly to it.mostlyAt },
        )
    }

    @Test
    fun `AC-113 the judge has a line for each tier`() {
        val own = Place.Own(Uuid.random(), checkNotNull(PlaceName.of("Gym")))
        // 5, 4, 3, 2, 1 and 0 out of 5.
        val lines = listOf(10, 8, 6, 4, 2, 0).map { judgeLine(rated(own, halfPoints = it * 3)) }

        assertEquals(
            listOf(
                Res.string.bowel_judge_s,
                Res.string.bowel_judge_a,
                Res.string.bowel_judge_b,
                Res.string.bowel_judge_c,
                Res.string.bowel_judge_d,
                Res.string.bowel_judge_f,
            ),
            lines,
        )
    }

    @Test
    fun `AC-113 the built-in places have their own line once they are ranked`() {
        val ranked = PlaceTag.entries.map { judgeLine(rated(Place.BuiltIn(it), halfPoints = 30)) }
        val unranked = PlaceTag.entries.map { judgeLine(rated(Place.BuiltIn(it), halfPoints = 20, visits = 2)) }

        assertEquals(
            listOf(
                Res.string.bowel_judge_home,
                Res.string.bowel_judge_work,
                Res.string.bowel_judge_friends_home,
            ),
            ranked,
        )
        assertEquals(List(3) { Res.string.bowel_judge_none }, unranked)
        assertEquals(Res.string.bowel_judge_none, judgeLine(null))
    }

    private fun rated(
        place: Place,
        halfPoints: Int,
        visits: Int = 3,
    ) = RatedPlace(place, visits, halfPoints, minutes = null, kind = null, time = TimeOfDay.MORNING)
}
