package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.window.Dialog
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_back
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_leave
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ask_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_continue
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_other_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.addons.leavinghome.ui.roomName
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Up to this many of the things that are left are all named, and of more one fewer (AC-56). */
private const val NAMED = 5

/** Asks before leaving with things that are neither ticked nor skipped (AC-56). */
@Composable
internal fun LeaveDialog(
    unchecked: List<Checked>,
    onBack: () -> Unit,
    onLeave: () -> Unit,
) {
    QuestionDialog(onBack) {
        Text(
            pluralStringResource(Res.plurals.leaving_ask_title, unchecked.size, unchecked.size),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
        val named = if (unchecked.size > NAMED) unchecked.take(NAMED - 1) else unchecked
        named.forEach { UncheckedRow(it) }
        if (named.size < unchecked.size) {
            Text(stringResource(Res.string.leaving_ask_more, unchecked.size - named.size))
        }
        AppButton(stringResource(Res.string.leaving_ask_back), onBack, Modifier.fillMaxWidth())
        TextButton(onLeave, Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(Res.string.leaving_ask_leave))
        }
    }
}

/** A question whose answers stand one under the other, so that long ones at large text keep apart (AC-127). */
@Composable
private fun QuestionDialog(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(color = MaterialTheme.colorScheme.background, shape = MaterialTheme.shapes.large) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(MaterialTheme.spacing.screen),
                content = content,
            )
        }
    }
}

/** A thing by its name, with its room, or that it is one to take. */
@Composable
private fun UncheckedRow(thing: Checked) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
        ) {
            Text(itemName(thing.item), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            val where = if (thing.item.isTake) stringResource(Res.string.leaving_take) else roomName(thing.item)
            where?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Says that another list's check isn't finished, and asks which of the two to go on with (AC-40). */
@Composable
internal fun OtherCheckDialog(
    otherName: String,
    name: String,
    onContinue: () -> Unit,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
) {
    QuestionDialog(onDismiss) {
        Text(
            stringResource(Res.string.leaving_other_title, otherName),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
        AppButton(stringResource(Res.string.leaving_other_continue, otherName), onContinue, Modifier.fillMaxWidth())
        TextButton(onStart, Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(Res.string.leaving_other_start, name), textAlign = TextAlign.Center)
        }
    }
}
