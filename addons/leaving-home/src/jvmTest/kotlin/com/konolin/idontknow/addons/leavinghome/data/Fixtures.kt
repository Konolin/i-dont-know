package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.useWriterConnection
import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.testing.FakeClock
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal val NOW = Instant.parse("2026-12-29T12:00:00Z")

/** Runs [test] on leaving home with empty storage of its own. */
internal fun storageTest(test: suspend LeavingHomeUnderTest.() -> Unit) =
    runTest {
        val subject = LeavingHomeUnderTest(FakeClock(NOW))
        try {
            subject.test()
        } finally {
            subject.close()
        }
    }

/** An obviously made-up id that ends in [number]. */
internal fun testId(number: Int): Uuid = Uuid.parse("00000000-0000-4000-9000-${number.toString().padStart(12, '0')}")

/** A time [milliseconds] after 1970, so that each column of a test row can have its own. */
internal fun at(milliseconds: Long): Instant = Instant.fromEpochMilliseconds(milliseconds)

/** Leaves with the list, and says only why that failed, if it did. */
internal suspend fun CheckEndingRepository.leave(listId: Uuid): LeavingHomeError? =
    (finish(listId) as? Outcome.Failure)?.error

/** Runs [statement] on the database: for rows no DAO can write yet, and for triggers. */
internal suspend fun LeavingHomeUnderTest.sql(statement: String) {
    database.write { rows ->
        rows.useWriterConnection { connection -> connection.usePrepared(statement) { it.step() } }
    }
}

/** The first column of every row [query] finds. */
internal suspend fun LeavingHomeUnderTest.column(query: String): List<String> =
    database.read(emptyList()) { rows ->
        rows.useWriterConnection { connection ->
            connection.usePrepared(query) { statement ->
                buildList { while (statement.step()) add(statement.getText(0)) }
            }
        }
    }

internal suspend fun LeavingHomeUnderTest.exported(): JsonObject {
    val result = assertIs<ExportResult.Success>(data.export())
    return Json.parseToJsonElement(result.json.decodeToString()).jsonObject
}
