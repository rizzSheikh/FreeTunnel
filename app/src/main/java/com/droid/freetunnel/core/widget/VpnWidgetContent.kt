package com.droid.freetunnel.core.widget

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.droid.freetunnel.R
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.core.vpn.VpnCommand
import com.droid.freetunnel.core.vpn.VpnShortcutActivity

@Composable
internal fun VpnWidgetContent(status: WidgetStatus) {
    val context = LocalContext.current
    val off = status.state == WidgetState.DISCONNECTED
    val command = if (off) VpnCommand.CONNECT else VpnCommand.DISCONNECT
    val (title, color) = when (status.state) {
        WidgetState.DISCONNECTED -> R.string.widget_disconnected to OG.TextMuted
        WidgetState.CONNECTING -> R.string.widget_connecting to OG.Warning
        WidgetState.CONNECTED -> R.string.widget_connected to OG.Success
    }
    Row(
        modifier = GlanceModifier.fillMaxSize()
            .appWidgetBackground()
            .background(ColorProvider(OG.Surface))
            .cornerRadius(16.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                context.getString(title),
                style = TextStyle(ColorProvider(color), 14.sp, FontWeight.Medium),
                maxLines = 1,
            )
            if (status.server.isNotBlank()) {
                Text(status.server, style = TextStyle(ColorProvider(OG.Text), 12.sp), maxLines = 1)
            }
        }
        Button(
            text = context.getString(if (off) R.string.action_connect else R.string.action_disconnect),
            onClick = actionStartActivity(
                Intent(context, VpnShortcutActivity::class.java).setAction(command.name),
            ),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = ColorProvider(if (off) OG.Primary else OG.Surface2),
                contentColor = ColorProvider(OG.Text),
            ),
            maxLines = 1,
        )
    }
}
