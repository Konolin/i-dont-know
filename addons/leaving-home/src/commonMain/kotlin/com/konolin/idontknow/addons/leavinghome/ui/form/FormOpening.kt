package com.konolin.idontknow.addons.leavinghome.ui.form

import com.konolin.idontknow.addons.leavinghome.domain.DEFAULT_TEMPERATURE
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.OwnThing
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.RoomName
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_full
import com.konolin.idontknow.addons.leavinghome.ui.nameResource
import com.konolin.idontknow.addons.leavinghome.ui.picturesFor
import org.jetbrains.compose.resources.getString
import kotlin.uuid.Uuid

/** What is typed in the form's fields. */
internal data class Texts(
    val name: String = "",
    val ready: String = "",
    val other: String = "",
)

/** The name and words that a ready-made thing has by itself: kept as these, they stay in the phone's words. */
internal class Defaults(
    val name: String? = null,
    val words: Pair<String, String>? = null,
)

/** The form as it starts. */
internal class Opened(
    val state: ItemFormUiState,
    val texts: Texts = Texts(),
    val defaults: Defaults = Defaults(),
)

/** What the form shows for [target], opened for the list with [listId]. */
internal suspend fun openForm(
    listId: Uuid,
    target: FormTarget,
    lists: Outcome<List<LeavingList>>,
    ownThings: Outcome<List<OwnThing>>,
): Opened {
    if (lists !is Outcome.Success || ownThings !is Outcome.Success) return Opened(ItemFormUiState.Failed)
    // Those of the things on the lists and under Yours, each once whatever its capitals (AC-30).
    val typed =
        lists.value.flatMap { it.checks }.mapNotNull { it.roomText } + ownThings.value.mapNotNull { it.roomText }
    val rooms = typed.distinctBy { it.lowercase() }
    val opened =
        lists.value.find { it.id == listId }?.let { list ->
            when (target) {
                is FormTarget.New -> {
                    val choices = FormChoices(picturesFor(target.isTake).first())
                    Opened(ItemFormUiState.Editing(target, target.isTake, null, list, rooms, choices, choices))
                }

                is FormTarget.OnList -> {
                    (list.checks + list.takes).find { it.id == target.itemId }?.let {
                        openItem(
                            it,
                            target,
                            list,
                            rooms,
                        )
                    }
                }

                is FormTarget.Own -> {
                    ownThings.value.find { it.id == target.ownId }?.let { openOwn(it, target, rooms) }
                }
            }
        }
    // What was to be edited is gone: there is nothing to show.
    return opened ?: Opened(ItemFormUiState.Done)
}

private suspend fun openItem(
    item: Item,
    target: FormTarget,
    list: LeavingList,
    rooms: List<String>,
): Opened {
    val ownName = item.thing?.let { getString(it.nameResource) }
    val words =
        if (item.thing != null && item.kind == Kind.WORDS) {
            getString(Res.string.leaving_word_full) to getString(Res.string.leaving_word_empty)
        } else {
            null
        }
    val choices =
        choices(
            item.picture,
            item.kind,
            item.state,
            item.temperature,
            room(item.room, item.roomText),
            item.alwaysPhoto,
            item.onlyWhenEmpty,
        )
    val texts =
        Texts(
            item.name ?: ownName.orEmpty(),
            item.wordReady ?: words?.first.orEmpty(),
            item.wordOther ?: words?.second.orEmpty(),
        )
    val editing = ItemFormUiState.Editing(target, item.isTake, item.ownId, list, rooms, choices, choices)
    return Opened(editing, texts, Defaults(ownName, words))
}

private fun openOwn(
    thing: OwnThing,
    target: FormTarget,
    rooms: List<String>,
): Opened {
    val choices =
        choices(
            thing.picture,
            thing.kind,
            thing.state,
            thing.temperature,
            room(thing.room, thing.roomText),
            thing.alwaysPhoto,
            thing.onlyWhenEmpty,
        )
    val editing = ItemFormUiState.Editing(target, thing.isTake, thing.id, null, rooms, choices, choices)
    return Opened(editing, Texts(thing.name, thing.wordReady.orEmpty(), thing.wordOther.orEmpty()))
}

private fun room(
    ready: Room?,
    typed: String?,
): ItemRoom? = ready?.let(ItemRoom::Ready) ?: typed?.let(RoomName::of)?.let(ItemRoom::Typed)

/** A thing to take has no kind or state: the form keeps those it starts with, and doesn't save them. */
@Suppress("LongParameterList") // What an item and a thing under Yours both have.
private fun choices(
    picture: String,
    kind: Kind?,
    state: ItemState?,
    temperature: Int?,
    room: ItemRoom?,
    alwaysPhoto: Boolean,
    onlyWhenEmpty: Boolean,
) = FormChoices(
    picture = picture,
    kind = kind ?: Kind.ON_OFF,
    state = state ?: ItemState.OFF,
    temperature = temperature ?: DEFAULT_TEMPERATURE,
    room = room,
    alwaysPhoto = alwaysPhoto,
    onlyWhenEmpty = onlyWhenEmpty,
)
