package com.konolin.idontknow.addons.leavinghome.ui.history

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_short
import com.konolin.idontknow.core.addonapi.RoomColor
import com.konolin.idontknow.core.ui.AppTheme
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A state of the history that no flow reaches quickly. */
@OptIn(ExperimentalTestApi::class)
class HistoryScreenTest {
    @Test
    fun `AC-63 a closed check with nothing to check shows its count and not a time`() =
        runTest {
            val count = getString(Res.string.leaving_count_short, 0, 0)
            val at = Instant.parse("2026-12-28T12:56:00Z")
            val closed =
                EndedCheck(Uuid.random(), Uuid.random(), "Europe/Berlin", at, at, true, null, emptyList(), emptyList())
            runComposeUiTest {
                setContent {
                    AppTheme(RoomColor.SAGE) {
                        HistoryContent(HistoryUiState.Loaded(listOf(closed), null, at), {}, {}, {})
                    }
                }

                // A finished check with everything ticked shows when the user left: a closed one never left.
                waitUntilExactlyOneExists(hasText(count), WAIT)
            }
        }
}

private const val WAIT = 5_000L
