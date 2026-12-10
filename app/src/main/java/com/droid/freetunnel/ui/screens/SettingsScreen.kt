package com.droid.freetunnel.ui.screens

import com.droid.freetunnel.core.designsystem.SectionLabel
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.OG

private const val REPO_URL = "https://github.com/YOUR_GITHUB_USER/FreeTunnel" // TODO: set real repo
private const val PRIVACY_URL = "$REPO_URL/blob/main/PRIVACY.md"

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    fun open(url: String) = ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionLabel("Connection")
        Card {
            LinkRow(Icons.Outlined.Shield, "Always-on & kill switch", "System") {
                // Android's own always-on VPN + "Block connections without VPN" is the reliable kill switch.
                ctx.startActivity(Intent(Settings.ACTION_VPN_SETTINGS))
            }
        }
        SectionLabel("About")
        Card {
            LinkRow(Icons.Outlined.Info, "Privacy & server logs") { open(PRIVACY_URL) }
            LinkRow(Icons.Outlined.Code, "Source code", "GitHub") { open(REPO_URL) }
            LinkRow(Icons.Outlined.Public, "Servers by VPN Gate", "vpngate.net") { open("https://www.vpngate.net/en/") }
        }
        Text(
            "FreeTunnel v0.1.0 · GPL-licensed · Not affiliated with VPN Gate",
            color = OG.TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(OG.Surface).padding(vertical = 4.dp),
    content = content,
)

@Composable
private fun LinkRow(icon: ImageVector, title: String, value: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = OG.TextMuted, modifier = Modifier.size(20.dp))
        Text(title, color = OG.Text, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (value != null) Text(value, color = OG.TextMuted, fontSize = 13.sp)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = OG.TextMuted)
    }
}
