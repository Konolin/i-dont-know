package com.konolin.idontknow.addons.boweltracker.ui.found

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.konolin.idontknow.addons.boweltracker.domain.Brought
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.NewDuck
import com.konolin.idontknow.addons.boweltracker.domain.NewTrophies
import com.konolin.idontknow.addons.boweltracker.domain.Rarity
import com.konolin.idontknow.addons.boweltracker.domain.trophy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_keep
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_ducks_at_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_ducks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_found_number
import com.konolin.idontknow.addons.boweltracker.ui.aboutText
import com.konolin.idontknow.addons.boweltracker.ui.drawing.BathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.foundText
import com.konolin.idontknow.addons.boweltracker.ui.nameText
import com.konolin.idontknow.addons.boweltracker.ui.rarity
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val MaxTextWidth = 480.dp
private val ButtonHeight = 56.dp
private val TextButtonHeight = 48.dp

/**
 * What a new entry brought: its trophies (AC-74), or else the duck that moved in (AC-75), which [onUseDuck] puts on the
 * toilet. [onDone] leaves without that.
 */
@Composable
internal fun FoundScreen(
    brought: Brought,
    duckFailed: Boolean,
    onUseDuck: (Duck) -> Unit,
    onDone: () -> Unit,
) {
    when (brought) {
        is NewTrophies -> FoundTrophy(brought, onDone)
        is NewDuck -> FoundDuck(brought, duckFailed, onUseDuck, onDone)
    }
}

@Composable
private fun FoundTrophy(
    found: NewTrophies,
    onDone: () -> Unit,
) {
    // The duck of the trophy that is shown, or else the first that came along.
    val duck = found.ducks.firstOrNull { it.trophy == found.best } ?: found.ducks.firstOrNull()
    FoundPage(
        title = stringResource(Res.string.bowel_found_number, found.number),
        art = { TrophyArt(found.best, duck) },
        what = { What(found) },
        buttons = { MainButton(stringResource(Res.string.bowel_found_done), onDone) },
    )
}

@Composable
private fun FoundDuck(
    found: NewDuck,
    failed: Boolean,
    onUse: (Duck) -> Unit,
    onKeep: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    FoundPage(
        title = stringResource(Res.string.bowel_ducks_at_entries, found.entries),
        art = { DuckArt(found.duck) },
        what = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                modifier = Modifier.padding(top = spacing.section).zIndex(1f),
            ) {
                Name(stringResource(found.duck.nameText))
                Line(stringResource(found.duck.aboutText))
            }
        },
        buttons = {
            if (failed) Line(stringResource(Res.string.bowel_duck_failed), Modifier.padding(top = spacing.screen))
            MainButton(stringResource(Res.string.bowel_duck_use)) { onUse(found.duck) }
            TextButton(
                onClick = onKeep,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier.padding(top = spacing.small).heightIn(min = TextButtonHeight),
            ) {
                Text(
                    stringResource(Res.string.bowel_duck_keep),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                )
            }
        },
    )
}

/** The accent colour with [art] in the middle, its title above and the buttons at the bottom. */
@Composable
private fun FoundPage(
    title: String,
    art: @Composable () -> Unit,
    what: @Composable () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.colorScheme
    Scaffold(containerColor = colors.primary, contentColor = colors.onPrimary) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val height = maxHeight
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier =
                        Modifier
                            .widthIn(max = MaxTextWidth)
                            .fillMaxWidth()
                            .heightIn(min = height)
                            .padding(spacing.screen),
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center,
                        // Above the rays, which go on behind the whole screen.
                        modifier = Modifier.padding(top = spacing.section).zIndex(1f),
                    )
                    art()
                    what()
                    Column(horizontalAlignment = Alignment.CenterHorizontally, content = buttons)
                }
            }
        }
    }
}

@Composable
private fun MainButton(
    label: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = colors.onPrimary, contentColor = colors.primary),
        modifier = Modifier.padding(top = MaterialTheme.spacing.screen).fillMaxWidth().heightIn(min = ButtonHeight),
    ) { Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center) }
}

@Composable
private fun Name(name: String) {
    Text(
        name,
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun Line(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(text, modifier, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
}

@Composable
private fun What(found: NewTrophies) {
    val spacing = MaterialTheme.spacing
    val colors = bathroomColors
    val rarity = found.best.rarity
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.small),
        modifier = Modifier.padding(top = spacing.section).zIndex(1f),
    ) {
        Text(
            stringResource(rarity.nameText),
            color = if (rarity == Rarity.LEGENDARY) colors.onLegendary else colors.onRarity,
            style = MaterialTheme.typography.labelLarge,
            modifier =
                Modifier
                    .background(colors.rarity(rarity), MaterialTheme.shapes.small)
                    .padding(horizontal = spacing.small, vertical = spacing.tiny),
        )
        Name(stringResource(found.best.nameText))
        Line(stringResource(found.best.foundText))
        if (found.others.isNotEmpty()) {
            val names = found.others.map { stringResource(it.nameText) }.joinToString()
            Text(
                stringResource(Res.string.bowel_found_more, names),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = spacing.small),
            )
        }
        if (found.ducks.isNotEmpty()) {
            val names = found.ducks.map { stringResource(it.nameText) }.joinToString()
            Text(
                pluralStringResource(Res.plurals.bowel_found_ducks, found.ducks.size, names),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = spacing.small),
            )
        }
    }
}

internal fun BathroomColors.rarity(rarity: Rarity) = rarities[rarity.ordinal]
