package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.ObserveShownDuckUseCase
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.localDateTime
import com.konolin.idontknow.addons.boweltracker.domain.stats.AllTimeStats
import com.konolin.idontknow.addons.boweltracker.domain.stats.CalendarMonth
import com.konolin.idontknow.addons.boweltracker.domain.stats.CompanyTime
import com.konolin.idontknow.addons.boweltracker.domain.stats.LocalEntry
import com.konolin.idontknow.addons.boweltracker.domain.stats.ObserveStatsEntriesUseCase
import com.konolin.idontknow.addons.boweltracker.domain.stats.movedBy
import com.konolin.idontknow.addons.boweltracker.ui.STOP_AFTER_MILLIS
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

enum class StatsTab { CALENDAR, COMPANY, TIERS }

/** What the tabs show. */
sealed interface StatsData {
    /** Only until the entries are read. */
    data object Loading : StatsData

    /** The entries, the places or the settings can't be read now (AC-50). */
    data object Failed : StatsData

    data class Loaded(
        val entries: Int,
        /** The date of the oldest entry, or null without entries. */
        val since: LocalDate?,
        val today: LocalDate,
        val duck: Duck,
        val calendar: CalendarMonth,
        val company: CompanyTime,
        /** Null without entries. */
        val allTime: AllTimeStats?,
    ) : StatsData
}

data class StatsUiState(
    val tab: StatsTab = StatsTab.CALENDAR,
    val content: StatsData = StatsData.Loading,
)

/** What the user looks at on the calendar. */
private data class Looking(
    val month: YearMonth? = null,
    val day: LocalDate? = null,
)

/** What is worked out from the entries, once for every change of them. */
private data class Worked(
    val dates: List<LocalDate>,
    val since: LocalDate?,
    val today: LocalDate,
    val allTime: AllTimeStats?,
    val company: CompanyTime,
)

class StatsViewModel(
    observeEntries: ObserveStatsEntriesUseCase,
    observeShownDuck: ObserveShownDuckUseCase,
    private val clock: Clock,
    private val currentTimeZone: () -> TimeZone,
    worker: CoroutineDispatcher,
) : ViewModel() {
    private val tab = MutableStateFlow(StatsTab.CALENDAR)
    private val looking = MutableStateFlow(Looking())

    private val worked =
        observeEntries()
            .map { if (it is Outcome.Success) work(it.value) else null }
            .flowOn(worker)

    val state: StateFlow<StatsUiState> =
        combine(worked, observeShownDuck(), tab, looking) { worked, duck, tab, looking ->
            StatsUiState(tab, content(worked, duck, looking))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), StatsUiState())

    fun open(opened: StatsTab) {
        tab.value = opened
    }

    fun previousMonth() = move(-1)

    fun nextMonth() = move(1)

    fun pick(day: LocalDate) = looking.update { it.copy(day = day) }

    private fun move(months: Int) {
        val calendar = (state.value.content as? StatsData.Loaded)?.calendar ?: return
        val allowed = if (months < 0) calendar.hasBefore else calendar.hasAfter
        if (allowed) looking.value = Looking(month = calendar.month.movedBy(months))
    }

    private fun work(entries: List<BowelEntry>): Worked {
        val zone = currentTimeZone()
        val local = entries.map { LocalEntry(it, it.localDateTime(zone)) }
        val today = clock.now().toLocalDateTime(zone).date
        return Worked(
            dates = local.map { it.at.date },
            // They are newest first.
            since = local.lastOrNull()?.at?.date,
            today = today,
            allTime = AllTimeStats.of(local),
            company = CompanyTime.of(local, today, zone),
        )
    }

    private fun content(
        worked: Worked?,
        duck: Duck,
        looking: Looking,
    ): StatsData =
        if (worked == null) {
            StatsData.Failed
        } else {
            StatsData.Loaded(
                entries = worked.dates.size,
                since = worked.since,
                today = worked.today,
                duck = duck,
                calendar = CalendarMonth.of(worked.dates, worked.today, looking.month, looking.day),
                company = worked.company,
                allTime = worked.allTime,
            )
        }
}
