package com.droid.freetunnel.core.widget

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** The widget's provider. Also takes the state the engine's process sends (see [intent]). */
class VpnWidgetReceiver : GlanceAppWidgetReceiver(), KoinComponent {
    override val glanceAppWidget: GlanceAppWidget = VpnWidget()
    private val store: WidgetStateStore by inject()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ACTION_STATE) return
        val state = WidgetState.entries.find { it.name == intent.getStringExtra(EXTRA_STATE) } ?: return
        store.save(state, intent.getStringExtra(EXTRA_SERVER).orEmpty())
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                glanceAppWidget.updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val ACTION_STATE = "com.droid.freetunnel.WIDGET_STATE"
        private const val EXTRA_STATE = "state"
        private const val EXTRA_SERVER = "server"

        fun intent(context: Context, state: WidgetState, server: String): Intent =
            Intent(context, VpnWidgetReceiver::class.java)
                .setAction(ACTION_STATE)
                .putExtra(EXTRA_STATE, state.name)
                .putExtra(EXTRA_SERVER, server)
    }
}
