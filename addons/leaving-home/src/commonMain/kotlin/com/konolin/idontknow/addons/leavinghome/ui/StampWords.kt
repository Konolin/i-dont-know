package com.konolin.idontknow.addons.leavinghome.ui

import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_balloon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_bee
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_bicycle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_cactus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_cat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_fox
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_hedgehog
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_heron
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_lemon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_lighthouse
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_moon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_mushroom
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_octopus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_owl
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_pear
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_penguin
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_rocket
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_sailboat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_snail
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_snowman
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_teapot
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_tent
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_name_whale
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_balloon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_bee
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_bicycle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_cactus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_cat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_fox
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_hedgehog
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_heron
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_lemon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_lighthouse
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_moon
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_mushroom
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_octopus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_owl
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_pear
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_penguin
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_rocket
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_sailboat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_snail
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_snowman
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_teapot
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_tent
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_word_whale
import org.jetbrains.compose.resources.StringResource

/** The two words of a stamp: its name, as in "Teapot stamp", and the word within a sentence, as in "the teapot". */
internal data class StampWords(
    val name: StringResource,
    val word: StringResource,
)

internal val Stamp.words: StampWords get() = stampWords.getValue(this)

private val stampWords: Map<Stamp, StampWords> =
    mapOf(
        Stamp.HERON to StampWords(Res.string.leaving_stamp_name_heron, Res.string.leaving_stamp_word_heron),
        Stamp.TEAPOT to StampWords(Res.string.leaving_stamp_name_teapot, Res.string.leaving_stamp_word_teapot),
        Stamp.LIGHTHOUSE to
            StampWords(Res.string.leaving_stamp_name_lighthouse, Res.string.leaving_stamp_word_lighthouse),
        Stamp.SNAIL to StampWords(Res.string.leaving_stamp_name_snail, Res.string.leaving_stamp_word_snail),
        Stamp.CACTUS to StampWords(Res.string.leaving_stamp_name_cactus, Res.string.leaving_stamp_word_cactus),
        Stamp.MOON to StampWords(Res.string.leaving_stamp_name_moon, Res.string.leaving_stamp_word_moon),
        Stamp.SAILBOAT to StampWords(Res.string.leaving_stamp_name_sailboat, Res.string.leaving_stamp_word_sailboat),
        Stamp.MUSHROOM to StampWords(Res.string.leaving_stamp_name_mushroom, Res.string.leaving_stamp_word_mushroom),
        Stamp.PEAR to StampWords(Res.string.leaving_stamp_name_pear, Res.string.leaving_stamp_word_pear),
        Stamp.WHALE to StampWords(Res.string.leaving_stamp_name_whale, Res.string.leaving_stamp_word_whale),
        Stamp.BALLOON to StampWords(Res.string.leaving_stamp_name_balloon, Res.string.leaving_stamp_word_balloon),
        Stamp.FOX to StampWords(Res.string.leaving_stamp_name_fox, Res.string.leaving_stamp_word_fox),
        Stamp.OWL to StampWords(Res.string.leaving_stamp_name_owl, Res.string.leaving_stamp_word_owl),
        Stamp.PENGUIN to StampWords(Res.string.leaving_stamp_name_penguin, Res.string.leaving_stamp_word_penguin),
        Stamp.OCTOPUS to StampWords(Res.string.leaving_stamp_name_octopus, Res.string.leaving_stamp_word_octopus),
        Stamp.BEE to StampWords(Res.string.leaving_stamp_name_bee, Res.string.leaving_stamp_word_bee),
        Stamp.HEDGEHOG to StampWords(Res.string.leaving_stamp_name_hedgehog, Res.string.leaving_stamp_word_hedgehog),
        Stamp.LEMON to StampWords(Res.string.leaving_stamp_name_lemon, Res.string.leaving_stamp_word_lemon),
        Stamp.TENT to StampWords(Res.string.leaving_stamp_name_tent, Res.string.leaving_stamp_word_tent),
        Stamp.ROCKET to StampWords(Res.string.leaving_stamp_name_rocket, Res.string.leaving_stamp_word_rocket),
        Stamp.SNOWMAN to StampWords(Res.string.leaving_stamp_name_snowman, Res.string.leaving_stamp_word_snowman),
        Stamp.BICYCLE to StampWords(Res.string.leaving_stamp_name_bicycle, Res.string.leaving_stamp_word_bicycle),
        Stamp.UMBRELLA to StampWords(Res.string.leaving_stamp_name_umbrella, Res.string.leaving_stamp_word_umbrella),
        Stamp.CAT to StampWords(Res.string.leaving_stamp_name_cat, Res.string.leaving_stamp_word_cat),
    )
