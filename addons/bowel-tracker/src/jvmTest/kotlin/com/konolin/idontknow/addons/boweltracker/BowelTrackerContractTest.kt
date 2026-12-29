package com.konolin.idontknow.addons.boweltracker

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.boweltracker.data.BowelTrackerDatabase
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.testing.AddonContractTests
import com.konolin.idontknow.core.testing.AddonUnderTest
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.StoredAddonUnderTest
import kotlinx.datetime.TimeZoneContext
import org.koin.core.qualifier.named
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class BowelTrackerContractTest : AddonContractTests() {
    override fun open(clock: Clock): AddonUnderTest = BowelTrackerUnderTest(FakeClock(clock.now()))
}

/** The bowel tracker on empty storage. */
internal class BowelTrackerUnderTest(
    val clock: FakeClock,
) : StoredAddonUnderTest(BowelTrackerAddon(), clock) {
    val entries = koin.get<BowelEntryRepository>()
    val places = koin.get<PlaceRepository>()
    val settings = koin.get<BowelSettingsRepository>()
    val database = koin.get<AddonDatabaseHolder<BowelTrackerDatabase>>(named(addon.id.value))
    val log = koin.get<Logger>()

    override suspend fun addRecord(time: Instant): Uuid {
        val now = clock.time
        clock.time = time
        val draft = EntryDraft(occurredAt = time, rating = checkNotNull(Rating.ofHalfPoints(6)))
        val added = assertIs<Outcome.Success<Uuid>>(entries.add(draft, TimeZoneContext.System.get("Europe/Berlin")))
        clock.time = now
        return added.value
    }

    override suspend fun deleteRecord(id: Uuid) = assertNull(entries.delete(id))

    override suspend fun deletedRecordIds(): Set<Uuid> =
        database.read(emptySet()) { rows ->
            rows
                .deletedRecords()
                .all()
                .map { it.id }
                .toSet()
        }
}
