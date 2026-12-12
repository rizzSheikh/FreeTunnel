package com.droid.freetunnel.feature.home.navigation

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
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
    // Android asks the user to allow the VPN the first time; null means already allowed.
    fun connect() {
        val ask = VpnService.prepare(activity)
        if (ask != null) consent.launch(ask) else viewModel.onEvent(HomeUiEvent.Connect)
    }
    // Connect either way: without the permission there is just no notification.
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { connect() }
    HomeScreen(
        state,
        onEvent = { event ->
            when {
                event != HomeUiEvent.Connect -> viewModel.onEvent(event)
                Build.VERSION.SDK_INT >= 33 &&
                    activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED -> notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> connect()
            }
        },
        onPickServer,
        modifier,
    )
}
