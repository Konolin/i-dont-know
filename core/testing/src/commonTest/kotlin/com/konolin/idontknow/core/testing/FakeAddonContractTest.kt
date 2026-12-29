package com.konolin.idontknow.core.testing

import com.konolin.idontknow.core.addonapi.AddonData
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** [FakeAddon] keeps the promises of a real addon, so a shell test that uses it sees what the user would. */
class FakeAddonContractTest : AddonContractTests() {
    override fun open(clock: Clock): AddonUnderTest =
        object : AddonUnderTest {
            private val fake = FakeAddonData(clock)
            override val addon = FakeAddon(quickAction = FakeAddon.quickAction(), data = fake)
            override val data: AddonData =
                koinApplication { modules(addon.koinModule) }.koin.get(named(addon.id.value))

            override suspend fun addRecord(time: Instant): Uuid = fake.add(time)

            override suspend fun deleteRecord(id: Uuid) = fake.delete(id)

            override suspend fun deletedRecordIds(): Set<Uuid> = fake.deletedRecordIds

            override fun files(): Set<String> = if (fake.hasFile) setOf("fake-addon-1.db") else emptySet()

            override suspend fun close() = Unit
        }
}
