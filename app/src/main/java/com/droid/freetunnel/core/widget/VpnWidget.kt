package com.droid.freetunnel.core.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class VpnWidget : GlanceAppWidget(), KoinComponent {
    private val store: WidgetStateStore by inject()

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        store.refresh()
        // Collected, because a running Glance session doesn't call provideGlance again on update.
        provideContent {
            val status by store.status.collectAsState()
            VpnWidgetContent(status)
        }
    }
}
