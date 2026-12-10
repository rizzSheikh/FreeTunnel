package com.droid.freetunnel.core.designsystem.components

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), color = OG.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
}

@Preview
@Composable
private fun SectionLabelPreview() {
    FreeTunnelTheme { Surface { SectionLabel("Selected server") } }
}
