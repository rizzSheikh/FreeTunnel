package com.droid.freetunnel.feature.home.ui

import androidx.compose.ui.tooling.preview.Preview
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.R
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.stringResource
import com.droid.freetunnel.feature.home.viewmodel.HomeUiEvent
import com.droid.freetunnel.feature.home.viewmodel.HomeUiState
import com.droid.freetunnel.core.designsystem.components.PowerButton
import com.droid.freetunnel.core.designsystem.components.PrimaryButton
import com.droid.freetunnel.core.designsystem.components.SectionLabel
import com.droid.freetunnel.core.designsystem.components.ServerRow
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.feature.home.ui.components.ElapsedTimer
import com.droid.freetunnel.feature.home.ui.components.Stat
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.core.vpn.VpnState

@Composable
fun HomeScreen(
    ui: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onPickServer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = ui.vpn
    val connected = state is VpnState.Connected
    val connecting = state is VpnState.Connecting
    val onConnect = { onEvent(HomeUiEvent.Connect) }
    val onDisconnect = { onEvent(HomeUiEvent.Disconnect) }

    Column(
        modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val (title, color) = when (state) {
                is VpnState.Connected -> stringResource(R.string.status_protected) to OG.Success
                is VpnState.Connecting -> stringResource(R.string.widget_connecting) to OG.Warning
                is VpnState.Error -> stringResource(R.string.status_failed) to OG.Danger
                VpnState.Disconnected -> stringResource(R.string.status_not_protected) to OG.Danger
            }
            Text(title, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            when (state) {
                is VpnState.Connected -> ElapsedTimer(state.sinceMillis)
                is VpnState.Error -> Text(state.message, color = OG.TextMuted, fontSize = 13.sp)
                else -> {}
            }
        }

        PowerButton(connected, connecting) { if (connected || connecting) onDisconnect() else onConnect() }

        if (connected) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat(stringResource(R.string.download), ui.traffic.downBps, Modifier.weight(1f))
                Stat(stringResource(R.string.upload), ui.traffic.upBps, Modifier.weight(1f))
            }
        } else {
            Text(stringResource(if (connecting) R.string.tap_to_cancel else R.string.tap_to_connect), color = OG.TextMuted, fontSize = 14.sp)
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!connected) SectionLabel(stringResource(R.string.selected_server))
            val selected = ui.selected
            when {
                selected != null -> ServerRow(
                    selected,
                    title = if (ui.isFastest) stringResource(R.string.server_fastest, selected.countryName) else selected.countryName,
                    subtitle = if (connected) stringResource(R.string.new_ip, selected.ip) else selected.host,
                    onClick = if (connected) null else onPickServer,
                )
                ui.loading -> Box(Modifier.fillMaxWidth().height(72.dp), Alignment.Center) { CircularProgressIndicator() }
                ui.error != null -> Text(
                    stringResource(R.string.servers_load_failed_retry, ui.error),
                    color = OG.Danger, fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth().clickable { onEvent(HomeUiEvent.Retry) }.padding(vertical = 14.dp),
                )
                else -> Text(stringResource(R.string.servers_none), color = OG.TextMuted, fontSize = 13.sp)
            }
        }

        if (connected || connecting) PrimaryButton(stringResource(R.string.action_disconnect), onDisconnect, color = OG.Danger)
        else PrimaryButton(stringResource(R.string.action_connect), onConnect, enabled = ui.selected != null)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeScreenPreview() {
    FreeTunnelTheme { HomeScreen(HomeUiState(selected = previewServer, isFastest = true), {}, {}) }
}

private val previewServer = Server(
    host = "jp-01.example.net", ip = "203.0.113.10", pingMs = 24,
    countryName = "Japan", countryCode = "JP", openVpnConfig = "",
)
