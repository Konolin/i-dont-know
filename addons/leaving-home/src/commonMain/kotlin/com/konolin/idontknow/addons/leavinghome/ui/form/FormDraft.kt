package com.konolin.idontknow.addons.leavinghome.ui.form

import com.konolin.idontknow.addons.leavinghome.domain.CheckSetup
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemName
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.Word
import com.konolin.idontknow.addons.leavinghome.domain.Words

/** What would be saved, or null while something is missing (AC-26, AC-29). */
internal fun draftOf(
    editing: ItemFormUiState.Editing,
    typed: Texts,
    defaults: Defaults,
): ItemDraft? {
    val name = ItemName.of(typed.name) ?: return null
    val choices = editing.choices
    val asksWords = !editing.isTake && choices.kind == Kind.WORDS
    val words = if (asksWords) wordsOf(typed) else null
    val check =
        if (editing.isTake) {
            null
        } else {
            CheckSetup(
                choices.kind,
                choices.state,
                choices.temperature.takeIf { choices.kind == Kind.TEMPERATURE },
                words?.takeUnless { it.ready.value to it.other.value == defaults.words },
                choices.room,
                choices.alwaysPhoto,
                choices.onlyWhenEmpty,
            )
        }
    val kept = name.takeUnless { editing.target is FormTarget.OnList && it.value == defaults.name }
    return ItemDraft(kept, choices.picture, check).takeUnless { asksWords && words == null }
}

/** Both words, or null while one is missing or they say the same. */
private fun wordsOf(typed: Texts): Words? {
    val ready = Word.of(typed.ready)
    val other = Word.of(typed.other)
    val isComplete = ready != null && other != null && !ready.value.equals(other.value, ignoreCase = true)
    return if (isComplete) Words(ready, other) else null
}
