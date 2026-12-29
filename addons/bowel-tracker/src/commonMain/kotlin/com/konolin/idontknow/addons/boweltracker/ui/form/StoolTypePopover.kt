package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_arrow_down
import com.konolin.idontknow.addons.boweltracker.resources.bowel_staff_waiter
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_ask
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_number
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_optional
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tearLine
import com.konolin.idontknow.addons.boweltracker.ui.texts
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// The popover, measured in docs/design/bathroom/screens/form-what-came-out.html.
private val ButtonHeight = 52.dp
private val PopoverMaxWidth = 350.dp
private val PopoverShape = RoundedCornerShape(20.dp)
private val WaiterWidth = 143.dp
private val WaiterHeight = 114.dp
private val RowHeight = 49.dp
private val DrawingWidth = 50.dp
private val DrawingHeight = 35.dp
private val ArrowWidth = 28.dp
private val ArrowHeight = 16.dp
private val ArrowFromEnd = 40.dp
private val Separator = 2.dp

/** The button that says what came out, and the popover in which it is picked (AC-89, AC-90). */
@Composable
internal fun StoolTypeInput(
    picked: StoolType?,
    onPick: (StoolType?) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    var top by remember { mutableFloatStateOf(0f) }
    TypeButton(picked, Modifier.onGloballyPositioned { top = it.positionOnScreen().y }) { open = true }
    if (open) {
        AnchoredPopover(anchorTop = top, onDismiss = { open = false }) {
            TypeList(picked) {
                onPick(it)
                open = false
            }
        }
    }
}

@Composable
private fun TypeButton(
    picked: StoolType?,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        // Wraps with large text: what is picked goes below the question then.
        FlowRow(
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .heightIn(min = ButtonHeight)
                    .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.small),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
                Text(stringResource(Res.string.bowel_type_label))
                Text(
                    stringResource(Res.string.bowel_type_optional),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(picked?.texts?.name ?: Res.string.bowel_type_none),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Icon(
                    painterResource(Res.drawable.bowel_arrow_down),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** The waiter, the seven types and "Didn't look", with an arrow down to the button. */
@Composable
private fun TypeList(
    picked: StoolType?,
    onPick: (StoolType?) -> Unit,
) {
    val paper = MaterialTheme.colorScheme.surfaceContainer
    Column(
        Modifier
            .padding(horizontal = MaterialTheme.spacing.screen)
            .widthIn(max = PopoverMaxWidth)
            .verticalScroll(rememberScrollState()),
    ) {
        Waiter(picked)
        Surface(shape = PopoverShape, color = paper) {
            Column {
                StoolType.entries.forEach { type -> TypeRow(type, selected = type == picked) { onPick(type) } }
                Text(
                    stringResource(Res.string.bowel_type_none),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = picked == null, role = Role.RadioButton) { onPick(null) }
                            .padding(MaterialTheme.spacing.large),
                )
            }
        }
        Canvas(Modifier.align(Alignment.End).padding(end = ArrowFromEnd).size(ArrowWidth, ArrowHeight)) {
            val arrow =
                Path().apply {
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2, size.height)
                    close()
                }
            drawPath(arrow, paper)
        }
    }
}

/** The waiter stands on the edge of the list, and says something about what is picked. */
@Composable
private fun Waiter(picked: StoolType?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            Text(
                stringResource(picked?.texts?.line ?: Res.string.bowel_type_ask),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                modifier =
                    Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.medium)
                        .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
            )
        }
        Image(
            painterResource(Res.drawable.bowel_staff_waiter),
            contentDescription = null,
            modifier = Modifier.size(WaiterWidth, WaiterHeight),
        )
    }
}

@Composable
private fun TypeRow(
    type: StoolType,
    selected: Boolean,
    onPick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val texts = type.texts
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier =
            Modifier
                .fillMaxWidth()
                .background(if (selected) colors.primaryContainer else colors.surfaceContainer)
                .tearLine(colors.outlineVariant, width = Separator)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onPick)
                .heightIn(min = RowHeight)
                .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.tiny),
    ) {
        Image(
            painterResource(texts.drawing),
            contentDescription = null,
            modifier = Modifier.size(DrawingWidth, DrawingHeight),
        )
        Column(Modifier.weight(1f)) {
            Text(stringResource(texts.name), fontWeight = FontWeight.Bold)
            Text(
                stringResource(texts.looks),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            stringResource(Res.string.bowel_type_number, type.number),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
