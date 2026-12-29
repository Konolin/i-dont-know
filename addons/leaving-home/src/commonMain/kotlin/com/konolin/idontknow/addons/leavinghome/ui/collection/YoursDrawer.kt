package com.konolin.idontknow.addons.leavinghome.ui.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.OwnThing
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_group_yours
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_manage
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_plus
import com.konolin.idontknow.addons.leavinghome.ui.PictureTile
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

/** The user's own things of one tab, the tile that makes a new one, and the way to change them (AC-19, AC-22). */
@Composable
internal fun YoursDrawer(
    isTake: Boolean,
    things: List<OwnThing>,
    counts: Map<Uuid, Int>,
    onAdd: (Uuid) -> Unit,
    onOpenForm: (FormTarget) -> Unit,
) {
    var isManaging by rememberSaveable { mutableStateOf(false) }
    Drawer(
        stringResource(Res.string.leaving_group_yours),
        // A null stands for the tile that makes a new one.
        things + null,
        below = {
            if (things.isNotEmpty()) {
                TextButton(onClick = { isManaging = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.leaving_own_manage))
                }
            }
        },
    ) { thing, modifier ->
        if (thing == null) {
            MakeYourOwn(modifier) { onOpenForm(FormTarget.New(isTake)) }
        } else {
            ThingButton(
                thing.name,
                thing.picture,
                thing.temperature,
                counts[thing.id] ?: 0,
                { onAdd(thing.id) },
                modifier,
            )
        }
    }
    if (isManaging) {
        OwnThings(things, onClose = { isManaging = false }) {
            isManaging = false
            onOpenForm(FormTarget.Own(it))
        }
    }
}

@Composable
private fun MakeYourOwn(
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val outline = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            Modifier.size(66.dp).drawBehind {
                val width = 2.dp.toPx()
                val dash = 6.dp.toPx()
                drawRoundRect(
                    outline,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
                )
            },
            Alignment.Center,
        ) {
            Icon(
                painterResource(Res.drawable.leaving_plus),
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            stringResource(Res.string.leaving_own_new),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun OwnThings(
    things: List<OwnThing>,
    onClose: () -> Unit,
    onOpen: (Uuid) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(Res.string.leaving_own_manage)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                things.forEach { thing ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { onOpen(thing.id) }
                                .heightIn(min = 56.dp),
                    ) {
                        PictureTile(thing.picture, thing.temperature, 44.dp)
                        Text(thing.name)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(Res.string.leaving_cancel)) } },
    )
}
