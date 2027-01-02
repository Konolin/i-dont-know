package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Brought
import com.konolin.idontknow.addons.boweltracker.domain.Cabinet
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Money
import com.konolin.idontknow.addons.boweltracker.domain.ObserveShownDuckUseCase
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.domain.changedMinutes
import com.konolin.idontknow.addons.boweltracker.domain.earned
import com.konolin.idontknow.addons.boweltracker.domain.entryTime
import com.konolin.idontknow.addons.boweltracker.domain.guessMinutes
import com.konolin.idontknow.addons.boweltracker.domain.kindLine
import com.konolin.idontknow.addons.boweltracker.domain.payFor
import com.konolin.idontknow.addons.boweltracker.domain.timeZone
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import com.konolin.idontknow.core.location.LocationProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** What the user can change on the form, apart from the description. */
data class FormValues(
    val date: LocalDate,
    /** Hours and minutes. */
    val time: LocalTime,
    val rating: Rating? = null,
    /** In the order they were picked (AC-71). */
    val kinds: List<EntryKind> = emptyList(),
    val place: Place? = null,
    val stoolType: StoolType? = null,
    val minutes: Minutes? = null,
    val location: EntryLocation? = null,
)

/** What the form says below the minutes while the place is Work (AC-88). */
sealed interface Earnings {
    data class Counted(
        val money: Money,
    ) : Earnings

    /** There is no pay in the settings to count with. */
    data object NoPay : Earnings

    /** An entry that was stored at Work without pay stays without (AC-100). */
    data object SavedWithoutPay : Earnings
}

sealed interface EntryFormUiState {
    /** Only until what the form starts with is read. */
    data object Loading : EntryFormUiState

    /** Something the form needs can't be read (AC-50). */
    data object Failed : EntryFormUiState

    /** The entry that was to be edited isn't there any more. */
    data object Gone : EntryFormUiState

    data class Editing(
        val values: FormValues,
        val dateLabel: DateLabel,
        /** The values differ from those the form opened with. The description is not part of this. */
        val changed: Boolean,
        val openedDescription: String,
        val ownPlaces: List<Place.Own>,
        val duck: Duck,
        val line: DuckLine,
        val timeInFuture: Boolean,
        /** The minutes are the duck's guess, which follows the kinds until the user changes them (AC-86). */
        val minutesGuessed: Boolean,
        /** Null while there is nothing to say: not at Work, or without minutes. */
        val earnings: Earnings?,
        val saving: Boolean,
        val saveFailed: Boolean,
        /** The entry is stored: the form closes, after [brought] if there is something to show. */
        val saved: Boolean,
        /** What the new entry brought, to show before the form closes (AC-74, AC-75). */
        val brought: Brought?,
        /** The choice of the duck that just moved in is being stored. */
        val choosingDuck: Boolean,
        /** The duck that just moved in was chosen: there is nothing left to show. */
        val duckChosen: Boolean,
        /** The choice of the duck that just moved in could not be stored. */
        val duckFailed: Boolean,
        val locating: Locating,
    ) : EntryFormUiState {
        val canSave: Boolean get() = values.rating != null && !saving
    }
}

/** What the form opened with, which stays, and what is on it now. */
private data class Form(
    val entry: BowelEntry?,
    val openedAt: Instant,
    val timeZone: TimeZone,
    val opened: FormValues,
    val openedDescription: String,
    val values: FormValues = opened,
    val line: DuckLine,
    val minutesGuessed: Boolean = false,
    val timeInFuture: Boolean = false,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
    val saved: Boolean = false,
    val brought: Brought? = null,
    val choosingDuck: Boolean = false,
    val duckChosen: Boolean = false,
    val duckFailed: Boolean = false,
)

private sealed interface Loaded {
    data object Not : Loaded

    data object Failed : Loaded

    data object Gone : Loaded

    data class Yes(
        val form: Form,
    ) : Loaded
}

/** The entry form, for a new entry, or for the entry with [id]. */
@Suppress("LongParameterList") // One for each thing the form reads or writes.
class EntryFormViewModel(
    private val id: Uuid?,
    private val repository: BowelEntryRepository,
    places: PlaceRepository,
    private val settings: BowelSettingsRepository,
    observeShownDuck: ObserveShownDuckUseCase,
    private val clock: Clock,
    private val currentTimeZone: () -> TimeZone,
    private val worker: CoroutineDispatcher,
    locationProvider: LocationProvider,
) : ViewModel() {
    /** The field's own state, so that typing never waits for the rest of the screen. */
    val description = TextFieldState()

    private val loaded = MutableStateFlow<Loaded>(Loaded.Not)

    internal val location =
        LocationSearch(locationProvider, viewModelScope) { found ->
            loaded.change { copy(values = values.copy(location = found)) }
        }

    private val form = combine(loaded, location.state, ::Pair)

    val state: StateFlow<EntryFormUiState> =
        combine(form, places.places, settings.settings, observeShownDuck()) { (loaded, locating), own, stored, duck ->
            when {
                loaded is Loaded.Failed || own is Outcome.Failure || stored is Outcome.Failure -> {
                    EntryFormUiState.Failed
                }

                loaded is Loaded.Gone -> {
                    EntryFormUiState.Gone
                }

                loaded is Loaded.Yes && own is Outcome.Success && stored is Outcome.Success -> {
                    // "Today" is the day it is where the phone is, also for an entry logged somewhere else (AC-47).
                    val today = clock.now().toLocalDateTime(currentTimeZone()).date
                    loaded.form.toState(own.value, stored.value, duck, today).copy(locating = locating)
                }

                else -> {
                    EntryFormUiState.Loading
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), EntryFormUiState.Loading)

    init {
        viewModelScope.launch {
            // The pay of an entry at Work comes from the settings, so nothing is saved while they can't be read.
            loaded.value =
                when (val read = settings.settings.first()) {
                    is Outcome.Failure -> {
                        Loaded.Failed
                    }

                    is Outcome.Success -> {
                        if (id == null) {
                            Loaded.Yes(newForm(clock.now(), currentTimeZone(), guess = read.value.guessMinutes))
                        } else {
                            load(id)
                        }
                    }
                }
        }
    }

    fun pickDate(date: LocalDate) = loaded.change { copy(values = values.copy(date = date), timeInFuture = false) }

    fun pickTime(time: LocalTime) = loaded.change { copy(values = values.copy(time = time), timeInFuture = false) }

    fun rate(rating: Rating) =
        loaded.change {
            copy(values = values.copy(rating = rating), line = DuckLine.ForRating(rating))
        }

    fun toggle(kind: EntryKind) =
        loaded.change {
            val kinds = if (kind in values.kinds) values.kinds - kind else values.kinds + kind
            val minutes = if (minutesGuessed) guessMinutes(kinds) else values.minutes
            copy(values = values.copy(kinds = kinds, minutes = minutes), line = kindLine(kinds))
        }

    fun pickType(type: StoolType?) = loaded.change { copy(values = values.copy(stoolType = type)) }

    /** One minute more or less, by the user: from then on the minutes are theirs and not a guess (AC-83, AC-86). */
    fun changeMinutes(change: Int) =
        loaded.change {
            val minutes = changedMinutes(values.minutes, change)
            copy(
                values = values.copy(minutes = minutes),
                minutesGuessed = false,
                line = minutes?.let(DuckLine::ForMinutes) ?: line,
            )
        }

    /** Picks [place], or no place if it is the picked one (AC-19). */
    fun toggle(place: Place) =
        loaded.change { copy(values = values.copy(place = place.takeUnless { it == values.place })) }

    fun save() {
        val form = (loaded.value as? Loaded.Yes)?.form
        val rating = form?.values?.rating
        if (rating == null || form.saving || form.saved) return
        // Kept to the second as long as the user leaves date and time alone, and not checked then (AC-49).
        val untouched = form.values.date == form.opened.date && form.values.time == form.opened.time
        val picked = LocalDateTime(form.values.date, form.values.time)
        val occurredAt = if (untouched) form.openedAt else entryTime(picked, form.timeZone)
        if (!untouched && occurredAt > clock.now()) {
            loaded.change { copy(timeInFuture = true) }
        } else {
            store(form, form.draft(occurredAt, rating, description.text.toString()))
        }
    }

    private fun store(
        form: Form,
        draft: EntryDraft,
    ) {
        // Saving while the phone is still looking saves the entry without a position (AC-36).
        location.cancel()
        loaded.change { copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            // Leaving the form doesn't stop the write.
            var added: Uuid? = null
            val failed =
                withContext(NonCancellable) {
                    if (id == null) {
                        val result = repository.add(draft, form.timeZone)
                        added = (result as? Outcome.Success)?.value
                        result is Outcome.Failure
                    } else {
                        repository.update(id, draft) != null
                    }
                }
            // Only a new entry is celebrated (AC-25).
            val brought = added?.let { repository.broughtBy(it, currentTimeZone(), worker) }
            loaded.change { copy(saving = false, saveFailed = failed, saved = !failed, brought = brought) }
        }
    }

    /** Puts the duck that just moved in on the toilet (AC-75). */
    fun useDuck(duck: Duck) {
        val form = (loaded.value as? Loaded.Yes)?.form
        if (form == null || form.choosingDuck) return
        loaded.change { copy(choosingDuck = true, duckFailed = false) }
        viewModelScope.launch {
            // Leaving the screen doesn't stop the write.
            val error = withContext(NonCancellable) { settings.change { it.copy(duck = duck) } }
            loaded.change { copy(choosingDuck = false, duckChosen = error == null, duckFailed = error != null) }
        }
    }

    private suspend fun load(id: Uuid): Loaded =
        when (val entries = repository.entries.first()) {
            is Outcome.Failure -> {
                Loaded.Failed
            }

            is Outcome.Success -> {
                val entry = entries.value.find { it.id == id }
                if (entry == null) Loaded.Gone else Loaded.Yes(formOf(entry, currentTimeZone(), description))
            }
        }
}

private fun MutableStateFlow<Loaded>.change(edit: Form.() -> Form) =
    update { if (it is Loaded.Yes) Loaded.Yes(it.form.edit()) else it }

/** Null also while the entries can't be read: then there is nothing to show (AC-50). */
private suspend fun BowelEntryRepository.broughtBy(
    entry: Uuid,
    timeZone: TimeZone,
    worker: CoroutineDispatcher,
): Brought? {
    val all = entries.first() as? Outcome.Success ?: return null
    return withContext(worker) { Cabinet.broughtBy(entry, all.value, timeZone) }
}

private fun newForm(
    now: Instant,
    timeZone: TimeZone,
    guess: Boolean,
): Form {
    val local = now.toLocalDateTime(timeZone)
    return Form(
        entry = null,
        openedAt = now,
        timeZone = timeZone,
        opened = FormValues(local.date, local.time.toMinutes(), minutes = guessMinutes(emptyList()).takeIf { guess }),
        minutesGuessed = guess,
        openedDescription = "",
        line = DuckLine.Ask,
    )
}

/** The form for [entry], with its notes put into [description]. */
private fun formOf(
    entry: BowelEntry,
    deviceTimeZone: TimeZone,
    description: TextFieldState,
): Form {
    val timeZone = entry.timeZone(deviceTimeZone)
    val local = entry.occurredAt.toLocalDateTime(timeZone)
    val text = entry.description.value
    description.edit { replace(0, length, text) }
    return Form(
        entry = entry,
        openedAt = entry.occurredAt,
        timeZone = timeZone,
        opened =
            FormValues(
                date = local.date,
                time = local.time.toMinutes(),
                rating = entry.rating,
                kinds = entry.kinds.sorted(),
                place = entry.place,
                stoolType = entry.stoolType,
                minutes = entry.minutes,
                location = entry.location,
            ),
        openedDescription = text,
        line = DuckLine.ForRating(entry.rating),
    )
}

private fun LocalTime.toMinutes() = LocalTime(hour, minute)

private fun Form.draft(
    occurredAt: Instant,
    rating: Rating,
    description: String,
) = EntryDraft(
    occurredAt = occurredAt,
    rating = rating,
    kinds = values.kinds.toSet(),
    stoolType = values.stoolType,
    minutes = values.minutes,
    place = values.place,
    location = values.location,
    // The field takes no more than fits.
    description = checkNotNull(EntryDescription.of(description)),
)

private fun Form.toState(
    ownPlaces: List<Place.Own>,
    settings: BowelSettings,
    duck: Duck,
    today: LocalDate,
) = EntryFormUiState.Editing(
    values = values,
    dateLabel = DateLabel.of(values.date, today),
    changed = values.copy(kinds = values.kinds.sorted()) != opened,
    openedDescription = openedDescription,
    ownPlaces = ownPlaces,
    duck = duck,
    line = line,
    minutesGuessed = minutesGuessed,
    earnings = earnings(settings),
    timeInFuture = timeInFuture,
    saving = saving,
    saveFailed = saveFailed,
    saved = saved,
    brought = brought,
    choosingDuck = choosingDuck,
    duckChosen = duckChosen,
    duckFailed = duckFailed,
    locating = Locating.IDLE,
)

/** Worked out from the minutes on the form and the pay the entry would be saved with (AC-88). */
private fun Form.earnings(settings: BowelSettings): Earnings? {
    val work = Place.BuiltIn(PlaceTag.WORK)
    val minutes = values.minutes
    if (values.place != work || minutes == null) return null
    val pay = payFor(entry, values.place, settings)
    return when {
        pay != null -> Earnings.Counted(pay.earned(minutes))
        entry?.place == work -> Earnings.SavedWithoutPay
        else -> Earnings.NoPay
    }
}
