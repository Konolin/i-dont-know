package com.konolin.idontknow.addons.boweltracker.domain

// Which ducks have moved in, and which of them sits on the toilet (AC-77, AC-81).

private const val ENTRIES_FOR_REGULAR = 10
private const val ENTRIES_FOR_VIP = 25
private const val ENTRIES_FOR_VETERAN = 50
private const val ENTRIES_FOR_GOLDEN = 100
private const val ENTRIES_FOR_FINAL_BOSS = 250

private val entryDucks =
    mapOf(
        Duck.CLASSIC to 0,
        Duck.REGULAR to ENTRIES_FOR_REGULAR,
        Duck.VIP to ENTRIES_FOR_VIP,
        Duck.VETERAN to ENTRIES_FOR_VETERAN,
        Duck.GOLDEN to ENTRIES_FOR_GOLDEN,
        Duck.FINAL_BOSS to ENTRIES_FOR_FINAL_BOSS,
    )

private val trophyDucks =
    mapOf(
        Duck.KING to Trophy.GHOST_WIPE,
        Duck.ZEN to Trophy.PERFECTLY_MID,
        Duck.ZOMBIE to Trophy.COMEBACK,
        Duck.CLOWN to Trophy.PLOT_TWIST,
        Duck.MUMMY to Trophy.ROCK_BOTTOM,
        Duck.WIZARD to Trophy.COMPLETIONIST,
        Duck.SPEEDRUNNER to Trophy.SPEEDRUN,
        Duck.KNIGHT to Trophy.SIDE_QUEST,
        Duck.SEQUEL to Trophy.SEQUEL,
        Duck.GHOST to Trophy.NOTHING_BURGER,
        Duck.DRAGON to Trophy.SLOW_LEARNER,
        Duck.FIREFIGHTER to Trophy.CLUTCH,
        Duck.BURGLAR to Trophy.AWAY_GAME,
        Duck.MANAGER to Trophy.ON_THE_CLOCK,
        Duck.PHILOSOPHER to Trophy.QUICK_SYNC,
        Duck.NIGHT_OWL to Trophy.THREE_AM,
        Duck.TOURIST to Trophy.FREQUENT_FLYER,
        Duck.ROCKET to Trophy.SAME_ME,
    )

/** The number of entries at which this duck moves in, or null if it comes with a [trophy]. */
val Duck.entriesNeeded: Int? get() = entryDucks[this]

/** The trophy this duck comes with, or null if it moves in by the number of entries. */
val Duck.trophy: Trophy? get() = trophyDucks[this]

/** The ducks that have moved in with [entries] entries, which make the trophies of [cabinet]. */
fun unlockedDucks(
    entries: Int,
    cabinet: Cabinet,
): Set<Duck> =
    Duck.entries
        .filter { duck ->
            val needed = duck.entriesNeeded
            if (needed != null) entries >= needed else duck.trophy?.let(cabinet::completion) != null
        }.toSet()

/** The duck that sits on the toilet: the chosen one, unless it isn't [unlocked] now (AC-81). */
fun shownDuck(
    chosen: Duck?,
    unlocked: Set<Duck>,
): Duck = chosen?.takeIf { it in unlocked } ?: Duck.CLASSIC
