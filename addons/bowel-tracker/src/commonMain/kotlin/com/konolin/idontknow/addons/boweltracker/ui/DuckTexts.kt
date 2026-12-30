package com.konolin.idontknow.addons.boweltracker.ui

import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.Rarity
import com.konolin.idontknow.addons.boweltracker.domain.trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_burglar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_burglar_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_burglar_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_clown
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_clown_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_clown_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_dragon
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_dragon_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_dragon_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_final_boss
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_final_boss_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_final_boss_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_firefighter
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_firefighter_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_firefighter_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_ghost
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_ghost_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_ghost_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_golden
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_golden_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_golden_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_king
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_king_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_king_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_knight
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_knight_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_knight_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_manager
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_manager_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_manager_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_mummy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_mummy_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_mummy_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_night_owl
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_night_owl_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_night_owl_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_philosopher
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_philosopher_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_philosopher_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_regular
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_regular_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_regular_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_rocket
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_rocket_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_rocket_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_sequel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_sequel_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_sequel_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_speedrunner
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_speedrunner_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_speedrunner_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_tourist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_tourist_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_tourist_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_veteran
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_veteran_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_veteran_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_vip
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_vip_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_vip_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_wizard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_wizard_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_wizard_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zen
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zen_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zen_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zombie
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zombie_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zombie_text
import org.jetbrains.compose.resources.StringResource

// The rows of the spec's table "Text of the ducks".

internal val Duck.nameText: StringResource
    get() =
        when (this) {
            Duck.CLASSIC -> Res.string.bowel_duck_classic
            Duck.REGULAR -> Res.string.bowel_duck_regular
            Duck.VIP -> Res.string.bowel_duck_vip
            Duck.VETERAN -> Res.string.bowel_duck_veteran
            Duck.GOLDEN -> Res.string.bowel_duck_golden
            Duck.FINAL_BOSS -> Res.string.bowel_duck_final_boss
            Duck.KING -> Res.string.bowel_duck_king
            Duck.ZEN -> Res.string.bowel_duck_zen
            Duck.ZOMBIE -> Res.string.bowel_duck_zombie
            Duck.CLOWN -> Res.string.bowel_duck_clown
            Duck.MUMMY -> Res.string.bowel_duck_mummy
            Duck.WIZARD -> Res.string.bowel_duck_wizard
            Duck.SPEEDRUNNER -> Res.string.bowel_duck_speedrunner
            Duck.KNIGHT -> Res.string.bowel_duck_knight
            Duck.SEQUEL -> Res.string.bowel_duck_sequel
            Duck.GHOST -> Res.string.bowel_duck_ghost
            Duck.DRAGON -> Res.string.bowel_duck_dragon
            Duck.FIREFIGHTER -> Res.string.bowel_duck_firefighter
            Duck.BURGLAR -> Res.string.bowel_duck_burglar
            Duck.MANAGER -> Res.string.bowel_duck_manager
            Duck.PHILOSOPHER -> Res.string.bowel_duck_philosopher
            Duck.NIGHT_OWL -> Res.string.bowel_duck_night_owl
            Duck.TOURIST -> Res.string.bowel_duck_tourist
            Duck.ROCKET -> Res.string.bowel_duck_rocket
        }

internal val Duck.aboutText: StringResource
    get() =
        when (this) {
            Duck.CLASSIC -> Res.string.bowel_duck_classic_text
            Duck.REGULAR -> Res.string.bowel_duck_regular_text
            Duck.VIP -> Res.string.bowel_duck_vip_text
            Duck.VETERAN -> Res.string.bowel_duck_veteran_text
            Duck.GOLDEN -> Res.string.bowel_duck_golden_text
            Duck.FINAL_BOSS -> Res.string.bowel_duck_final_boss_text
            Duck.KING -> Res.string.bowel_duck_king_text
            Duck.ZEN -> Res.string.bowel_duck_zen_text
            Duck.ZOMBIE -> Res.string.bowel_duck_zombie_text
            Duck.CLOWN -> Res.string.bowel_duck_clown_text
            Duck.MUMMY -> Res.string.bowel_duck_mummy_text
            Duck.WIZARD -> Res.string.bowel_duck_wizard_text
            Duck.SPEEDRUNNER -> Res.string.bowel_duck_speedrunner_text
            Duck.KNIGHT -> Res.string.bowel_duck_knight_text
            Duck.SEQUEL -> Res.string.bowel_duck_sequel_text
            Duck.GHOST -> Res.string.bowel_duck_ghost_text
            Duck.DRAGON -> Res.string.bowel_duck_dragon_text
            Duck.FIREFIGHTER -> Res.string.bowel_duck_firefighter_text
            Duck.BURGLAR -> Res.string.bowel_duck_burglar_text
            Duck.MANAGER -> Res.string.bowel_duck_manager_text
            Duck.PHILOSOPHER -> Res.string.bowel_duck_philosopher_text
            Duck.NIGHT_OWL -> Res.string.bowel_duck_night_owl_text
            Duck.TOURIST -> Res.string.bowel_duck_tourist_text
            Duck.ROCKET -> Res.string.bowel_duck_rocket_text
        }

/** What the duck says in the room (AC-59). */
internal val Duck.helloText: StringResource
    get() =
        when (this) {
            Duck.CLASSIC -> Res.string.bowel_duck_classic_hello
            Duck.REGULAR -> Res.string.bowel_duck_regular_hello
            Duck.VIP -> Res.string.bowel_duck_vip_hello
            Duck.VETERAN -> Res.string.bowel_duck_veteran_hello
            Duck.GOLDEN -> Res.string.bowel_duck_golden_hello
            Duck.FINAL_BOSS -> Res.string.bowel_duck_final_boss_hello
            Duck.KING -> Res.string.bowel_duck_king_hello
            Duck.ZEN -> Res.string.bowel_duck_zen_hello
            Duck.ZOMBIE -> Res.string.bowel_duck_zombie_hello
            Duck.CLOWN -> Res.string.bowel_duck_clown_hello
            Duck.MUMMY -> Res.string.bowel_duck_mummy_hello
            Duck.WIZARD -> Res.string.bowel_duck_wizard_hello
            Duck.SPEEDRUNNER -> Res.string.bowel_duck_speedrunner_hello
            Duck.KNIGHT -> Res.string.bowel_duck_knight_hello
            Duck.SEQUEL -> Res.string.bowel_duck_sequel_hello
            Duck.GHOST -> Res.string.bowel_duck_ghost_hello
            Duck.DRAGON -> Res.string.bowel_duck_dragon_hello
            Duck.FIREFIGHTER -> Res.string.bowel_duck_firefighter_hello
            Duck.BURGLAR -> Res.string.bowel_duck_burglar_hello
            Duck.MANAGER -> Res.string.bowel_duck_manager_hello
            Duck.PHILOSOPHER -> Res.string.bowel_duck_philosopher_hello
            Duck.NIGHT_OWL -> Res.string.bowel_duck_night_owl_hello
            Duck.TOURIST -> Res.string.bowel_duck_tourist_hello
            Duck.ROCKET -> Res.string.bowel_duck_rocket_hello
        }

/** The colour behind a duck: that of its trophy, and for the others one of the same ladder. */
internal val Duck.rarity: Rarity
    get() =
        trophy?.rarity
            ?: when (this) {
                Duck.VIP -> Rarity.RARE
                Duck.VETERAN -> Rarity.EPIC
                Duck.GOLDEN -> Rarity.LEGENDARY
                Duck.FINAL_BOSS -> Rarity.CURSED
                else -> Rarity.COMMON
            }
