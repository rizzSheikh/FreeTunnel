package com.droid.freetunnel.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val scheme = darkColorScheme(
    primary = OG.Primary,
    onPrimary = OG.Text,
    background = OG.Bg,
    onBackground = OG.Text,
    surface = OG.Surface,
    onSurface = OG.Text,
    surfaceVariant = OG.Surface2,
    onSurfaceVariant = OG.TextMuted,
    error = OG.Danger,
    outline = OG.Border,
)

/** Always dark, to match the Figma design. Typography comes from Type.kt. */
@Composable
fun FreeTunnelTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography, content = content)
}
