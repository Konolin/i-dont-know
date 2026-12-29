package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.StarterList

internal fun toLists(
    lists: List<ListEntity>,
    items: List<ItemEntity>,
): List<LeavingList> {
    val byList = items.groupBy { it.listId }
    return lists.map { list ->
        val (takes, checks) = byList[list.id].orEmpty().partition { it.isTake }
        LeavingList(
            id = list.id,
            name = list.name,
            starter = StarterList.entries.find { it.name == list.starterCode },
            checks = checks.map { it.toDomain() },
            takes = takes.map { it.toDomain() },
        )
    }
}

internal fun ItemEntity.toDomain() =
    Item(
        id = id,
        thing = ReadyThing.entries.find { it.code == catalogCode },
        name = name,
        picture = picture,
        kind = Kind.entries.find { it.name == kind },
        state = ItemState.entries.find { it.name == state },
        temperature = temperature,
        wordReady = wordReady,
        room = Room.entries.find { it.name == roomCode },
        roomText = roomText,
        alwaysPhoto = alwaysPhoto,
    )
