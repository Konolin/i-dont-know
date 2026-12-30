package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.OwnThing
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
        ownId = ownId,
        isTake = isTake,
        name = name,
        picture = picture,
        kind = Kind.entries.find { it.name == kind },
        state = ItemState.entries.find { it.name == state },
        temperature = temperature,
        wordReady = wordReady,
        wordOther = wordOther,
        room = Room.entries.find { it.name == roomCode },
        roomText = roomText,
        alwaysPhoto = alwaysPhoto,
        onlyWhenEmpty = onlyWhenEmpty,
        onlyToday = onlyToday,
    )

internal fun OwnThingEntity.toDomain() =
    OwnThing(
        id = id,
        name = name,
        picture = picture,
        isTake = isTake,
        kind = Kind.entries.find { it.name == kind },
        state = ItemState.entries.find { it.name == state },
        temperature = temperature,
        wordReady = wordReady,
        wordOther = wordOther,
        room = Room.entries.find { it.name == roomCode },
        roomText = roomText,
        alwaysPhoto = alwaysPhoto,
        onlyWhenEmpty = onlyWhenEmpty,
    )

/** The item as [draft] sets it up. */
internal fun ItemEntity.with(draft: ItemDraft) =
    copy(
        name = draft.name?.value,
        picture = draft.picture,
        kind = draft.check?.kind?.name,
        wordReady =
            draft.check
                ?.words
                ?.ready
                ?.value,
        wordOther =
            draft.check
                ?.words
                ?.other
                ?.value,
        temperature = draft.check?.temperature,
        state = draft.check?.state?.name,
        roomCode = (draft.check?.room as? ItemRoom.Ready)?.room?.name,
        roomText = (draft.check?.room as? ItemRoom.Typed)?.name?.value,
        alwaysPhoto = draft.check?.alwaysPhoto == true,
        onlyWhenEmpty = draft.check?.onlyWhenEmpty == true,
    )

/** The thing under Yours as [draft] sets it up. A thing of the user's own always has a name. */
internal fun OwnThingEntity.with(draft: ItemDraft) =
    copy(
        name = draft.name?.value ?: name,
        picture = draft.picture,
        kind = draft.check?.kind?.name,
        wordReady =
            draft.check
                ?.words
                ?.ready
                ?.value,
        wordOther =
            draft.check
                ?.words
                ?.other
                ?.value,
        temperature = draft.check?.temperature,
        state = draft.check?.state?.name,
        roomCode = (draft.check?.room as? ItemRoom.Ready)?.room?.name,
        roomText = (draft.check?.room as? ItemRoom.Typed)?.name?.value,
        alwaysPhoto = draft.check?.alwaysPhoto == true,
        onlyWhenEmpty = draft.check?.onlyWhenEmpty == true,
    )

/** This thing with what differs between [before] and [after]. */
internal fun OwnThingEntity.takingOver(
    before: ItemEntity,
    after: ItemEntity,
): OwnThingEntity {
    // What it can be, what it should be and the words for that are one choice.
    val isSameChoice = before.choice() == after.choice()
    val isSameRoom = before.roomCode == after.roomCode && before.roomText == after.roomText
    return copy(
        name = after.name.takeIf { it != before.name } ?: name,
        picture = after.picture.takeIf { it != before.picture } ?: picture,
        kind = if (isSameChoice) kind else after.kind,
        state = if (isSameChoice) state else after.state,
        temperature = if (isSameChoice) temperature else after.temperature,
        wordReady = if (isSameChoice) wordReady else after.wordReady,
        wordOther = if (isSameChoice) wordOther else after.wordOther,
        roomCode = if (isSameRoom) roomCode else after.roomCode,
        roomText = if (isSameRoom) roomText else after.roomText,
        alwaysPhoto = if (before.alwaysPhoto == after.alwaysPhoto) alwaysPhoto else after.alwaysPhoto,
        onlyWhenEmpty = if (before.onlyWhenEmpty == after.onlyWhenEmpty) onlyWhenEmpty else after.onlyWhenEmpty,
    )
}

private fun ItemEntity.choice() = listOf(kind, state, temperature, wordReady, wordOther)
