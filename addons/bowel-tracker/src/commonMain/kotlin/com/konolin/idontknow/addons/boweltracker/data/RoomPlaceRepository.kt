package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.checkName
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.uuid.Uuid

class RoomPlaceRepository(
    private val database: AddonDatabaseHolder<BowelTrackerDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : PlaceRepository {
    override val places: Flow<Outcome<List<Place.Own>>> =
        database
            .observe(empty = emptyList()) { it.places().observeAll() }
            .map<_, Outcome<List<Place.Own>>> { rows -> Outcome.Success(rows.map { it.toDomain() }) }
            .answerStorageFailure(log, "places: read", failed = Outcome.Failure(BowelTrackerError.StorageFailed))

    override suspend fun add(
        name: PlaceName,
        builtInNames: Collection<String>,
    ): Outcome<Place.Own> {
        val place = Place.Own(Uuid.random(), name)
        val error =
            changeInTransaction("places: add") { database ->
                checkName(name, database.ownPlaces(), builtInNames)?.let { return@changeInTransaction it }
                // Later than every other place, so that it comes last also when the phone's clock was set back (AC-19).
                val lastAdded = database.places().all().maxOfOrNull { it.createdAt }
                val now = if (lastAdded == null) clock.now() else clock.nowAfter(lastAdded)
                database.places().insert(BowelPlaceEntity(place.id, name.value, createdAt = now, updatedAt = now))
                null
            }
        return if (error == null) Outcome.Success(place) else Outcome.Failure(error)
    }

    override suspend fun rename(
        id: Uuid,
        name: PlaceName,
        builtInNames: Collection<String>,
    ): BowelTrackerError? =
        changeInTransaction("places: rename") { database ->
            val place = database.places().find(id) ?: return@changeInTransaction BowelTrackerError.NotFound
            checkName(name, database.ownPlaces(), builtInNames, renamed = id)?.let { return@changeInTransaction it }
            database.places().update(place.copy(name = name.value, updatedAt = clock.nowAfter(place.updatedAt)))
            null
        }

    override suspend fun delete(id: Uuid): BowelTrackerError? =
        changeInTransaction("places: delete") { database ->
            // Gone already is what the user wanted.
            val place = database.places().find(id) ?: return@changeInTransaction null
            database.entries().clearPlace(id, clock.now())
            database.places().delete(id)
            database.deletedRecords().insert(DeletedRecordEntity(id, clock.nowAfter(place.updatedAt)))
            null
        }

    private suspend fun BowelTrackerDatabase.ownPlaces() = places().all().map { it.toDomain() }

    private suspend fun changeInTransaction(
        task: String,
        change: suspend (BowelTrackerDatabase) -> BowelTrackerError?,
    ): BowelTrackerError? =
        answerStorageFailure<BowelTrackerError?>(log, task, failed = BowelTrackerError.StorageFailed) {
            database.write { it.withWriteTransaction { change(it) } }
        }
}
