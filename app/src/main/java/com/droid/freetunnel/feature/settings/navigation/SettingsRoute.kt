package com.droid.freetunnel.feature.settings.navigation

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.droid.freetunnel.R
import com.droid.freetunnel.feature.settings.ui.SettingsScreen
import com.droid.freetunnel.feature.settings.viewmodel.SettingsUiEvent
import com.droid.freetunnel.feature.settings.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

private const val REPO_URL = "https://github.com/rizzSheikh/FreeTunnel"
private const val PRIVACY_URL = "$REPO_URL/blob/main/PRIVACY.md"

@Composable
fun SettingsRoute(modifier: Modifier = Modifier, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    fun open(url: String) = ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    SettingsScreen(
        state,
        onEvent = {
            when (it) {
                // Android's own always-on VPN + "Block connections without VPN" is the reliable kill switch.
                SettingsUiEvent.OpenVpnSettings -> ctx.startActivity(Intent(Settings.ACTION_VPN_SETTINGS))
                SettingsUiEvent.OpenPrivacy -> open(PRIVACY_URL)
                SettingsUiEvent.OpenSourceCode -> open(REPO_URL)
                SettingsUiEvent.OpenServerSource -> open(ctx.getString(R.string.server_source_url))
            }
        },
        modifier,
    )
}
