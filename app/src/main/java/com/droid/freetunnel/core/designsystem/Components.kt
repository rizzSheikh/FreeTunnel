package com.droid.freetunnel.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.data.Server
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
fun ServerRow(
    server: Server,
    modifier: Modifier = Modifier,
    title: String = server.countryLong,
    subtitle: String = server.displayHost,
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
        ) { Text(server.countryShort, color = OG.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
        Column(Modifier.weight(1f)) {
            Text(title, color = OG.Text, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Text(subtitle, color = OG.TextMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val pc = OG.pingColor(server.pingMs)
        Text(
            server.pingMs?.let { "$it ms" } ?: "—",
            color = pc, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(pc.copy(alpha = 0.15f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = OG.TextMuted)
    }
}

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

@Composable
fun PrimaryButton(label: String, onClick: () -> Unit, color: Color = OG.Primary, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 47.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = OG.Text),
    ) { Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), color = OG.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
}
