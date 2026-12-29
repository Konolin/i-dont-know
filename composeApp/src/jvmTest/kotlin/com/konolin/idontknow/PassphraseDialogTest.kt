package com.konolin.idontknow

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.export.PassphraseDialog
import com.konolin.idontknow.export.PassphraseDialogState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class PassphraseDialogTest {
    @Test
    fun `AC-42 the passphrase isn't in the state that Android saves to disk`() =
        runComposeUiTest {
            val state = PassphraseDialogState(FakeAddon())
            val saved = SaveableStateRegistry(restoredValues = null, canBeSaved = { true })
            setContent {
                CompositionLocalProvider(LocalSaveableStateRegistry provides saved) {
                    AppTheme { PassphraseDialog(state, isPreparing = false, onConfirm = {}, onCancel = {}) }
                }
            }

            type(PASSPHRASE_15, repeated = PASSPHRASE_15)

            assertEquals(PASSPHRASE_15, state.passphrase.text.toString())
            assertFalse(
                PASSPHRASE_15 in
                    saved
                        .performSave()
                        .values
                        .flatten()
                        .joinToString(),
            )
        }
}
