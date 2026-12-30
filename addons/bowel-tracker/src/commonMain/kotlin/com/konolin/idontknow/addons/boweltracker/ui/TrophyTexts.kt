package com.konolin.idontknow.addons.boweltracker.ui

import com.konolin.idontknow.addons.boweltracker.domain.Rarity
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_common
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_cursed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_epic
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_legendary
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rarity_rare
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am_text
import org.jetbrains.compose.resources.StringResource

/** What the trophy is called. */
internal val Trophy.nameText: StringResource
    get() =
        when (this) {
            Trophy.GHOST_WIPE -> Res.string.bowel_trophy_ghost_wipe
            Trophy.PERFECTLY_MID -> Res.string.bowel_trophy_perfectly_mid
            Trophy.COMEBACK -> Res.string.bowel_trophy_comeback
            Trophy.PLOT_TWIST -> Res.string.bowel_trophy_plot_twist
            Trophy.ROCK_BOTTOM -> Res.string.bowel_trophy_rock_bottom
            Trophy.COMPLETIONIST -> Res.string.bowel_trophy_completionist
            Trophy.SPEEDRUN -> Res.string.bowel_trophy_speedrun
            Trophy.SIDE_QUEST -> Res.string.bowel_trophy_side_quest
            Trophy.SEQUEL -> Res.string.bowel_trophy_sequel
            Trophy.NOTHING_BURGER -> Res.string.bowel_trophy_nothing_burger
            Trophy.SLOW_LEARNER -> Res.string.bowel_trophy_slow_learner
            Trophy.CLUTCH -> Res.string.bowel_trophy_clutch
            Trophy.AWAY_GAME -> Res.string.bowel_trophy_away_game
            Trophy.ON_THE_CLOCK -> Res.string.bowel_trophy_on_the_clock
            Trophy.QUICK_SYNC -> Res.string.bowel_trophy_quick_sync
            Trophy.THREE_AM -> Res.string.bowel_trophy_three_am
            Trophy.FREQUENT_FLYER -> Res.string.bowel_trophy_frequent_flyer
            Trophy.SAME_ME -> Res.string.bowel_trophy_same_me
        }

/** What it says once it is found. */
internal val Trophy.foundText: StringResource
    get() =
        when (this) {
            Trophy.GHOST_WIPE -> Res.string.bowel_trophy_ghost_wipe_text
            Trophy.PERFECTLY_MID -> Res.string.bowel_trophy_perfectly_mid_text
            Trophy.COMEBACK -> Res.string.bowel_trophy_comeback_text
            Trophy.PLOT_TWIST -> Res.string.bowel_trophy_plot_twist_text
            Trophy.ROCK_BOTTOM -> Res.string.bowel_trophy_rock_bottom_text
            Trophy.COMPLETIONIST -> Res.string.bowel_trophy_completionist_text
            Trophy.SPEEDRUN -> Res.string.bowel_trophy_speedrun_text
            Trophy.SIDE_QUEST -> Res.string.bowel_trophy_side_quest_text
            Trophy.SEQUEL -> Res.string.bowel_trophy_sequel_text
            Trophy.NOTHING_BURGER -> Res.string.bowel_trophy_nothing_burger_text
            Trophy.SLOW_LEARNER -> Res.string.bowel_trophy_slow_learner_text
            Trophy.CLUTCH -> Res.string.bowel_trophy_clutch_text
            Trophy.AWAY_GAME -> Res.string.bowel_trophy_away_game_text
            Trophy.ON_THE_CLOCK -> Res.string.bowel_trophy_on_the_clock_text
            Trophy.QUICK_SYNC -> Res.string.bowel_trophy_quick_sync_text
            Trophy.THREE_AM -> Res.string.bowel_trophy_three_am_text
            Trophy.FREQUENT_FLYER -> Res.string.bowel_trophy_frequent_flyer_text
            Trophy.SAME_ME -> Res.string.bowel_trophy_same_me_text
        }

/** How to find it, told while it isn't found. */
internal val Trophy.hintText: StringResource
    get() =
        when (this) {
            Trophy.GHOST_WIPE -> Res.string.bowel_trophy_ghost_wipe_hint
            Trophy.PERFECTLY_MID -> Res.string.bowel_trophy_perfectly_mid_hint
            Trophy.COMEBACK -> Res.string.bowel_trophy_comeback_hint
            Trophy.PLOT_TWIST -> Res.string.bowel_trophy_plot_twist_hint
            Trophy.ROCK_BOTTOM -> Res.string.bowel_trophy_rock_bottom_hint
            Trophy.COMPLETIONIST -> Res.string.bowel_trophy_completionist_hint
            Trophy.SPEEDRUN -> Res.string.bowel_trophy_speedrun_hint
            Trophy.SIDE_QUEST -> Res.string.bowel_trophy_side_quest_hint
            Trophy.SEQUEL -> Res.string.bowel_trophy_sequel_hint
            Trophy.NOTHING_BURGER -> Res.string.bowel_trophy_nothing_burger_hint
            Trophy.SLOW_LEARNER -> Res.string.bowel_trophy_slow_learner_hint
            Trophy.CLUTCH -> Res.string.bowel_trophy_clutch_hint
            Trophy.AWAY_GAME -> Res.string.bowel_trophy_away_game_hint
            Trophy.ON_THE_CLOCK -> Res.string.bowel_trophy_on_the_clock_hint
            Trophy.QUICK_SYNC -> Res.string.bowel_trophy_quick_sync_hint
            Trophy.THREE_AM -> Res.string.bowel_trophy_three_am_hint
            Trophy.FREQUENT_FLYER -> Res.string.bowel_trophy_frequent_flyer_hint
            Trophy.SAME_ME -> Res.string.bowel_trophy_same_me_hint
        }

/** "Rare" and so on. */
internal val Rarity.nameText: StringResource
    get() =
        when (this) {
            Rarity.COMMON -> Res.string.bowel_rarity_common
            Rarity.RARE -> Res.string.bowel_rarity_rare
            Rarity.EPIC -> Res.string.bowel_rarity_epic
            Rarity.LEGENDARY -> Res.string.bowel_rarity_legendary
            Rarity.CURSED -> Res.string.bowel_rarity_cursed
        }
