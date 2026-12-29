package com.konolin.idontknow.addons.leavinghome.ui.form

import com.konolin.idontknow.addons.leavinghome.domain.Kind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.Uuid

private const val NAME = "Test thing"

/** What a ready-made thing has by itself, in made-up words. */
private val READY = Defaults("Test ready thing", "test full" to "test empty")

class FormDraftTest {
    @Test
    fun `AC-26 nothing can be saved without a name of 1 to 40 characters`() {
        for (isTake in listOf(false, true)) {
            val editing = editing(isTake = isTake)

            assertNull(draftOf(editing, Texts(""), Defaults()))
            assertNull(draftOf(editing, Texts("   "), Defaults()))
            assertNull(draftOf(editing, Texts("a".repeat(41)), Defaults()))
            assertEquals("a".repeat(40), draftOf(editing, Texts("a".repeat(40)), Defaults())?.name?.value)
            assertEquals(NAME, draftOf(editing, Texts("  $NAME  "), Defaults())?.name?.value)
        }
    }

    @Test
    fun `AC-29 own words can be saved only when both are there and differ in more than capitals`() {
        val editing = editing(FormChoices("bowl", Kind.WORDS))
        val long = "a".repeat(21)

        val refused =
            listOf(
                "" to "",
                "test one" to "",
                "" to "test two",
                "test one" to "   ",
                "test one" to "test one",
                "test one" to "  TEST One ",
                long to "test two",
                "test one" to long,
            )
        assertEquals(
            emptyList(),
            refused.filter { (ready, other) -> draftOf(editing, Texts(NAME, ready, other), Defaults()) != null },
        )

        val words = draftOf(editing, Texts(NAME, "  test one ", "test two"), Defaults())?.check?.words
        assertEquals("test one" to "test two", words?.ready?.value to words?.other?.value)
    }

    @Test
    fun `AC-29 words are neither asked for nor saved for another kind`() {
        val editing = editing(FormChoices("oven", Kind.ON_OFF))

        val draft = draftOf(editing, Texts(NAME, "test same", "test same"), Defaults())

        assertNotNull(draft?.check)
        assertNull(draft.check.words)
    }

    @Test
    fun `AC-24 a thing to take is saved with a name and a picture only`() {
        // What the form keeps in the background for a thing to take is not saved, and doesn't hold saving back.
        val editing = editing(FormChoices("umbrella", Kind.WORDS, alwaysPhoto = true), isTake = true)

        val draft = draftOf(editing, Texts(NAME), Defaults())

        assertNotNull(draft)
        assertEquals("umbrella", draft.picture)
        assertNull(draft.check)
    }

    @Test
    fun `AC-28 the temperature is saved for a temperature only`() {
        val warm = FormChoices("thermostat", Kind.TEMPERATURE, temperature = 21)

        assertEquals(21, draftOf(editing(warm), Texts(NAME), Defaults())?.check?.temperature)
        assertNull(draftOf(editing(warm.copy(kind = Kind.ON_OFF)), Texts(NAME), Defaults())?.check?.temperature)
    }

    @Test
    fun `AC-14 a ready-made thing that keeps its own name and words stores neither`() {
        val editing = editing(FormChoices("bowl", Kind.WORDS), target = FormTarget.OnList(Uuid.random()))

        val draft = draftOf(editing, Texts("  Test ready thing ", "test full", "test empty"), READY)

        assertNotNull(draft?.check)
        assertNull(draft.name)
        assertNull(draft.check.words)
    }

    @Test
    fun `AC-14 a changed name or word of a ready-made thing is stored`() {
        val editing = editing(FormChoices("bowl", Kind.WORDS), target = FormTarget.OnList(Uuid.random()))

        val draft = draftOf(editing, Texts(NAME, "test full", "test other"), READY)

        assertEquals(NAME, draft?.name?.value)
        val words = draft?.check?.words
        assertEquals("test full" to "test other", words?.ready?.value to words?.other?.value)
    }

    private fun editing(
        choices: FormChoices = FormChoices("oven"),
        isTake: Boolean = false,
        target: FormTarget = FormTarget.New(isTake),
    ) = ItemFormUiState.Editing(target, isTake, null, null, emptyList(), choices, choices)
}
