package com.droid.freetunnel.feature.settings.ui

import androidx.compose.ui.tooling.preview.Preview
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.feature.settings.viewmodel.SettingsUiEvent
import com.droid.freetunnel.feature.settings.viewmodel.SettingsUiState
import com.droid.freetunnel.core.designsystem.components.SectionLabel
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.droid.freetunnel.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.core.designsystem.components.SurfaceCard
import com.droid.freetunnel.feature.settings.ui.components.LinkRow

@Composable
fun SettingsScreen(state: SettingsUiState, onEvent: (SettingsUiEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionLabel("Connection")
        SurfaceCard(Modifier.padding(vertical = 4.dp)) {
            LinkRow(Icons.Outlined.Shield, "Always-on & kill switch", "System") { onEvent(SettingsUiEvent.OpenVpnSettings) }
        }
        SectionLabel("About")
        SurfaceCard(Modifier.padding(vertical = 4.dp)) {
            LinkRow(Icons.Outlined.Info, "Privacy & server logs") { onEvent(SettingsUiEvent.OpenPrivacy) }
            LinkRow(Icons.Outlined.Code, "Source code", "GitHub") { onEvent(SettingsUiEvent.OpenSourceCode) }
            LinkRow(
                Icons.Outlined.Public,
                stringResource(R.string.server_source_label),
                stringResource(R.string.server_source_site),
            ) { onEvent(SettingsUiEvent.OpenServerSource) }
        }
        Text(
            stringResource(R.string.settings_footer, state.version),
            color = OG.TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsScreenPreview() {
    FreeTunnelTheme { SettingsScreen(SettingsUiState(), {}) }
}
