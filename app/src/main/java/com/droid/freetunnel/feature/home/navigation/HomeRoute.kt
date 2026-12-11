package com.droid.freetunnel.feature.home.navigation

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.droid.freetunnel.feature.home.ui.HomeScreen
import com.droid.freetunnel.feature.home.viewmodel.HomeUiEvent
import com.droid.freetunnel.feature.home.viewmodel.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(onPickServer: () -> Unit, modifier: Modifier = Modifier, viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current
    val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) viewModel.onEvent(HomeUiEvent.Connect)
    }
    HomeScreen(
        state,
        onEvent = { event ->
            // Android asks the user to allow the VPN the first time; null means already allowed.
            val ask = if (event == HomeUiEvent.Connect) VpnService.prepare(activity) else null
            if (ask != null) consent.launch(ask) else viewModel.onEvent(event)
        },
        onPickServer,
        modifier,
    )
}
