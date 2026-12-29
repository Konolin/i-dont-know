package com.konolin.idontknow.addons.boweltracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.HoursPerDay
import com.konolin.idontknow.addons.boweltracker.domain.MAX_OWN_PLACES
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.isSameAs
import com.konolin.idontknow.addons.boweltracker.domain.paidPer
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Which card a setting is on. */
enum class Setting { PAY, GUESS }

/** A place in the list, with the number of entries at it (AC-107). */
data class PlaceRow(
    val place: Place,
    val entries: Int,
)

/** What is asked on top of the settings. */
sealed interface SettingsDialog {
    data object NewPlace : SettingsDialog

    data object PickCurrency : SettingsDialog

    data class EditPlace(
        val place: Place.Own,
    ) : SettingsDialog

    data class DeletePlace(
        val place: Place.Own,
        val entries: Int,
        val deleting: Boolean = false,
        val failed: Boolean = false,
    ) : SettingsDialog
}

sealed interface BowelSettingsUiState {
    /** Only until what is shown is read. */
    data object Loading : BowelSettingsUiState

    /** It can't be read now (AC-50). */
    data object Failed : BowelSettingsUiState

    data class Loaded(
        val guessMinutes: Boolean,
        val pay: PaySettings,
        val places: List<PlaceRow>,
        /** The card whose last change wasn't stored, if the last one wasn't (AC-96). */
        val saveFailed: Setting?,
        /** How many changes of the pay weren't stored since the screen opened. */
        val payFailures: Int,
        val dialog: SettingsDialog?,
    ) : BowelSettingsUiState {
        val placesFull: Boolean get() = places.count { it.place is Place.Own } >= MAX_OWN_PLACES
    }
}

/** A new pay, and the pay to bring back if the user switches the period back. */
private data class PayChange(
    val pay: PaySettings,
    val beforeSwitch: PaySettings?,
)

/** What the screen adds to what is stored. */
private data class Asking(
    val saveFailed: Setting? = null,
    val payFailures: Int = 0,
    val dialog: SettingsDialog? = null,
)

class BowelSettingsViewModel(
    private val settings: BowelSettingsRepository,
    private val places: PlaceRepository,
    entries: BowelEntryRepository,
) : ViewModel() {
    private val asking = MutableStateFlow(Asking())

    val state: StateFlow<BowelSettingsUiState> =
        combine(settings.settings, places.places, entries.entries, asking) { stored, own, all, asking ->
            if (stored is Outcome.Success && own is Outcome.Success && all is Outcome.Success) {
                BowelSettingsUiState.Loaded(
                    guessMinutes = stored.value.guessMinutes,
                    pay = stored.value.pay,
                    places = rows(own.value, all.value),
                    saveFailed = asking.saveFailed,
                    payFailures = asking.payFailures,
                    dialog = asking.dialog,
                )
            } else {
                BowelSettingsUiState.Failed
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), BowelSettingsUiState.Loading)

    /** The pay before the last change of its period, until the amount or the hours are changed (AC-98). */
    private var beforeSwitch: PaySettings? = null

    /** One change at a time, so that the next one knows whether this one was stored. */
    private val writes = Mutex()

    /** The switch shows what is stored, so after a failure it shows the old value again. */
    fun setGuess(on: Boolean) = store(Setting.GUESS) { it.copy(guessMinutes = on) }

    /** A change of currency keeps the number (AC-98). */
    fun setCurrency(currency: Currency) = storePay { pay, before -> PayChange(pay.copy(currency = currency), before) }

    /** Switching back without another change in between brings the earlier amount back (AC-98). */
    fun setPeriod(period: PayPeriod) =
        storePay { pay, before ->
            if (period == pay.period) return@storePay PayChange(pay, before)
            val earlier = before?.takeIf { it.period == period }
            val switched =
                if (earlier ==
                    null
                ) {
                    pay.paidPer(period)
                } else {
                    pay.copy(period = period, amount = earlier.amount)
                }
            PayChange(switched, beforeSwitch = pay)
        }

    fun setAmount(amount: PayAmount?) =
        storePay { pay, before -> PayChange(pay.copy(amount = amount), before.takeIf { amount == pay.amount }) }

    fun changeHours(change: Int) =
        storePay { pay, before ->
            val hours = HoursPerDay.of(pay.hoursPerDay.value + change) ?: return@storePay PayChange(pay, before)
            PayChange(pay.copy(hoursPerDay = hours), beforeSwitch = null)
        }

    /** What [edit] says to keep for switching back counts only once its pay is stored. */
    private fun storePay(edit: (PaySettings, PaySettings?) -> PayChange) {
        var keep: PaySettings? = null
        store(Setting.PAY, stored = { beforeSwitch = keep }) { settings ->
            val change = edit(settings.pay, beforeSwitch)
            keep = change.beforeSwitch
            settings.copy(pay = change.pay)
        }
    }

    private fun store(
        card: Setting,
        stored: () -> Unit = {},
        edit: (BowelSettings) -> BowelSettings,
    ) {
        viewModelScope.launch {
            writes.withLock {
                // Leaving the screen doesn't stop the write.
                val failed = withContext(NonCancellable) { settings.change(edit) != null }
                if (!failed) stored()
                val payFailed = failed && card == Setting.PAY
                asking.update {
                    it.copy(saveFailed = card.takeIf { failed }, payFailures = it.payFailures + if (payFailed) 1 else 0)
                }
            }
        }
    }

    fun ask(dialog: SettingsDialog?) {
        asking.value = asking.value.copy(dialog = dialog)
    }

    fun delete() {
        val dialog = asking.value.dialog as? SettingsDialog.DeletePlace ?: return
        if (dialog.deleting) return
        ask(dialog.copy(deleting = true, failed = false))
        viewModelScope.launch {
            // Leaving the screen doesn't stop it.
            val failed = withContext(NonCancellable) { places.delete(dialog.place.id) != null }
            ask(if (failed) dialog.copy(failed = true) else null)
        }
    }

    private fun rows(
        own: List<Place.Own>,
        entries: List<BowelEntry>,
    ): List<PlaceRow> {
        val builtIn = PlaceTag.entries.map { Place.BuiltIn(it) }
        return (builtIn + own).map { place ->
            PlaceRow(place, entries = entries.count { it.place?.isSameAs(place) == true })
        }
    }
}
