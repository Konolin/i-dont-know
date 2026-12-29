package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.BowelTrackerUnderTest
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.coroutines.flow.first
import okio.FileSystem
import okio.SYSTEM
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.uuid.Uuid

private val PLACE_ID = Uuid.parse("00000000-0000-0000-0000-000000000001")

private val place = BowelPlaceEntity(PLACE_ID, "Test place", NOW, NOW)

private val entry =
    BowelEntryEntity(
        id = Uuid.parse("00000000-0000-0000-0000-000000000002"),
        occurredAt = NOW,
        timeZoneId = "Europe/Berlin",
        ratingHalfPoints = 6,
        kinds = "EASY",
        stoolType = 4,
        minutes = 8,
        tag = "WORK",
        placeId = null,
        payPerHourTenThousandths = 250_000,
        payCurrency = "EUR",
        latitude = 10.5,
        longitude = 20.25,
        accuracyMeters = 5.0,
        description = "Test note",
        createdAt = NOW,
        updatedAt = NOW,
    )

private val settingsRow =
    BowelSettingsEntity(
        id = Uuid.parse("00000000-0000-0000-0000-000000000003"),
        duck = "CLASSIC",
        payAmountHundredths = 2_500,
        payCurrency = "EUR",
        payPeriod = "HOUR",
        hoursPerDay = 8,
        guessMinutes = true,
        createdAt = NOW,
        updatedAt = NOW,
    )

/** A row this app never writes fails the whole read and the export, instead of being left out of both (AC-50). */
class UnreadableRowTest {
    @Test
    fun `the rows the cases below are made from can be read and exported`() =
        storageTest {
            database.write {
                it.places().insert(place)
                it.entries().insert(entry)
                it.settings().insert(settingsRow)
            }

            assertEquals(1, listed().size)
            assertEquals(1, listedPlaces().size)
            assertIs<Outcome.Success<*>>(settings.settings.first())
            assertIs<ExportResult.Success>(data.export())
        }

    @Test
    fun `AC-50 an unreadable entry fails the list and the export`() {
        val cases =
            mapOf(
                "unknown tag" to entry.copy(tag = "GYM", payPerHourTenThousandths = null, payCurrency = null),
                "unknown kind" to entry.copy(kinds = "EASY,EXPLOSIVE"),
                "empty kind" to entry.copy(kinds = "EASY,"),
                "unknown currency" to entry.copy(payCurrency = "XXX"),
                "rating below range" to entry.copy(ratingHalfPoints = -1),
                "rating above range" to entry.copy(ratingHalfPoints = 11),
                "type below range" to entry.copy(stoolType = 0),
                "type above range" to entry.copy(stoolType = 8),
                "minutes below range" to entry.copy(minutes = 0),
                "minutes above range" to entry.copy(minutes = 181),
                "both tag and place" to entry.copy(placeId = PLACE_ID),
                "place id without a place" to
                    entry.copy(
                        tag = null,
                        placeId = Uuid.parse("00000000-0000-0000-0000-000000000009"),
                        payPerHourTenThousandths = null,
                        payCurrency = null,
                    ),
                "pay without currency" to entry.copy(payCurrency = null),
                "currency without pay" to entry.copy(payPerHourTenThousandths = null),
                "pay of zero" to entry.copy(payPerHourTenThousandths = 0),
                "pay at home" to entry.copy(tag = "HOME"),
                "pay without a place" to entry.copy(tag = null),
                "no latitude" to entry.copy(latitude = null),
                "no longitude" to entry.copy(longitude = null),
                "no accuracy" to entry.copy(accuracyMeters = null),
                "latitude out of range" to entry.copy(latitude = 90.5),
                "infinite accuracy" to entry.copy(accuracyMeters = Double.POSITIVE_INFINITY),
                "accuracy that SQLite stores as null" to entry.copy(accuracyMeters = Double.NaN),
                "only a latitude" to entry.copy(longitude = null, accuracyMeters = null),
                "description too long" to entry.copy(description = "a".repeat(501)),
            )

        cases.forEach { (case, row) ->
            storageTest {
                database.write {
                    it.places().insert(place)
                    it.entries().insert(row)
                }

                val failed = Outcome.Failure(BowelTrackerError.StorageFailed)
                assertEquals(failed, entries.entries.first(), case)
                assertExportFails(case)
            }
        }
    }

    @Test
    fun `AC-50 an unreadable place fails the places and the export`() {
        val cases =
            mapOf(
                "blank name" to place.copy(name = "   "),
                "name too long" to place.copy(name = "a".repeat(31)),
            )

        cases.forEach { (case, row) ->
            storageTest {
                database.write { it.places().insert(row) }

                assertEquals(Outcome.Failure(BowelTrackerError.StorageFailed), places.places.first(), case)
                assertExportFails(case)
            }
        }
    }

    @Test
    fun `AC-50 unreadable settings fail the settings and the export and are not overwritten`() {
        val cases =
            mapOf(
                "unknown duck" to settingsRow.copy(duck = "PIGEON"),
                "unknown currency" to settingsRow.copy(payCurrency = "XXX"),
                "unknown period" to settingsRow.copy(payPeriod = "WEEK"),
                "hours below range" to settingsRow.copy(hoursPerDay = 0),
                "hours above range" to settingsRow.copy(hoursPerDay = 17),
                "amount of zero" to settingsRow.copy(payAmountHundredths = 0),
                "amount above range" to settingsRow.copy(payAmountHundredths = 100_000_000_000),
            )

        cases.forEach { (case, row) ->
            storageTest {
                database.write { it.settings().insert(row) }
                val failed = Outcome.Failure(BowelTrackerError.StorageFailed)

                assertEquals(failed, settings.settings.first(), case)
                assertExportFails(case)
                assertEquals(
                    BowelTrackerError.StorageFailed,
                    settings.change { it.copy(guessMinutes = false) },
                    case,
                )
                assertEquals(row, database.read(null) { it.settings().find() }, case)
                assertEquals(failed, entries.add(draft(place = AT_WORK), BERLIN), case)
                assertEquals(emptyList(), listed(), case)
            }
        }
    }

    @Test
    fun `AC-50 a database that can't be opened is a failure everywhere and never looks empty`() =
        storageTest {
            // SQLite can't open a directory.
            FileSystem.SYSTEM.createDirectories(root / "databases" / "bowel-tracker.db" / "in-the-way")
            val failed = Outcome.Failure(BowelTrackerError.StorageFailed)

            assertEquals(failed, entries.entries.first())
            assertEquals(failed, places.places.first())
            assertEquals(failed, settings.settings.first())
            assertEquals(failed, entries.add(draft(), BERLIN))
            assertEquals(Exportable.UNKNOWN, data.exportable())
            assertExportFails("directory in the way")
            assertEquals(TodayStatus.Unknown, data.today())
        }

    private suspend fun BowelTrackerUnderTest.assertExportFails(case: String) =
        assertEquals(ExportResult.Failure(AddonDataFailure.STORAGE), data.export(), case)
}
