package com.droid.freetunnel.feature.home.ui

import androidx.compose.ui.tooling.preview.Preview
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.model.sampleServers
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
import com.droid.freetunnel.vpn.VpnState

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
                is VpnState.Connected -> "Protected" to OG.Success
                is VpnState.Connecting -> "Connecting…" to OG.Warning
                is VpnState.Error -> "Connection failed" to OG.Danger
                VpnState.Disconnected -> "Not protected" to OG.Danger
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
                Stat("Download", ui.traffic.downBps, Modifier.weight(1f))
                Stat("Upload", ui.traffic.upBps, Modifier.weight(1f))
            }
        } else {
            Text(if (connecting) "Tap to cancel" else "Tap to connect", color = OG.TextMuted, fontSize = 14.sp)
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!connected) SectionLabel("Selected server")
            val selected = ui.selected
            when {
                selected != null -> ServerRow(
                    selected,
                    title = if (ui.isFastest) "${selected.countryLong} · Fastest" else selected.countryLong,
                    subtitle = if (connected) "New IP: ${selected.ip}" else selected.displayHost,
                    onClick = if (connected) null else onPickServer,
                )
                ui.loading -> Box(Modifier.fillMaxWidth().height(72.dp), Alignment.Center) { CircularProgressIndicator() }
                ui.error != null -> Text("Couldn't load servers: ${ui.error}", color = OG.Danger, fontSize = 13.sp)
            }
        }

        if (connected || connecting) PrimaryButton("Disconnect", onDisconnect, color = OG.Danger)
        else PrimaryButton("Connect", onConnect, enabled = ui.selected != null)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeScreenPreview() {
    FreeTunnelTheme { HomeScreen(HomeUiState(selected = sampleServers.first(), isFastest = true), {}, {}) }
}
