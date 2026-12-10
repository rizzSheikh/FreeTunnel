package com.droid.freetunnel

import android.content.Context
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.droid.freetunnel.feature.onboarding.ui.OnboardingScreen
import com.droid.freetunnel.ui.MainViewModel
import com.droid.freetunnel.ui.screens.*
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme

private enum class Tab(val label: String) { Connect("Connect"), Servers("Servers"), Settings("Settings") }

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // The app is always dark, so keep light system bar icons even when the phone is in light mode.
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val app = application as FreeTunnelApp
        val prefs = getSharedPreferences("freetunnel", Context.MODE_PRIVATE)

        setContent {
            FreeTunnelTheme {
                var accepted by remember { mutableStateOf(prefs.getBoolean("intro_accepted", false)) }
                if (!accepted) {
                    OnboardingScreen { prefs.edit().putBoolean("intro_accepted", true).apply(); accepted = true }
                    return@FreeTunnelTheme
                }

                val vm: MainViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>) =
                        MainViewModel(app.repository, app.vpn) as T
                })
                val ui by vm.ui.collectAsStateWithLifecycle()
                val state by vm.vpn.state.collectAsStateWithLifecycle()
                val traffic by vm.vpn.traffic.collectAsStateWithLifecycle()
                var tab by rememberSaveable { mutableStateOf(Tab.Connect) }

                // Android requires the user to approve VPN access once.
                val vpnPermission = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    if (it.resultCode == RESULT_OK) vm.connectSelected()
                }
                val connect = {
                    val intent = VpnService.prepare(this)
                    if (intent != null) vpnPermission.launch(intent) else vm.connectSelected()
                }

                Scaffold(
                    containerColor = OG.Bg,
                    topBar = {
                        TopAppBar(
                            title = { Text(if (tab == Tab.Connect) "FreeTunnel" else tab.label, fontWeight = FontWeight.SemiBold) },
                            actions = {
                                if (tab == Tab.Servers) IconButton(onClick = { vm.refresh(force = true) }) {
                                    Icon(Icons.Filled.Refresh, "Refresh servers")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = OG.Bg),
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = OG.Surface) {
                            Tab.entries.forEach { t ->
                                NavigationBarItem(
                                    selected = tab == t, onClick = { tab = t },
                                    icon = {
                                        Icon(when (t) {
                                            Tab.Connect -> Icons.Outlined.Shield
                                            Tab.Servers -> Icons.Outlined.Public
                                            Tab.Settings -> Icons.Outlined.Settings
                                        }, null)
                                    },
                                    label = { Text(t.label) },
                                )
                            }
                        }
                    },
                ) { padding ->
                    val m = Modifier.padding(padding)
                    when (tab) {
                        Tab.Connect -> HomeScreen(ui, state, traffic, connect, vm::disconnect, { tab = Tab.Servers }, m)
                        Tab.Servers -> ServersScreen(ui, vm::search, { vm.select(it); tab = Tab.Connect }, m)
                        Tab.Settings -> SettingsScreen(m)
                    }
                }
            }
        }
    }
}
