package com.droid.freetunnel.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

/**
 * Figma "NavItem" (Active=true/false, 96 × 66).
 * shortcut: built from the component's name and size only (Figma MCP limit hit), check pill/label spacing against Figma.
 */
@Composable
fun NavItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = if (active) OG.Primary else OG.TextMuted
    Column(
        modifier.size(96.dp, 66.dp).selectable(selected = active, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Box(
            Modifier.size(64.dp, 32.dp).clip(RoundedCornerShape(16.dp))
                .background(if (active) OG.PrimaryTint18 else OG.Surface),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp)) }
        Text(label, color = color, fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Preview
@Composable
private fun NavItemPreview() {
    FreeTunnelTheme {
        Surface(color = OG.Surface) {
            Row {
                NavItem(Icons.Outlined.Shield, "Connect", active = true, onClick = {})
                NavItem(Icons.Outlined.Public, "Servers", active = false, onClick = {})
            }
        }
    }
}
