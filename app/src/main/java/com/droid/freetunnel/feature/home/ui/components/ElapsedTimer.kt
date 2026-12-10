package com.droid.freetunnel.feature.home.ui.components

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG
import kotlinx.coroutines.delay

@Composable
internal fun ElapsedTimer(since: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(since) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val s = ((now - since) / 1000).coerceAtLeast(0)
    Text("%02d:%02d:%02d".format(s / 3600, s % 3600 / 60, s % 60), color = OG.TextMuted, fontSize = 13.sp)
}

@Preview
@Composable
private fun ElapsedTimerPreview() {
    FreeTunnelTheme { Surface { ElapsedTimer(System.currentTimeMillis() - 3_723_000) } }
}
