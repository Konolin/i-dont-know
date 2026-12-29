package com.konolin.idontknow.addons.leavinghome.ui

import com.konolin.idontknow.addons.leavinghome.domain.FISH_PICTURE
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_fish
import org.jetbrains.compose.resources.StringResource

/** How many pictures the item form shows before "All pictures" (AC-25). */
private const val SHOWN_PICTURES = 12

private val checkPictures = ReadyThing.entries.filter { it.check != null }.map { it.code } + FISH_PICTURE
private val takePictures = ReadyThing.entries.filter { it.check == null }.map { it.code }

/** The ones shown at once for a check item, as drawn. */
private val shownCheckPictures =
    listOf(
        "oven",
        "hob",
        "window",
        "balcony",
        "lights",
        "thermostat",
        "iron",
        FISH_PICTURE,
        "tap",
        "plants",
        "front",
        "fan",
    )

/** Every picture a thing of this kind can have (AC-24). */
internal fun picturesFor(isTake: Boolean): List<String> = if (isTake) takePictures else checkPictures

/** The twelve shown in the form: the picked one takes the last place if it isn't among them (AC-25). */
internal fun shownPictures(
    isTake: Boolean,
    picked: String,
): List<String> {
    val shown = if (isTake) takePictures.take(SHOWN_PICTURES) else shownCheckPictures
    return if (picked in shown) shown else shown.dropLast(1) + picked
}

/** A picture is read out as the name of its thing. */
internal fun pictureName(picture: String): StringResource =
    ReadyThing.entries.find { it.code == picture }?.nameResource ?: Res.string.leaving_thing_fish
