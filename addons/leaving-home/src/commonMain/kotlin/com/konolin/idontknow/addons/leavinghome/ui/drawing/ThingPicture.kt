package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_ac_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_ac_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_alarm_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_alarm_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_back_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_back_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_backpack
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_balcony_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_balcony_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_blinds_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_blinds_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_bottle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_bowl_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_bowl_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_candles_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_candles_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_card
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_charger
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_coffee_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_coffee_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_dishwasher_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_dishwasher_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_fan_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_fan_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_fish_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_fish_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_fridge_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_fridge_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_front_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_front_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_garage_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_garage_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_gas_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_gas_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_gate_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_gate_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_glasses
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_headphones
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_heater_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_heater_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_hob_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_hob_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_id
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_iron_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_iron_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_kettle_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_kettle_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_keys_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_keys_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_laptop
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_lights_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_lights_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_lunch
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_main_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_main_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_medicine
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_oven_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_oven_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_pet_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_pet_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_phone
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_plants_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_plants_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_straightener_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_straightener_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_strip_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_strip_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_tap_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_tap_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_thermostat_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_thermostat_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_toaster_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_toaster_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_tv_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_tv_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_washer_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_washer_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_window_before
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_window_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_picture_degrees
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A picture of the collection: how it looks until it is ticked, and once it is. */
internal class ThingPicture(
    val before: DrawableResource,
    val ready: DrawableResource = before,
)

/** Every picture by its code: the ready-made things and the one that only a thing of the user's can have. */
internal val thingPictures: Map<String, ThingPicture> =
    mapOf(
        "oven" to ThingPicture(Res.drawable.leaving_item_oven_before, Res.drawable.leaving_item_oven_ready),
        "hob" to ThingPicture(Res.drawable.leaving_item_hob_before, Res.drawable.leaving_item_hob_ready),
        "gas" to ThingPicture(Res.drawable.leaving_item_gas_before, Res.drawable.leaving_item_gas_ready),
        "coffee" to ThingPicture(Res.drawable.leaving_item_coffee_before, Res.drawable.leaving_item_coffee_ready),
        "kettle" to ThingPicture(Res.drawable.leaving_item_kettle_before, Res.drawable.leaving_item_kettle_ready),
        "toaster" to ThingPicture(Res.drawable.leaving_item_toaster_before, Res.drawable.leaving_item_toaster_ready),
        "dishwasher" to
            ThingPicture(Res.drawable.leaving_item_dishwasher_before, Res.drawable.leaving_item_dishwasher_ready),
        "fridge" to ThingPicture(Res.drawable.leaving_item_fridge_before, Res.drawable.leaving_item_fridge_ready),
        "window" to ThingPicture(Res.drawable.leaving_item_window_before, Res.drawable.leaving_item_window_ready),
        "balcony" to ThingPicture(Res.drawable.leaving_item_balcony_before, Res.drawable.leaving_item_balcony_ready),
        "front" to ThingPicture(Res.drawable.leaving_item_front_before, Res.drawable.leaving_item_front_ready),
        "back" to ThingPicture(Res.drawable.leaving_item_back_before, Res.drawable.leaving_item_back_ready),
        "garage" to ThingPicture(Res.drawable.leaving_item_garage_before, Res.drawable.leaving_item_garage_ready),
        "gate" to ThingPicture(Res.drawable.leaving_item_gate_before, Res.drawable.leaving_item_gate_ready),
        "blinds" to ThingPicture(Res.drawable.leaving_item_blinds_before, Res.drawable.leaving_item_blinds_ready),
        "thermostat" to
            ThingPicture(Res.drawable.leaving_item_thermostat_before, Res.drawable.leaving_item_thermostat_ready),
        "ac" to ThingPicture(Res.drawable.leaving_item_ac_before, Res.drawable.leaving_item_ac_ready),
        "heater" to ThingPicture(Res.drawable.leaving_item_heater_before, Res.drawable.leaving_item_heater_ready),
        "fan" to ThingPicture(Res.drawable.leaving_item_fan_before, Res.drawable.leaving_item_fan_ready),
        "lights" to ThingPicture(Res.drawable.leaving_item_lights_before, Res.drawable.leaving_item_lights_ready),
        "iron" to ThingPicture(Res.drawable.leaving_item_iron_before, Res.drawable.leaving_item_iron_ready),
        "straightener" to
            ThingPicture(Res.drawable.leaving_item_straightener_before, Res.drawable.leaving_item_straightener_ready),
        "tv" to ThingPicture(Res.drawable.leaving_item_tv_before, Res.drawable.leaving_item_tv_ready),
        "strip" to ThingPicture(Res.drawable.leaving_item_strip_before, Res.drawable.leaving_item_strip_ready),
        "candles" to ThingPicture(Res.drawable.leaving_item_candles_before, Res.drawable.leaving_item_candles_ready),
        "tap" to ThingPicture(Res.drawable.leaving_item_tap_before, Res.drawable.leaving_item_tap_ready),
        "washer" to ThingPicture(Res.drawable.leaving_item_washer_before, Res.drawable.leaving_item_washer_ready),
        "main" to ThingPicture(Res.drawable.leaving_item_main_before, Res.drawable.leaving_item_main_ready),
        "pet" to ThingPicture(Res.drawable.leaving_item_pet_before, Res.drawable.leaving_item_pet_ready),
        "bowl" to ThingPicture(Res.drawable.leaving_item_bowl_before, Res.drawable.leaving_item_bowl_ready),
        "plants" to ThingPicture(Res.drawable.leaving_item_plants_before, Res.drawable.leaving_item_plants_ready),
        "alarm" to ThingPicture(Res.drawable.leaving_item_alarm_before, Res.drawable.leaving_item_alarm_ready),
        "keys" to ThingPicture(Res.drawable.leaving_item_keys_before, Res.drawable.leaving_item_keys_ready),
        "wallet" to ThingPicture(Res.drawable.leaving_item_wallet),
        "phone" to ThingPicture(Res.drawable.leaving_item_phone),
        "charger" to ThingPicture(Res.drawable.leaving_item_charger),
        "medicine" to ThingPicture(Res.drawable.leaving_item_medicine),
        "umbrella" to ThingPicture(Res.drawable.leaving_item_umbrella),
        "id" to ThingPicture(Res.drawable.leaving_item_id),
        "headphones" to ThingPicture(Res.drawable.leaving_item_headphones),
        "glasses" to ThingPicture(Res.drawable.leaving_item_glasses),
        "bottle" to ThingPicture(Res.drawable.leaving_item_bottle),
        "laptop" to ThingPicture(Res.drawable.leaving_item_laptop),
        "lunch" to ThingPicture(Res.drawable.leaving_item_lunch),
        "card" to ThingPicture(Res.drawable.leaving_item_card),
        "backpack" to ThingPicture(Res.drawable.leaving_item_backpack),
        "fish" to ThingPicture(Res.drawable.leaving_item_fish_before, Res.drawable.leaving_item_fish_ready),
    )

/** The degrees stand on the dial, as large as this part of the picture. */
private const val DEGREES_SIZE = 17f / 64f

/**
 * The picture of a thing, square. [temperature] is written on the dial of a thermostat; the others have no number.
 * [contentDescription] is null where the name of the thing stands beside it.
 */
@Composable
internal fun ThingImage(
    code: String,
    isReady: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    temperature: Int? = null,
) {
    val picture = thingPictures.getValue(code)
    BoxWithConstraints(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Image(
            painterResource(if (isReady) picture.ready else picture.before),
            contentDescription,
            Modifier.fillMaxSize(),
        )
        if (code == ReadyThing.THERMOSTAT.code && temperature != null) {
            // Part of the drawing, so it follows the picture's size and not the phone's text size.
            val size = with(LocalDensity.current) { (maxWidth * DEGREES_SIZE).toSp() }
            Text(
                stringResource(Res.string.leaving_picture_degrees, temperature),
                color = hallColors.ink,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = size, lineHeight = size),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}
