package com.konolin.idontknow.core.testing

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonCapability
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.AddonNavigator
import com.konolin.idontknow.core.addonapi.QuickAction
import com.konolin.idontknow.core.addonapi.RoomColor
import com.konolin.idontknow.core.testing.resources.Res
import com.konolin.idontknow.core.testing.resources.fake_back
import com.konolin.idontknow.core.testing.resources.fake_capability
import com.konolin.idontknow.core.testing.resources.fake_description
import com.konolin.idontknow.core.testing.resources.fake_detail
import com.konolin.idontknow.core.testing.resources.fake_icon
import com.konolin.idontknow.core.testing.resources.fake_name_1
import com.konolin.idontknow.core.testing.resources.fake_name_2
import com.konolin.idontknow.core.testing.resources.fake_name_3
import com.konolin.idontknow.core.testing.resources.fake_name_4
import com.konolin.idontknow.core.testing.resources.fake_name_5
import com.konolin.idontknow.core.testing.resources.fake_open_detail
import com.konolin.idontknow.core.testing.resources.fake_quick_action
import com.konolin.idontknow.core.testing.resources.fake_rationale
import com.konolin.idontknow.core.testing.resources.fake_room_1
import com.konolin.idontknow.core.testing.resources.fake_room_2
import com.konolin.idontknow.core.testing.resources.fake_room_3
import com.konolin.idontknow.core.testing.resources.fake_room_4
import com.konolin.idontknow.core.testing.resources.fake_room_5
import com.konolin.idontknow.core.testing.resources.fake_room_art
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

private val names =
    listOf(
        Res.string.fake_name_1,
        Res.string.fake_name_2,
        Res.string.fake_name_3,
        Res.string.fake_name_4,
        Res.string.fake_name_5,
    )
private val rooms =
    listOf(
        Res.string.fake_room_1,
        Res.string.fake_room_2,
        Res.string.fake_room_3,
        Res.string.fake_room_4,
        Res.string.fake_room_5,
    )

/**
 * An addon for the shell's own tests, where every member can be set. By default it asks for nothing and has no quick
 * action; [number], from 1 to 5, gives it its own id, name and room, so several can be shown together.
 *
 * It doesn't prove that a real addon works in the shell (`testing-kmp` → What may be faked).
 */
@Suppress("LongParameterList") // One for each member of the contract; tests name the ones they set.
public class FakeAddon(
    /** Which of the five made-up addons this is. */
    public val number: Int = 1,
    override val id: AddonId = AddonId("fake-addon-$number"),
    override val displayName: StringResource = names[number - 1],
    override val description: StringResource = Res.string.fake_description,
    override val icon: DrawableResource = Res.drawable.fake_icon,
    override val roomName: StringResource = rooms[number - 1],
    override val roomArt: DrawableResource = Res.drawable.fake_room_art,
    override val roomColor: RoomColor = RoomColor.TEAL,
    override val quickAction: QuickAction? = null,
    override val capabilities: List<AddonCapability> = emptyList(),
    override val shareable: Boolean = false,
    override val startRoute: NavKey = FakeStartRoute(id),
    /** Answers for the addon; also what [koinModule] binds. */
    public val data: FakeAddonData = FakeAddonData(),
    /** What the start screen shows below its name. */
    private val startContent: @Composable () -> Unit = {},
) : Addon {
    override val koinModule: Module = module { single<AddonData>(named(this@FakeAddon.id.value)) { data } }

    override fun EntryProviderScope<NavKey>.entries(navigator: AddonNavigator) {
        // Registered by key, not by class: several fake addons share these route classes.
        entry(startRoute) {
            FakeScreen(displayName, navigator) {
                Button(
                    onClick = { navigator.open(FakeDetailRoute(id)) },
                ) { Text(stringResource(Res.string.fake_open_detail)) }
                startContent()
            }
        }
        entry(FakeDetailRoute(id)) { FakeScreen(Res.string.fake_detail, navigator) }
        quickAction?.let { action -> entry(action.route) { FakeScreen(action.label, navigator) } }
    }

    /** Ready-made values for [FakeAddon]'s constructor. */
    public companion object {
        /** A quick action for the [FakeAddon] with this [id]. */
        public fun quickAction(id: AddonId = AddonId("fake-addon-1")): QuickAction =
            QuickAction(Res.string.fake_quick_action, FakeQuickAddRoute(id))

        /** The button on the start screen that opens a second screen. */
        public val openDetailLabel: StringResource = Res.string.fake_open_detail

        /** The title of that second screen. */
        public val detailTitle: StringResource = Res.string.fake_detail

        /** The back button on every screen of a fake addon. */
        public val backLabel: StringResource = Res.string.fake_back

        /** A permission a fake addon could ask for. */
        public val capability: AddonCapability = AddonCapability(Res.string.fake_capability, Res.string.fake_rationale)
    }
}

/** Opens the start screen of the fake addon with this [id]. */
public data class FakeStartRoute(
    /** The addon it belongs to. */
    val id: AddonId,
) : NavKey

/** Opens a second screen of the fake addon with this [id], reached by a button on its start screen. */
public data class FakeDetailRoute(
    /** The addon it belongs to. */
    val id: AddonId,
) : NavKey

/** Opens the quick-add screen of the fake addon with this [id]. */
public data class FakeQuickAddRoute(
    /** The addon it belongs to. */
    val id: AddonId,
) : NavKey

@Composable
private fun FakeScreen(
    title: StringResource,
    navigator: AddonNavigator,
    content: @Composable () -> Unit = {},
) {
    Column {
        Text(stringResource(title))
        Button(onClick = navigator::back) { Text(stringResource(Res.string.fake_back)) }
        content()
    }
}
