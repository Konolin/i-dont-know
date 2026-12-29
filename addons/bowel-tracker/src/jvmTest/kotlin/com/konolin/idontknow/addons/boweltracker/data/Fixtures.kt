package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.useWriterConnection
import com.konolin.idontknow.addons.boweltracker.BowelTrackerUnderTest
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.testing.FakeClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZoneContext
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** 2026-12-07 10:00 UTC. */
internal val NOW = Instant.fromEpochMilliseconds(1_796_637_600_000)

internal val BERLIN = TimeZoneContext.System.get("Europe/Berlin")

internal val AT_WORK = Place.BuiltIn(PlaceTag.WORK)
internal val AT_HOME = Place.BuiltIn(PlaceTag.HOME)

/** The names the screen would show for the built-in places (spec 001, User-facing text). */
internal val BUILT_IN_NAMES = listOf("Home", "Work", "Friend's home")

/** Runs [test] on empty storage, with a clock that shows [NOW] until the test moves it. */
internal fun storageTest(test: suspend BowelTrackerUnderTest.() -> Unit) =
    runTest {
        val bowel = BowelTrackerUnderTest(FakeClock(NOW))
        try {
            bowel.test()
        } finally {
            bowel.close()
        }
    }

internal fun rating(halfPoints: Int): Rating = checkNotNull(Rating.ofHalfPoints(halfPoints))

internal fun placeName(text: String): PlaceName = checkNotNull(PlaceName.of(text))

internal fun draft(
    occurredAt: Instant = NOW,
    place: Place? = null,
    halfPoints: Int = 6,
): EntryDraft = EntryDraft(occurredAt = occurredAt, rating = rating(halfPoints), place = place)

internal suspend fun BowelTrackerUnderTest.addEntry(draft: EntryDraft = draft()): Uuid =
    assertIs<Outcome.Success<Uuid>>(entries.add(draft, BERLIN)).value

internal suspend fun BowelTrackerUnderTest.listed(): List<BowelEntry> =
    assertIs<Outcome.Success<List<BowelEntry>>>(entries.entries.first()).value

internal suspend fun BowelTrackerUnderTest.entry(id: Uuid): BowelEntry = listed().single { it.id == id }

internal suspend fun BowelTrackerUnderTest.addPlace(name: String): Place.Own =
    assertIs<Outcome.Success<Place.Own>>(places.add(placeName(name), BUILT_IN_NAMES)).value

internal suspend fun BowelTrackerUnderTest.listedPlaces(): List<Place.Own> =
    assertIs<Outcome.Success<List<Place.Own>>>(places.places.first()).value

/** Paid [hundredths] an hour in euro. Null takes the pay away. */
internal suspend fun BowelTrackerUnderTest.payPerHour(hundredths: Long?) {
    val pay =
        PaySettings(
            amount = hundredths?.let { checkNotNull(PayAmount.ofHundredths(it)) },
            currency = Currency.EUR,
            period = PayPeriod.HOUR,
        )
    assertNull(settings.change { it.copy(pay = pay) })
}

internal suspend fun BowelTrackerUnderTest.deletedRecords(): List<DeletedRecordEntity> =
    database.read(emptyList()) { it.deletedRecords().all() }

/** Changes the database itself, such as with a trigger that makes SQLite refuse a write. */
internal suspend fun BowelTrackerUnderTest.changeFile(sql: String) =
    database.write { rows ->
        rows.useWriterConnection { connection -> connection.usePrepared(sql) { it.step() } }
    }
