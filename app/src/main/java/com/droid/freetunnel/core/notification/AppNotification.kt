package com.droid.freetunnel.core.notification

import android.app.NotificationManager
import androidx.annotation.StringRes
import com.droid.freetunnel.R

/** A notification the app can show. A new kind is a new one of these; [AppNotifier] stays as it is. */
data class AppNotification(
    val id: Int,
    val channel: AppChannel,
    val title: Text,
    val text: Text? = null,
    val actions: List<NotificationAction> = emptyList(),
    /** Whether it stays until the app removes it. */
    val ongoing: Boolean = false,
) {
    data class Text(@param:StringRes val res: Int, val arg: String? = null)
}

enum class AppChannel(val id: String, @param:StringRes val label: Int, val importance: Int) {
    VPN("vpn", R.string.channel_vpn, NotificationManager.IMPORTANCE_LOW),
}

/** A button; [VpnActionReceiver] handles the tap. */
enum class NotificationAction(@param:StringRes val label: Int) {
    CONNECT(R.string.action_connect),
    DISCONNECT(R.string.action_disconnect),
}
