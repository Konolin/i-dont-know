package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.StarterList
import com.konolin.idontknow.addons.leavinghome.domain.StarterThing
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Older than anything the user does, so that an import keeps the user's change (AC-8). */
internal val STARTER_TIME = Instant.parse("2026-01-01T00:00:00Z")

/** The rows of the starter lists. Their ids are the same on every phone. */
internal class StarterRows {
    val lists: List<ListEntity> =
        StarterList.entries.map { list ->
            ListEntity(
                id = listId(list),
                name = null,
                starterCode = list.name,
                position = list.ordinal,
                silentOn = null,
                createdAt = STARTER_TIME,
                updatedAt = STARTER_TIME,
            )
        }

    val items: List<ItemEntity> =
        StarterList.entries.flatMap { list ->
            val (take, check) = list.things.partition { it.thing.check == null }
            listOf(check, take).flatMap { section ->
                section.mapIndexed { position, starter ->
                    // Numbered by its place in this list, which doesn't change when the collection does (AC-8).
                    starter.toRow(list, position, number = list.things.indexOf(starter) + 1)
                }
            }
        }

    private fun StarterThing.toRow(
        list: StarterList,
        position: Int,
        number: Int,
    ): ItemEntity {
        val defaults = thing.check
        return ItemEntity(
            id = fixedId(list.ordinal + 1, number),
            listId = listId(list),
            catalogCode = thing.code,
            ownId = null,
            isTake = defaults == null,
            name = null,
            picture = thing.code,
            kind = defaults?.kind?.name,
            wordReady = null,
            wordOther = null,
            temperature = temperature ?: defaults?.temperature,
            state = defaults?.state?.name,
            roomCode = defaults?.room?.let(Room::name),
            roomText = null,
            alwaysPhoto = false,
            onlyWhenEmpty = defaults?.onlyWhenEmpty == true,
            onlyToday = false,
            position = position,
            createdAt = STARTER_TIME,
            updatedAt = STARTER_TIME,
        )
    }

    private fun listId(list: StarterList): Uuid = fixedId(list.ordinal + 1, 0)

    private fun fixedId(
        list: Int,
        thing: Int,
    ): Uuid {
        val last = (list * THINGS_PER_LIST + thing).toString().padStart(ID_DIGITS, '0')
        return Uuid.parse("00000000-0000-4000-8000-$last")
    }

    private companion object {
        const val THINGS_PER_LIST = 1000
        const val ID_DIGITS = 12
    }
}
