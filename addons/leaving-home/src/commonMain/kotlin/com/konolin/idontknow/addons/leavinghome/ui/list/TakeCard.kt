package com.konolin.idontknow.addons.leavinghome.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_change
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** The things to take with a list, as their pictures. A tap leads to where they are changed (AC-9, AC-10). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TakeCard(
    takes: List<Item>,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.padding(MaterialTheme.spacing.large),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                Text(stringResource(Res.string.leaving_take), fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                ) {
                    // A screen reader hears the names, which the card doesn't show.
                    takes.forEach { ThingImage(it.picture, isReady = true, itemName(it), Modifier.size(32.dp)) }
                }
            }
            Text(
                stringResource(Res.string.leaving_change),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
