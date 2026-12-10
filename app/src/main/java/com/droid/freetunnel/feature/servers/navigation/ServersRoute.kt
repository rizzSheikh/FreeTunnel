package com.droid.freetunnel.feature.servers.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.droid.freetunnel.feature.servers.ui.ServersScreen
import com.droid.freetunnel.feature.servers.viewmodel.ServersUiEvent
import com.droid.freetunnel.feature.servers.viewmodel.ServersViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ServersRoute(onServerSelected: () -> Unit, modifier: Modifier = Modifier, viewModel: ServersViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ServersScreen(
        state,
        onEvent = {
            viewModel.onEvent(it)
            if (it is ServersUiEvent.Select) onServerSelected()
        },
        modifier,
    )
}
