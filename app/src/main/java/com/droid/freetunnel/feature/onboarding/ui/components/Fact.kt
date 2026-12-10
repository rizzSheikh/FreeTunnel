package com.droid.freetunnel.feature.onboarding.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.R
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

@Composable
internal fun Fact(dot: Color, @StringRes title: Int, @StringRes body: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(title), color = OG.Text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(stringResource(body), color = OG.TextMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun FactPreview() {
    FreeTunnelTheme { Surface { Fact(OG.Success, R.string.onboarding_free_title, R.string.onboarding_free_body) } }
}
