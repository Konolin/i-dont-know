package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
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
suspend fun ComposeUiTest.waitForText(text: StringResource) =
    waitUntilExactlyOneExists(hasText(getString(text)), timeoutMillis = 5_000)

suspend fun Koin.addToHouse(vararg addons: FakeAddon) = addons.forEach { get<AddedAddonsRepository>().add(it.id) }
