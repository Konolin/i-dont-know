package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.konolin.idontknow.addons.leavinghome.ui.drawing.HallClock
import com.konolin.idontknow.addons.leavinghome.ui.localTime
import com.konolin.idontknow.core.ui.spacing

/** The things of the hall under each other, for large text and narrow screens (AC-127). */
@Composable
internal fun HallColumn(
    state: HallUiState.Loaded,
    navigation: HallNavigation,
    onNew: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MaterialTheme.spacing.screen),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        ) {
            Keys(state, navigation.onOpenList, onNew)
        }
        val time = localTime(state.now, null).time
        HallClock(time.hour, time.minute, label = null)
        SignCard(state.door, { navigation.open(state.door) }, Modifier.fillMaxWidth())
        TakeCard({ navigation.onTake(state.door.list.id) }, Modifier.fillMaxWidth())
        FrameCard(state.stamps, navigation.onHistory, Modifier.fillMaxWidth())
        LatestCard(state.latest, state.now, navigation.onOpenCheck)
    }
}
