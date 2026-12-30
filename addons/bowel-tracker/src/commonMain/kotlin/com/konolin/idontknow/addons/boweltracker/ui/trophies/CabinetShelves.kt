package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Cabinet
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.domain.TrophySection
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_part_found
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_kind
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_place
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophies_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_trophy_hidden
import com.konolin.idontknow.addons.boweltracker.resources.bowel_unknown
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TrophyDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** The narrowest a trophy gets at the normal text size. With larger text fewer stand beside each other. */
private val LeastColumn = 86.dp
private const val MOST_COLUMNS = 3

private val Frame = 12.dp
private val FrameCorner = 18.dp
private val PickedCorner = 12.dp
private val DrawingSize = 64.dp
private val DrawingRoom = 86.dp
private val StandHeight = 8.dp
private val WoodHeight = 24.dp

/** The cabinet with its three sections (AC-64). */
@Composable
internal fun CabinetShelves(
    cabinet: Cabinet,
    shown: Trophy?,
    onShow: (Trophy) -> Unit,
) {
    val colors = bathroomColors
    val shape = RoundedCornerShape(FrameCorner)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.cabinet)
            .border(Frame, colors.holder, shape),
    ) {
        val least = LeastColumn * LocalDensity.current.fontScale
        val columns = ((maxWidth - Frame * 2) / least).toInt().coerceIn(1, MOST_COLUMNS)
        Column(Modifier.padding(Frame)) {
            TrophySection.entries.forEach { section ->
                Section(section, cabinet, shown, columns, onShow)
            }
        }
    }
}

@Composable
private fun Section(
    section: TrophySection,
    cabinet: Cabinet,
    shown: Trophy?,
    columns: Int,
    onShow: (Trophy) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val trophies = Trophy.entries.filter { it.section == section }
    val found = trophies.count { cabinet.completion(it) != null }
    val title =
        when (section) {
            TrophySection.RATING -> Res.string.bowel_trophies_rating
            TrophySection.KIND -> Res.string.bowel_trophies_kind
            TrophySection.PLACE -> Res.string.bowel_trophies_place
        }
    val style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        modifier = Modifier.fillMaxWidth().padding(start = spacing.small, end = spacing.small, top = spacing.medium),
    ) {
        // The tiles behind have no text colour of their own, and the cabinet is dark at night.
        val ink = MaterialTheme.colorScheme.onSurface
        Text(stringResource(title), color = ink, style = style, modifier = Modifier.weight(1f).semantics { heading() })
        Text(stringResource(Res.string.bowel_part_found, found, trophies.size), color = ink, style = style)
    }
    trophies.chunked(columns).forEach { row ->
        // Names of two lines make the wood of the whole row higher.
        Row(Modifier.height(IntrinsicSize.Min)) {
            row.forEach { trophy ->
                TrophyPlace(
                    trophy,
                    found = cabinet.completion(trophy) != null,
                    picked = trophy == shown,
                    onShow = { onShow(trophy) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** A trophy on its stand, with its name on the wood below, or only its outline (AC-66). */
@Composable
private fun TrophyPlace(
    trophy: Trophy,
    found: Boolean,
    picked: Boolean,
    onShow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    val label = stringResource(if (found) trophy.nameText else Res.string.bowel_trophy_hidden)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .selectable(picked, role = Role.Button, onClick = onShow)
                .semantics { contentDescription = label },
    ) {
        val standPadding = Modifier.padding(horizontal = MaterialTheme.spacing.small)
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier =
                standPadding
                    .fillMaxWidth()
                    .height(DrawingRoom)
                    .clip(RoundedCornerShape(topStart = PickedCorner, topEnd = PickedCorner))
                    .then(if (picked) Modifier.background(colors.cabinetPicked) else Modifier),
        ) {
            TrophyDrawing(trophy, found, Modifier.width(DrawingSize))
        }
        val stand = if (found) colors.rarities[trophy.rarity.ordinal] else colors.emptyStand
        Box(standPadding.fillMaxWidth().height(StandHeight).background(stand))
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = WoodHeight)
                    .background(colors.shelf)
                    .padding(horizontal = MaterialTheme.spacing.tiny),
        ) {
            Text(
                stringResource(if (found) trophy.nameText else Res.string.bowel_unknown),
                color = colors.onShelf,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                // The place already says what it is.
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}
