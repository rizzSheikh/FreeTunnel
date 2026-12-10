package com.droid.freetunnel.ui.screens

import com.droid.freetunnel.core.designsystem.PowerButton
import com.droid.freetunnel.core.designsystem.PrimaryButton
import com.droid.freetunnel.core.designsystem.SectionLabel
import com.droid.freetunnel.core.designsystem.ServerRow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.droid.freetunnel.ui.ServersUi
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.vpn.Traffic
import com.droid.freetunnel.vpn.VpnState

@Composable
fun HomeScreen(
    ui: ServersUi,
    state: VpnState,
    traffic: Traffic,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onPickServer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val connected = state is VpnState.Connected
    val connecting = state is VpnState.Connecting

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
                Stat("Download", traffic.downBps, Modifier.weight(1f))
                Stat("Upload", traffic.upBps, Modifier.weight(1f))
            }
        } else {
            Text(if (connecting) "Tap to cancel" else "Tap to connect", color = OG.TextMuted, fontSize = 14.sp)
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!connected) SectionLabel("Selected server")
            when {
                ui.selected != null -> ServerRow(
                    ui.selected,
                    title = if (ui.selected == ui.servers.firstOrNull()) "${ui.selected.countryLong} · Fastest" else ui.selected.countryLong,
                    subtitle = if (connected) "New IP: ${ui.selected.ip}" else ui.selected.displayHost,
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

@Composable
private fun ElapsedTimer(since: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(since) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val s = ((now - since) / 1000).coerceAtLeast(0)
    Text("%02d:%02d:%02d".format(s / 3600, s % 3600 / 60, s % 60), color = OG.TextMuted, fontSize = 13.sp)
}

@Composable
private fun Stat(label: String, bps: Long, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(OG.Surface).padding(14.dp)) {
        Text(label, color = OG.TextMuted, fontSize = 12.sp)
        Text("%.1f Mbps".format(bps / 1_000_000.0), color = OG.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}
