package com.droid.freetunnel.core.designsystem.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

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

@Preview(widthDp = 360)
@Composable
private fun PrimaryButtonPreview() {
    FreeTunnelTheme { PrimaryButton("Connect", onClick = {}) }
}
