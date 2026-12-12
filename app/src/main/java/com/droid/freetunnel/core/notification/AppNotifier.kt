package com.droid.freetunnel.core.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.droid.freetunnel.MainActivity
import de.blinkt.openvpn.R as EngineR

/** The only place that turns an [AppNotification] into an Android one. */
class AppNotifier(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    fun build(notification: AppNotification): Notification {
        val channel = notification.channel
        manager.createNotificationChannel(
            NotificationChannel(channel.id, context.getString(channel.label), channel.importance),
        )
        val builder = Notification.Builder(context, channel.id)
            .setSmallIcon(EngineR.drawable.ic_stat_vpn)
            .setContentTitle(context.getString(notification.title))
            .setContentText(notification.text?.let { context.getString(it) })
            .setContentIntent(openApp())
            .setOngoing(notification.ongoing)
            .setOnlyAlertOnce(true)
            .setLocalOnly(true)
        notification.actions.forEach {
            builder.addAction(Notification.Action.Builder(null, context.getString(it.label), intentFor(it)).build())
        }
        return builder.build()
    }

    fun show(notification: AppNotification) = manager.notify(notification.id, build(notification))

    fun cancel(id: Int) = manager.cancel(id)

    private fun Context.getString(text: AppNotification.Text) = getString(text.res, text.arg)

    private fun openApp() =
        PendingIntent.getActivity(context, 0, openAppIntent(context), PendingIntent.FLAG_IMMUTABLE)

    // Without the VPN permission only the app can ask for it, and a receiver may not open the app.
    private fun intentFor(action: NotificationAction): PendingIntent =
        if (action == NotificationAction.CONNECT && VpnService.prepare(context) != null) {
            openApp()
        } else {
            val intent = Intent(context, VpnActionReceiver::class.java).setAction(action.name)
            PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        }
}

/** Bring the running app forward instead of stacking a second copy on it. */
internal fun openAppIntent(context: Context): Intent = Intent(context, MainActivity::class.java)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
