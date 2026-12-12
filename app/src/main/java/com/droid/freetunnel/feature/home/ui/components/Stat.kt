package com.droid.freetunnel.feature.home.ui.components

import com.droid.freetunnel.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
internal fun Stat(label: String, bps: Long, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(OG.Surface).padding(14.dp)) {
        Text(label, color = OG.TextMuted, fontSize = 12.sp)
        Text(stringResource(R.string.speed_mbps, bps / 1_000_000.0), color = OG.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview
@Composable
private fun StatPreview() {
    FreeTunnelTheme { Stat("Download", 12_400_000) }
}
