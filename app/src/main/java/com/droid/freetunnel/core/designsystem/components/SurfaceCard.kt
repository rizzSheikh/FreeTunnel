package com.droid.freetunnel.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

/** Full-width rounded surface that groups rows (settings links, onboarding facts). Pass padding via [modifier]. */
@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) = Column(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(OG.Surface).then(modifier),
    verticalArrangement = verticalArrangement,
    content = content,
)

@Preview(widthDp = 360)
@Composable
private fun SurfaceCardPreview() {
    FreeTunnelTheme { SurfaceCard(Modifier.padding(16.dp)) { Text("Card content", color = OG.Text) } }
}
