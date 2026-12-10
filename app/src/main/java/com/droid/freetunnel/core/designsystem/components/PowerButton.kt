package com.droid.freetunnel.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
fun PowerButton(connected: Boolean, connecting: Boolean, onClick: () -> Unit) {
    val ring = if (connected) OG.Success else OG.Primary
    Box(
        Modifier.size(220.dp).clip(CircleShape).background(ring.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(176.dp).clip(CircleShape).background(ring.copy(alpha = if (connecting) 0.28f else 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(132.dp).clip(CircleShape)
                    .background(if (connected) OG.Success else OG.Surface2)
                    .then(if (connected) Modifier else Modifier.border(2.dp, ring, CircleShape))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.PowerSettingsNew, contentDescription = if (connected) "Disconnect" else "Connect",
                    tint = if (connected) OG.Bg else OG.Primary, modifier = Modifier.size(48.dp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun PowerButtonDisconnectedPreview() {
    FreeTunnelTheme { PowerButton(connected = false, connecting = false, onClick = {}) }
}

@Preview
@Composable
private fun PowerButtonConnectedPreview() {
    FreeTunnelTheme { PowerButton(connected = true, connecting = false, onClick = {}) }
}
