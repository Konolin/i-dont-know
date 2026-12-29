package com.konolin.idontknow.export

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.security.Passphrase
import com.konolin.idontknow.domain.AddonDataSource
import com.konolin.idontknow.domain.ExportState
import com.konolin.idontknow.domain.Exporter
import com.konolin.idontknow.domain.House
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExportUiState(
    /** The addons that have something to export, in catalog order. Null until every addon has answered. */
    val addons: List<Addon>? = null,
    /** The dialog, while it is open. */
    val dialog: PassphraseDialogState? = null,
    /** What the last export is doing. While it runs no other one can be started (AC-47). */
    val export: ExportState = ExportState.None,
)

/**
 * What the user types in the passphrase dialog for [addon]. It lives in memory only and is gone when the dialog closes:
 * it must not go into Compose's or Android's saved state, which Android writes to disk.
 */
@Stable
class PassphraseDialogState(
    val addon: Addon,
) {
    val passphrase = TextFieldState()
    val repeated = TextFieldState()

    /** What is typed in the first field, once it is long enough. */
    private val longEnough: Passphrase? get() = Passphrase.of(passphrase.text.toString())
    private val isRepeated: Boolean get() = passphrase.text.contentEquals(repeated.text)

    /** Whether to say that the passphrase is too short (AC-39). */
    val isTooShort: Boolean get() = passphrase.text.isNotEmpty() && longEnough == null

    /** Whether to say that the fields differ (AC-40). Not before the user has started to repeat it. */
    val isMismatch: Boolean get() = repeated.text.isNotEmpty() && !isRepeated

    /** The passphrase to lock the file with, or null while something is still wrong with it. */
    val confirmed: Passphrase? get() = longEnough.takeIf { isRepeated }
}

class ExportViewModel(
    house: House,
    data: AddonDataSource,
    private val exporter: Exporter,
) : ViewModel() {
    private val addons =
        flow {
            // All registered ones, because a removed addon may have kept its data (AC-26). One that can't tell is
            // listed too: leaving it out would look as if its data were gone (AC-46).
            emit(house.registered.filter { data.of(it).exportable() != Exportable.NOTHING })
        }
    private val dialog = MutableStateFlow<PassphraseDialogState?>(null)

    val state: StateFlow<ExportUiState> =
        combine(addons, dialog, exporter.state) { addons, dialog, export ->
            ExportUiState(addons, dialog, export)
        }
            // Not only while the screen is visible: a dialog that is closed in the meantime takes its passphrase along.
            .stateIn(viewModelScope, SharingStarted.Eagerly, ExportUiState())

    /** Asks for a passphrase first (AC-38). */
    fun choose(addon: Addon) {
        dialog.value = PassphraseDialogState(addon)
    }

    fun closeDialog() {
        dialog.value = null
    }

    /** Exports the addon the dialog is about. The dialog stays open until the file is ready (AC-47). */
    fun export(passphrase: Passphrase) {
        val addon = dialog.value?.addon ?: return
        viewModelScope.launch { exporter.export(addon, passphrase, onPrepared = ::closeDialog) }
    }
}
