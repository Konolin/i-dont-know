package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors

private val TileShape = RoundedCornerShape(12.dp)

/** The picture fills this much of its tile. */
private const val PICTURE_SHARE = 0.75f

/**
 * A thing's picture on a tile. It shows the thing as it should be left, and says nothing to a screen reader, because
 * the name stands beside it.
 */
@Composable
internal fun PictureTile(
    picture: String,
    temperature: Int?,
    size: Dp,
    modifier: Modifier = Modifier,
    isChosen: Boolean = false,
) {
    val colors = hallColors
    Box(
        modifier.size(size).background(if (isChosen) colors.chosenTile else colors.tile, TileShape),
        contentAlignment = Alignment.Center,
    ) {
        ThingImage(picture, isReady = true, null, Modifier.fillMaxSize(PICTURE_SHARE), temperature)
    }
}
