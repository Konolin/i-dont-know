package com.konolin.idontknow.addons.boweltracker.ui.stats

import com.konolin.idontknow.addons.boweltracker.domain.DuckMood
import com.konolin.idontknow.addons.boweltracker.domain.Place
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
import org.jetbrains.compose.resources.StringResource

// What the tier list says about a tier and about a place (AC-112, AC-113).

/** The name of the tier, or that there is none yet. */
internal val Tier?.label: StringResource
    get() =
        when (this) {
            Tier.S -> Res.string.bowel_tier_s
            Tier.A -> Res.string.bowel_tier_a
            Tier.B -> Res.string.bowel_tier_b
            Tier.C -> Res.string.bowel_tier_c
            Tier.D -> Res.string.bowel_tier_d
            Tier.F -> Res.string.bowel_tier_f
            null -> Res.string.bowel_tier_none
        }

/** How the small duck of a place in this tier looks; without a rank it is calm. */
internal val Tier?.mood: DuckMood
    get() =
        when (this) {
            Tier.S, Tier.A -> DuckMood.HAPPY
            Tier.B, null -> DuckMood.CALM
            Tier.C, Tier.D, Tier.F -> DuckMood.UNIMPRESSED
        }

internal val Tier?.turnsToTheWall: Boolean get() = this == Tier.D || this == Tier.F

/** What the judge says while [place] is the one shown, or without any. */
internal fun judgeLine(place: RatedPlace?): StringResource {
    val tier = place?.tier ?: return Res.string.bowel_judge_none
    // The built-in places have a line of their own.
    return (place.place as? Place.BuiltIn)?.tag?.judgeLine ?: tier.judgeLine
}

private val PlaceTag.judgeLine: StringResource
    get() =
        when (this) {
            PlaceTag.HOME -> Res.string.bowel_judge_home
            PlaceTag.WORK -> Res.string.bowel_judge_work
            PlaceTag.FRIENDS_HOME -> Res.string.bowel_judge_friends_home
        }

private val Tier.judgeLine: StringResource
    get() =
        when (this) {
            Tier.S -> Res.string.bowel_judge_s
            Tier.A -> Res.string.bowel_judge_a
            Tier.B -> Res.string.bowel_judge_b
            Tier.C -> Res.string.bowel_judge_c
            Tier.D -> Res.string.bowel_judge_d
            Tier.F -> Res.string.bowel_judge_f
        }

/** "Mostly %1$s, in the morning", for the kind that most visits have. */
internal val TimeOfDay.mostly: StringResource
    get() =
        when (this) {
            TimeOfDay.MORNING -> Res.string.bowel_tier_mostly_morning
            TimeOfDay.NOON -> Res.string.bowel_tier_mostly_noon
            TimeOfDay.EVENING -> Res.string.bowel_tier_mostly_evening
            TimeOfDay.NIGHT -> Res.string.bowel_tier_mostly_night
        }

/** "Mostly in the morning", for a place where no visit has a kind. */
internal val TimeOfDay.mostlyAt: StringResource
    get() =
        when (this) {
            TimeOfDay.MORNING -> Res.string.bowel_tier_time_morning
            TimeOfDay.NOON -> Res.string.bowel_tier_time_noon
            TimeOfDay.EVENING -> Res.string.bowel_tier_time_evening
            TimeOfDay.NIGHT -> Res.string.bowel_tier_time_night
        }
