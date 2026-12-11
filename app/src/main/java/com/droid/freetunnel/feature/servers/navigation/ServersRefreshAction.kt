package com.droid.freetunnel.feature.servers.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelStoreOwner
import com.droid.freetunnel.R
import com.droid.freetunnel.feature.servers.viewmodel.ServersUiEvent
import com.droid.freetunnel.feature.servers.viewmodel.ServersViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Top bar action of the Servers tab. [owner] is its back stack entry, so it shares the screen's ViewModel. */
@Composable
fun ServersRefreshAction(owner: ViewModelStoreOwner) {
    val viewModel: ServersViewModel = koinViewModel(viewModelStoreOwner = owner)
    IconButton(onClick = { viewModel.onEvent(ServersUiEvent.Refresh) }) {
        Icon(Icons.Filled.Refresh, stringResource(R.string.servers_refresh))
    }
}
