package com.konolin.idontknow.addons.leavinghome

import com.konolin.idontknow.addons.leavinghome.data.CheckEntity
import com.konolin.idontknow.addons.leavinghome.data.LeavingHomeDatabase
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.OwnThingRepository
import com.konolin.idontknow.addons.leavinghome.domain.SettingsRepository
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.testing.AddonContractTests
import com.konolin.idontknow.core.testing.AddonUnderTest
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.StoredAddonUnderTest
import org.koin.core.qualifier.named
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class LeavingHomeContractTest : AddonContractTests() {
    override fun open(clock: Clock): AddonUnderTest = LeavingHomeUnderTest(FakeClock(clock.now()))
}

/** Leaving home on empty storage. */
internal class LeavingHomeUnderTest(
    val clock: FakeClock,
) : StoredAddonUnderTest(LeavingHomeAddon(), clock) {
    val lists = koin.get<ListRepository>()
    val items = koin.get<ItemRepository>()
    val ownThings = koin.get<OwnThingRepository>()
    val checks = koin.get<CheckRepository>()
    val endings = koin.get<CheckEndingRepository>()
    val history = koin.get<CheckHistoryRepository>()
    val settings = koin.get<SettingsRepository>()
    val database = koin.get<AddonDatabaseHolder<LeavingHomeDatabase>>(named(addon.id.value))

    /** A record is a check the user left with. The screens that write one come with 004 T6. */
    override suspend fun addRecord(time: Instant): Uuid {
        val check = endedCheck(time)
        database.write { it.checks().insertCheck(check) }
        return check.id
    }

    override suspend fun deleteRecord(id: Uuid) = assertNull(history.delete(id))

    override suspend fun deletedRecordIds(): Set<Uuid> =
        database.read(emptySet()) { rows ->
            rows
                .deletedRecords()
                .all()
                .map { it.id }
                .toSet()
        }
}

/** A check that ended at [time]: the user left then, or the app closed it. */
internal fun endedCheck(
    time: Instant,
    closed: Boolean = false,
) = CheckEntity(
    id = Uuid.random(),
    listId = Uuid.random(),
    listName = "Test list",
    listCode = null,
    timeZoneId = "Europe/Berlin",
    startedAt = time,
    endedAt = time,
    isClosed = closed,
    stamp = null,
    summaryDismissed = false,
    stayHome = false,
    changedAt = time,
    nudged = false,
    createdAt = time,
    updatedAt = time,
)
