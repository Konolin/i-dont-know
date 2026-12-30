package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.StarterList
import com.konolin.idontknow.addons.leavinghome.domain.StarterNames
import com.konolin.idontknow.addons.leavinghome.domain.ThingGroup
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_degrees
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_doors
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_kitchen
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_pets
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_power
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_security
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_water
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_line_photo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_bathroom
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_bedroom
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_hall
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_kitchen
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_living
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_outside
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_ac
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_alarm
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_back
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_backpack
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_balcony
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_blinds
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_bottle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_bowl
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_candles
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_card
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_charger
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_coffee
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_dishwasher
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_fan
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_fridge
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_front
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_garage
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_gas
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_gate
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_glasses
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_headphones
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_heater
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_hob
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_id
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_iron
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_kettle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_laptop
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lunch
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_main
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_medicine
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_pet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_phone
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_plants
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_straightener
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_strip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_tap
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_thermostat
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_toaster
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_tv
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_washer
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_closed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_full
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_locked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_off
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_on
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_unlocked
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** What the starter lists are called while the user hasn't renamed them. */
@Composable
internal fun starterNames(): StarterNames =
    mapOf(
        StarterList.EVERYDAY to stringResource(Res.string.leaving_list_everyday),
        StarterList.AWAY to stringResource(Res.string.leaving_list_away),
    )

/** A list's own name, or the one it started with. */
@Composable
internal fun listName(
    name: String?,
    starter: StarterList?,
): String = name ?: starterNames()[starter].orEmpty()

@Composable
internal fun itemName(item: Item): String = item.name ?: item.thing?.let { stringResource(it.nameResource) }.orEmpty()

/** The room a thing is in, the collection's or one the user typed, or null if it has none. */
@Composable
internal fun roomName(item: Item): String? = item.room?.let { stringResource(it.nameResource) } ?: item.roomText

/** The room and the state a thing should be in, such as "Kitchen, off" (AC-9). */
@Composable
internal fun itemLine(item: Item): String {
    val state = stateText(item)
    val room = roomName(item)
    val line =
        if (room == null) {
            state.replaceFirstChar { it.uppercase() }
        } else {
            stringResource(Res.string.leaving_item_line, room, state)
        }
    return if (item.alwaysPhoto) stringResource(Res.string.leaving_item_line_photo, line) else line
}

/** The state a thing should be in, such as "off", "18 °C" or the user's own word. */
@Composable
internal fun stateText(item: Item): String =
    when (item.state) {
        null -> ""
        ItemState.TEMPERATURE -> stringResource(Res.string.leaving_degrees, item.temperature ?: 0)
        ItemState.WORDS -> item.wordReady ?: stringResource(Res.string.leaving_word_full)
        else -> stringResource(stateWord(item.state))
    }

/** The word for a state that has one of its own: not a temperature or the user's own words. */
internal fun stateWord(state: ItemState): StringResource = stateWords.getValue(state)

private val stateWords =
    mapOf(
        ItemState.OFF to Res.string.leaving_word_off,
        ItemState.ON to Res.string.leaving_word_on,
        ItemState.CLOSED to Res.string.leaving_word_closed,
        ItemState.OPEN to Res.string.leaving_word_open,
        ItemState.LOCKED to Res.string.leaving_word_locked,
        ItemState.UNLOCKED to Res.string.leaving_word_unlocked,
        ItemState.DONE to Res.string.leaving_word_done,
    )

internal val Room.nameResource: StringResource
    get() =
        when (this) {
            Room.KITCHEN -> Res.string.leaving_room_kitchen
            Room.LIVING -> Res.string.leaving_room_living
            Room.BEDROOM -> Res.string.leaving_room_bedroom
            Room.BATHROOM -> Res.string.leaving_room_bathroom
            Room.HALL -> Res.string.leaving_room_hall
            Room.OUTSIDE -> Res.string.leaving_room_outside
        }

internal val ThingGroup.nameResource: StringResource
    get() =
        when (this) {
            ThingGroup.KITCHEN -> Res.string.leaving_group_kitchen
            ThingGroup.DOORS -> Res.string.leaving_group_doors
            ThingGroup.POWER -> Res.string.leaving_group_power
            ThingGroup.WATER -> Res.string.leaving_group_water
            ThingGroup.PETS -> Res.string.leaving_group_pets
            ThingGroup.SECURITY -> Res.string.leaving_group_security
            ThingGroup.TAKE -> Res.string.leaving_group_take
        }

internal val ReadyThing.nameResource: StringResource
    get() = thingNames.getValue(this)

private val thingNames: Map<ReadyThing, StringResource> =
    mapOf(
        ReadyThing.OVEN to Res.string.leaving_thing_oven,
        ReadyThing.HOB to Res.string.leaving_thing_hob,
        ReadyThing.GAS to Res.string.leaving_thing_gas,
        ReadyThing.COFFEE to Res.string.leaving_thing_coffee,
        ReadyThing.KETTLE to Res.string.leaving_thing_kettle,
        ReadyThing.TOASTER to Res.string.leaving_thing_toaster,
        ReadyThing.DISHWASHER to Res.string.leaving_thing_dishwasher,
        ReadyThing.FRIDGE to Res.string.leaving_thing_fridge,
        ReadyThing.WINDOW to Res.string.leaving_thing_window,
        ReadyThing.BALCONY to Res.string.leaving_thing_balcony,
        ReadyThing.FRONT to Res.string.leaving_thing_front,
        ReadyThing.BACK to Res.string.leaving_thing_back,
        ReadyThing.GARAGE to Res.string.leaving_thing_garage,
        ReadyThing.GATE to Res.string.leaving_thing_gate,
        ReadyThing.BLINDS to Res.string.leaving_thing_blinds,
        ReadyThing.THERMOSTAT to Res.string.leaving_thing_thermostat,
        ReadyThing.AC to Res.string.leaving_thing_ac,
        ReadyThing.HEATER to Res.string.leaving_thing_heater,
        ReadyThing.FAN to Res.string.leaving_thing_fan,
        ReadyThing.LIGHTS to Res.string.leaving_thing_lights,
        ReadyThing.IRON to Res.string.leaving_thing_iron,
        ReadyThing.STRAIGHTENER to Res.string.leaving_thing_straightener,
        ReadyThing.TV to Res.string.leaving_thing_tv,
        ReadyThing.STRIP to Res.string.leaving_thing_strip,
        ReadyThing.CANDLES to Res.string.leaving_thing_candles,
        ReadyThing.TAP to Res.string.leaving_thing_tap,
        ReadyThing.WASHER to Res.string.leaving_thing_washer,
        ReadyThing.MAIN to Res.string.leaving_thing_main,
        ReadyThing.PET to Res.string.leaving_thing_pet,
        ReadyThing.BOWL to Res.string.leaving_thing_bowl,
        ReadyThing.PLANTS to Res.string.leaving_thing_plants,
        ReadyThing.ALARM to Res.string.leaving_thing_alarm,
        ReadyThing.KEYS to Res.string.leaving_thing_keys,
        ReadyThing.WALLET to Res.string.leaving_thing_wallet,
        ReadyThing.PHONE to Res.string.leaving_thing_phone,
        ReadyThing.CHARGER to Res.string.leaving_thing_charger,
        ReadyThing.MEDICINE to Res.string.leaving_thing_medicine,
        ReadyThing.UMBRELLA to Res.string.leaving_thing_umbrella,
        ReadyThing.ID to Res.string.leaving_thing_id,
        ReadyThing.HEADPHONES to Res.string.leaving_thing_headphones,
        ReadyThing.GLASSES to Res.string.leaving_thing_glasses,
        ReadyThing.BOTTLE to Res.string.leaving_thing_bottle,
        ReadyThing.LAPTOP to Res.string.leaving_thing_laptop,
        ReadyThing.LUNCH to Res.string.leaving_thing_lunch,
        ReadyThing.CARD to Res.string.leaving_thing_card,
        ReadyThing.BACKPACK to Res.string.leaving_thing_backpack,
    )
