package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_away_game
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_clutch
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_comeback
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_completionist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_frequent_flyer
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_ghost_wipe
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_nothing_burger
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_on_the_clock
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_perfectly_mid
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_plot_twist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_quick_sync
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_rock_bottom
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_same_me
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_sequel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_side_quest
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_slow_learner
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_speedrun
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_three_am
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * A trophy, or only its outline in one flat colour while it isn't found (AC-66). [modifier] sets its width or height.
 * It has no label: the control or the text beside it says what it is.
 */
@Composable
internal fun TrophyDrawing(
    trophy: Trophy,
    found: Boolean,
    modifier: Modifier = Modifier,
) {
    Image(
        painterResource(trophy.drawing),
        contentDescription = null,
        colorFilter = if (found) null else ColorFilter.tint(bathroomColors.notFound),
        modifier = modifier.aspectRatio(1f),
    )
}

internal val Trophy.drawing: DrawableResource
    get() =
        when (this) {
            Trophy.GHOST_WIPE -> Res.drawable.bowel_trophy_ghost_wipe
            Trophy.PERFECTLY_MID -> Res.drawable.bowel_trophy_perfectly_mid
            Trophy.COMEBACK -> Res.drawable.bowel_trophy_comeback
            Trophy.PLOT_TWIST -> Res.drawable.bowel_trophy_plot_twist
            Trophy.ROCK_BOTTOM -> Res.drawable.bowel_trophy_rock_bottom
            Trophy.COMPLETIONIST -> Res.drawable.bowel_trophy_completionist
            Trophy.SPEEDRUN -> Res.drawable.bowel_trophy_speedrun
            Trophy.SIDE_QUEST -> Res.drawable.bowel_trophy_side_quest
            Trophy.SEQUEL -> Res.drawable.bowel_trophy_sequel
            Trophy.NOTHING_BURGER -> Res.drawable.bowel_trophy_nothing_burger
            Trophy.SLOW_LEARNER -> Res.drawable.bowel_trophy_slow_learner
            Trophy.CLUTCH -> Res.drawable.bowel_trophy_clutch
            Trophy.AWAY_GAME -> Res.drawable.bowel_trophy_away_game
            Trophy.ON_THE_CLOCK -> Res.drawable.bowel_trophy_on_the_clock
            Trophy.QUICK_SYNC -> Res.drawable.bowel_trophy_quick_sync
            Trophy.THREE_AM -> Res.drawable.bowel_trophy_three_am
            Trophy.FREQUENT_FLYER -> Res.drawable.bowel_trophy_frequent_flyer
            Trophy.SAME_ME -> Res.drawable.bowel_trophy_same_me
        }
