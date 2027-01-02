package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LastLeft
import com.konolin.idontknow.addons.leavinghome.domain.Mark
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.domain.shouldBe

internal fun stampOf(code: String?): Stamp? = Stamp.entries.find { it.code == code }

internal fun CheckEntity.toLastLeft(): LastLeft? = endedAt?.let { LastLeft(id, it, summaryDismissed) }

/** An ended check with [items], which are in walking order. */
internal fun CheckEntity.toEnded(items: List<CheckItemEntity>): EndedCheck? {
    val (takes, checks) = items.partition { it.isTake }
    return endedAt?.let {
        EndedCheck(
            id = id,
            listId = listId,
            timeZoneId = timeZoneId,
            startedAt = startedAt,
            endedAt = it,
            isClosed = isClosed,
            stamp = stampOf(stamp),
            checks = checks.map { row -> row.toChecked() },
            takes = takes.map { row -> row.toChecked() },
        )
    }
}

/** The copy that was made when the check ended (AC-57). Its tick counted then, so it counts now. */
private fun CheckItemEntity.toChecked(): Checked {
    val item =
        Item(
            id = itemId,
            thing = ReadyThing.entries.find { it.code == catalogCode },
            ownId = ownId,
            isTake = isTake,
            name = name,
            picture = picture.orEmpty(),
            kind = Kind.entries.find { it.name == kind },
            state = ItemState.entries.find { it.name == state },
            temperature = temperature,
            wordReady = wordReady,
            wordOther = wordOther,
            room = Room.entries.find { it.name == roomCode },
            roomText = roomText,
            alwaysPhoto = false,
            onlyWhenEmpty = false,
            onlyToday = false,
        )
    return Checked(item, Mark(tickedAt = tickedAt, tickedFor = item.shouldBe, isSkipped = skipped, note = note))
}
