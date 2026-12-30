package com.konolin.idontknow.addons.boweltracker.domain

/** How hard a trophy is to get, the rarest last (AC-74). It says nothing about other people. */
enum class Rarity { COMMON, RARE, EPIC, LEGENDARY, CURSED }

/** The three parts of the cabinet, each with six trophies (AC-64). */
enum class TrophySection { RATING, KIND, PLACE }

/** The trophies, in the order of the cabinet (AC-65). They are worked out from the entries and never stored. */
enum class Trophy(
    val section: TrophySection,
    val rarity: Rarity,
) {
    GHOST_WIPE(TrophySection.RATING, Rarity.EPIC),
    PERFECTLY_MID(TrophySection.RATING, Rarity.COMMON),
    COMEBACK(TrophySection.RATING, Rarity.RARE),
    PLOT_TWIST(TrophySection.RATING, Rarity.RARE),
    ROCK_BOTTOM(TrophySection.RATING, Rarity.CURSED),
    COMPLETIONIST(TrophySection.RATING, Rarity.LEGENDARY),
    SPEEDRUN(TrophySection.KIND, Rarity.RARE),
    SIDE_QUEST(TrophySection.KIND, Rarity.COMMON),
    SEQUEL(TrophySection.KIND, Rarity.COMMON),
    NOTHING_BURGER(TrophySection.KIND, Rarity.COMMON),
    SLOW_LEARNER(TrophySection.KIND, Rarity.EPIC),
    CLUTCH(TrophySection.KIND, Rarity.EPIC),
    AWAY_GAME(TrophySection.PLACE, Rarity.COMMON),
    ON_THE_CLOCK(TrophySection.PLACE, Rarity.EPIC),
    QUICK_SYNC(TrophySection.PLACE, Rarity.RARE),
    THREE_AM(TrophySection.PLACE, Rarity.RARE),
    FREQUENT_FLYER(TrophySection.PLACE, Rarity.LEGENDARY),
    SAME_ME(TrophySection.PLACE, Rarity.EPIC),
}
