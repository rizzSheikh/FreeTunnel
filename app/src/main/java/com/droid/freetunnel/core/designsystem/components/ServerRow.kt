package com.droid.freetunnel.core.designsystem.components

import com.droid.freetunnel.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.provider.Server

@Composable
fun ServerRow(
    server: Server,
    modifier: Modifier = Modifier,
    title: String = server.countryName,
    subtitle: String = server.host,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OG.Surface)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(OG.Surface2),
            contentAlignment = Alignment.Center,
        ) { Text(server.countryCode, color = OG.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        Column(Modifier.weight(1f)) {
            Text(title, color = OG.Text, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Text(subtitle, color = OG.TextMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val pc = OG.pingColor(server.pingMs)
        Text(
            server.pingMs?.let { stringResource(R.string.ping_ms, it) } ?: "—",
            color = pc, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(pc.copy(alpha = 0.15f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = OG.TextMuted)
    }
}

@Preview(widthDp = 360)
@Composable
private fun ServerRowPreview() {
    FreeTunnelTheme { ServerRow(previewServer, onClick = {}) }
}

private val previewServer = Server(
    host = "jp-01.example.net", ip = "203.0.113.10", pingMs = 24,
    countryName = "Japan", countryCode = "JP", openVpnConfig = "",
)
