package com.konolin.idontknow.addons.leavinghome.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Settings
import com.konolin.idontknow.addons.leavinghome.domain.SettingsRepository
import com.konolin.idontknow.addons.leavinghome.domain.isKeptLongEnough
import com.konolin.idontknow.addons.leavinghome.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Clock

/** What couldn't be done. */
enum class SettingsFailure {
    /** A change wasn't stored (AC-109). */
    SAVE,

    /** The older checks couldn't be deleted, so nothing was changed (AC-110). */
    DELETE,
}

sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data object Failed : SettingsUiState

    data class Loaded(
        val settings: Settings,
        /** The shorter time the user chose, while they are asked whether to delete what is older (AC-106). */
        val asking: Int?,
        val failure: SettingsFailure?,
    ) : SettingsUiState
}

class SettingsViewModel(
    private val stored: SettingsRepository,
    history: CheckHistoryRepository,
    private val clock: Clock,
) : ViewModel() {
    private data class Own(
        val asking: Int? = null,
        val failure: SettingsFailure? = null,
    )

    private val own = MutableStateFlow(Own())
    private var checks: List<EndedCheck> = emptyList()

    val state: StateFlow<SettingsUiState> =
        combine(stored.settings, history.all, own) { settings, all, own ->
            if (settings !is Outcome.Success || all !is Outcome.Success) {
                SettingsUiState.Failed
            } else {
                checks = all.value
                SettingsUiState.Loaded(settings.value, own.asking, own.failure)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), SettingsUiState.Loading)

    fun setStamps(isOn: Boolean) = store(SettingsFailure.SAVE) { stored.setStamps(isOn) }

    /** Keeps checks for [days], after asking if that deletes some of them now (AC-106). */
    fun keepFor(days: Int?) {
        val current = (state.value as? SettingsUiState.Loaded)?.settings?.historyDays
        if ((state.value !is SettingsUiState.Loaded) || days == current) return
        val isShorter = days != null && (current == null || days < current)
        val now = clock.now()
        if (isShorter && checks.any { isKeptLongEnough(it.endedAt, days, now) }) {
            own.update { it.copy(asking = days) }
        } else {
            store(SettingsFailure.SAVE) { stored.setHistoryDays(days) }
        }
    }

    fun confirm() {
        val days = own.value.asking ?: return
        own.update { it.copy(asking = null) }
        store(SettingsFailure.DELETE) { stored.setHistoryDays(days) }
    }

    fun cancel() = own.update { it.copy(asking = null) }

    fun failureShown() = own.update { it.copy(failure = null) }

    private fun store(
        failure: SettingsFailure,
        change: suspend () -> LeavingHomeError?,
    ) {
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the write.
            val error = withContext(NonCancellable) { change() }
            if (error != null) own.update { it.copy(failure = failure) }
        }
    }
}
