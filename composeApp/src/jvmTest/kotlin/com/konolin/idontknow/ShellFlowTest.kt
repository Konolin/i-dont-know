package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.core.storage.AddedAddonsRepository
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.runFlowTest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin

/** Runs [test] on the whole app with these [addons] instead of the registered ones, and with real storage. */
fun runShellTest(
    vararg addons: FakeAddon,
    test: FlowTest.() -> Unit,
) = runFlowTest(
    start = { files -> startShell(files, addons.toList()) },
    screen = { shell -> App(shell) },
    test = test,
)

/** Storage works on real threads, so what it changes is on the screen a moment later. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.waitUntilShown(text: StringResource) =
    waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

suspend fun Koin.addToHouse(vararg addons: FakeAddon) = addons.forEach { get<AddedAddonsRepository>().add(it.id) }

/** Taps the button or item that shows [text], once it is there. */
suspend fun ComposeUiTest.tap(text: StringResource) {
    waitUntilShown(text)
    onNodeWithText(getString(text)).performClick()
}

/** Taps an item of the bottom bar. Its label can be on the screen too, so it is looked up as an item. */
suspend fun ComposeUiTest.openTab(label: StringResource) {
    onNode(isSelectable() and hasText(getString(label))).performClick()
}
