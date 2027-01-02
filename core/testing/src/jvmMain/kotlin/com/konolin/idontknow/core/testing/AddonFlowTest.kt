package com.konolin.idontknow.core.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.AddonNavigator
import org.koin.compose.KoinIsolatedContext
import org.koin.core.module.Module
import kotlin.time.Clock

/**
 * [runFlowTest] for the screens of one addon, without the shell: it starts on the addon's start screen. That the addon
 * works inside the shell is for the tests of `composeApp`.
 */
public fun runAddonFlowTest(
    addon: Addon,
    clock: Clock = Clock.System,
    test: FlowTest.() -> Unit,
): Unit = runAddonFlowTest(addon, clock, fontScale = 1f, test = test)

/** The same with text [fontScale] times its usual size. */
public fun runAddonFlowTest(
    addon: Addon,
    clock: Clock = Clock.System,
    fontScale: Float,
    test: FlowTest.() -> Unit,
): Unit = runAddonFlowTest(addon, clock, fontScale, extra = emptyList(), test = test)

/**
 * The same with [extra] modules for what the shell binds beside storage, the clock and the log, such as
 * `FakeLocationProvider.module()`.
 */
public fun runAddonFlowTest(
    addon: Addon,
    clock: Clock = Clock.System,
    fontScale: Float = 1f,
    extra: List<Module>,
    test: FlowTest.() -> Unit,
): Unit =
    runFlowTest(
        start = { files -> startAddon(addon, files, clock, extra) },
        screen = { app ->
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                KoinIsolatedContext(app) { AddonScreens(addon) }
            }
        },
        test = test,
    )

/**
 * Changes the database of [addon] behind the app's back, between two [FlowTest.launchApp]. A trigger that refuses a
 * write is the way to make storage fail for real (`testing-kmp`, Flow tests).
 */
public fun FlowTest.changeDatabase(
    addon: AddonId,
    sql: String,
) {
    val connection = BundledSQLiteDriver().open((root / "databases" / "$addon.db").toString())
    connection.execSQL(sql) // input-safety-ignore: only tests call this, with SQL they wrote themselves
    connection.close()
}

/** The number in the first column of the first row [query] finds in the database of [addon], between two launches. */
public fun FlowTest.databaseNumber(
    addon: AddonId,
    query: String,
): Long {
    val connection = BundledSQLiteDriver().open((root / "databases" / "$addon.db").toString())
    val statement = connection.prepare(query) // input-safety-ignore: only tests call this, with SQL they wrote
    statement.step()
    val number = statement.getLong(0)
    statement.close()
    connection.close()
    return number
}

/**
 * Holds the database of [addon] the way another writer would, so that the app stores nothing until this is closed. For
 * what a screen does while a write is under way.
 */
public fun FlowTest.holdDatabase(addon: AddonId): AutoCloseable {
    val connection = BundledSQLiteDriver().open((root / "databases" / "$addon.db").toString())
    connection.execSQL("BEGIN IMMEDIATE")
    return AutoCloseable {
        connection.execSQL("COMMIT")
        connection.close()
    }
}

@Composable
private fun AddonScreens(addon: Addon) {
    val backStack = remember { mutableStateListOf(addon.startRoute) }
    val navigator =
        remember {
            object : AddonNavigator {
                override fun open(route: NavKey) {
                    backStack += route
                }

                override fun back() {
                    backStack.removeAt(backStack.lastIndex)
                }
            }
        }
    NavDisplay(
        backStack = backStack,
        onBack = navigator::back,
        entryDecorators =
            listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        entryProvider = entryProvider { with(addon) { entries(navigator) } },
    )
}
