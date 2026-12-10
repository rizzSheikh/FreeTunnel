package com.droid.freetunnel.feature.onboarding.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droid.freetunnel.R
import com.droid.freetunnel.core.designsystem.PrimaryButton
import com.droid.freetunnel.core.designsystem.theme.FreeTunnelTheme
import com.droid.freetunnel.core.designsystem.theme.OG

/** Figma 00 · Before you connect. First-launch disclosure, shown until the user accepts. */
@Composable
fun OnboardingScreen(onAccept: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(OG.Bg).systemBarsPadding().padding(horizontal = 16.dp).padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Scrolls so large font sizes or short screens never push the button off screen.
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(OG.PrimaryTint18),
                contentAlignment = Alignment.Center,
            ) { Image(painterResource(R.drawable.ic_shield), contentDescription = null, Modifier.size(36.dp)) }

            Text(
                stringResource(R.string.onboarding_title), color = OG.Text, fontSize = 26.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 32.sp,
            )
            Text(
                stringResource(R.string.onboarding_intro),
                color = OG.TextMuted, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 22.sp,
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(OG.Surface).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Fact(OG.Success, R.string.onboarding_free_title, R.string.onboarding_free_body)
                Fact(OG.Warning, R.string.onboarding_logs_title, R.string.onboarding_logs_body)
                Fact(OG.Primary, R.string.onboarding_source_title, R.string.onboarding_source_body)
            }
        }

        PrimaryButton(stringResource(R.string.onboarding_accept), onAccept)
        Text(
            stringResource(R.string.onboarding_vpn_note),
            color = OG.TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Fact(dot: Color, @StringRes title: Int, @StringRes body: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(title), color = OG.Text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(stringResource(body), color = OG.TextMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun OnboardingScreenPreview() {
    FreeTunnelTheme { OnboardingScreen(onAccept = {}) }
}
