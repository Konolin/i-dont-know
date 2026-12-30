package com.konolin.idontknow.addons.leavinghome.ui.check

/** What the user can do from the sheet of a thing. */
internal class SheetActions(
    val onClose: () -> Unit,
    val onNote: () -> Unit,
    val onSkip: (Boolean) -> Unit,
    val onToggle: () -> Unit,
)
