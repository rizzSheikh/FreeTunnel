package com.droid.freetunnel.core.designsystem.components

import com.droid.freetunnel.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.util.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
fun PowerButton(connected: Boolean, connecting: Boolean, onClick: () -> Unit) {
    val fade = tween<Color>(400)
    val ring by animateColorAsState(
        if (connecting) OG.Warning else if (connected) OG.Success else OG.Primary, fade, label = "ring",
    )
    val fill by animateColorAsState(
        if (connecting) OG.Warning else if (connected) OG.Success else OG.Surface2, fade, label = "fill",
    )
    val iconTint by animateColorAsState(if (connecting || connected) OG.Bg else OG.Primary, fade, label = "icon")
    // No transition when disconnected. Keyed so the period changes between connecting and connected.
    val pulse = if (connecting || connected) {
        key(connecting) {
            rememberInfiniteTransition(label = "glow").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(if (connecting) 900 else 2000), RepeatMode.Reverse),
                label = "pulse",
            )
        }
    } else null
    Box(
        Modifier.size(220.dp).drawBehind {
            // Read here so each frame only redraws. Radii never exceed the layout bounds.
            val p = pulse?.value
            fun glow(radius: Float, idle: Float, low: Float, high: Float) {
                val shrink = if (connecting) 0.1f else 0.04f
                drawCircle(
                    ring,
                    radius = if (p == null) radius else radius * (1 - shrink * (1 - p)),
                    alpha = if (p == null) idle else lerp(low, high, p),
                )
            }
            glow(110.dp.toPx(), 0.08f, 0.05f, if (connecting) 0.20f else 0.12f)
            glow(88.dp.toPx(), 0.16f, 0.14f, if (connecting) 0.36f else 0.24f)
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(132.dp).clip(CircleShape)
                .background(fill)
                .border(2.dp, ring, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.PowerSettingsNew, contentDescription = stringResource(if (connected) R.string.action_disconnect else R.string.action_connect),
                tint = iconTint, modifier = Modifier.size(48.dp),
            )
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

@Preview
@Composable
private fun PowerButtonConnectingPreview() {
    FreeTunnelTheme { PowerButton(connected = false, connecting = true, onClick = {}) }
}
