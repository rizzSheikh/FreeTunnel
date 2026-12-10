package com.droid.freetunnel.core.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

/**
 * Figma "Switch" (State=On/Off, 48 × 28). Named after the Figma component; use it instead of material3.Switch.
 * shortcut: built from the component's name and size only (Figma MCP limit hit), check thumb size and off colors against Figma.
 */
@Composable
fun Switch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val thumbX by animateDpAsState(if (checked) 20.dp else 0.dp, label = "thumb")
    Box(
        modifier.size(48.dp, 28.dp).clip(CircleShape)
            .background(if (checked) OG.Primary else OG.Surface2)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = thumbX).size(20.dp).clip(CircleShape).background(if (checked) OG.Text else OG.TextMuted))
    }
}

@Preview
@Composable
private fun SwitchPreview() {
    FreeTunnelTheme {
        Surface(color = OG.Surface) {
            Row {
                Switch(checked = true, onCheckedChange = {}, modifier = Modifier.padding(8.dp))
                Switch(checked = false, onCheckedChange = {}, modifier = Modifier.padding(8.dp))
            }
        }
    }
}
