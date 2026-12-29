// Sizes are those of the mockup (docs/design/hall/screens/item-new.html).
package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_picture
import com.konolin.idontknow.addons.leavinghome.resources.leaving_picture_more
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors
import com.konolin.idontknow.addons.leavinghome.ui.pictureName
import com.konolin.idontknow.addons.leavinghome.ui.picturesFor
import com.konolin.idontknow.addons.leavinghome.ui.shownPictures
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** Six to a row where there is room, as drawn. */
private const val PICTURES_IN_ROW = 6
private val PictureGap = 6.dp

@Composable
internal fun PicturePicker(
    isTake: Boolean,
    picked: String,
    temperature: Int,
    onPick: (String) -> Unit,
) {
    var showsAll by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading(stringResource(Res.string.leaving_picture), Modifier.weight(1f))
            TextButton(onClick = { showsAll = true }) {
                Text(stringResource(Res.string.leaving_picture_more), style = MaterialTheme.typography.labelMedium)
            }
        }
        PictureGrid(shownPictures(isTake, picked), picked, temperature, onPick)
    }
    if (showsAll) {
        AlertDialog(
            onDismissRequest = { showsAll = false },
            title = { Text(stringResource(Res.string.leaving_picture_more)) },
            text = {
                Box(Modifier.verticalScroll(rememberScrollState())) {
                    PictureGrid(picturesFor(isTake), picked, temperature) {
                        showsAll = false
                        onPick(it)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showsAll = false }) { Text(stringResource(Res.string.leaving_cancel)) }
            },
        )
    }
}

/** Six to a row where there is room, as drawn, and as many as fit at 48 dp where there isn't. */
@Composable
private fun PictureGrid(
    pictures: List<String>,
    picked: String,
    temperature: Int,
    onPick: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val columns = ((maxWidth + PictureGap) / (48.dp + PictureGap)).toInt().coerceIn(1, PICTURES_IN_ROW)
        Column(verticalArrangement = Arrangement.spacedBy(PictureGap)) {
            pictures.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(PictureGap)) {
                    row.forEach { Picture(it, it == picked, temperature, onPick, Modifier.weight(1f)) }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun Picture(
    picture: String,
    isPicked: Boolean,
    temperature: Int,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(pictureName(picture))
    Surface(
        color = if (isPicked) hallColors.white else hallColors.chosenTile,
        shape = MaterialTheme.shapes.medium,
        border = if (isPicked) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
        modifier =
            modifier
                .aspectRatio(1f)
                .selectable(isPicked, role = Role.RadioButton) { onPick(picture) }
                .semantics { contentDescription = label },
    ) {
        ThingImage(picture, isReady = true, null, Modifier.fillMaxSize().padding(6.dp), temperature)
    }
}
