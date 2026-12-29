package com.konolin.idontknow.addons.addontemplate

import com.konolin.idontknow.addons.addontemplate.data.AddonTemplateDatabase
import com.konolin.idontknow.addons.addontemplate.domain.NoteRepository
import com.konolin.idontknow.addons.addontemplate.domain.NoteText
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

class AddonTemplateContractTest : AddonContractTests() {
    override fun open(clock: Clock): AddonUnderTest = NotesUnderTest(FakeClock(clock.now()))
}

/** Notes on empty storage. */
internal class NotesUnderTest(
    private val clock: FakeClock,
) : StoredAddonUnderTest(AddonTemplateAddon(), clock) {
    val repository = koin.get<NoteRepository>()
    val database = koin.get<AddonDatabaseHolder<AddonTemplateDatabase>>(named(addon.id.value))

    override suspend fun addRecord(time: Instant): Uuid {
        val before = ids()
        val now = clock.time
        clock.time = time
        assertNull(repository.add(checkNotNull(NoteText.of("Test note"))))
        clock.time = now
        return (ids() - before).single()
    }

    override suspend fun deleteRecord(id: Uuid) = assertNull(repository.delete(id))

    override suspend fun deletedRecordIds(): Set<Uuid> =
        database.read(emptySet()) { rows ->
            rows
                .deletedRecords()
                .all()
                .map { it.id }
                .toSet()
        }

    private suspend fun ids() =
        database.read(emptySet()) { rows ->
            rows
                .notes()
                .all()
                .map { it.id }
                .toSet()
        }
}
