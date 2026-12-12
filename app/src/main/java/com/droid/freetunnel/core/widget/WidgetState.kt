package com.droid.freetunnel.core.widget

enum class WidgetState { DISCONNECTED, CONNECTING, CONNECTED }

data class WidgetStatus(val state: WidgetState = WidgetState.DISCONNECTED, val server: String = "")

/** A stored "up" can outlive the tunnel (reboot, crash, update): believe it only while the engine's service runs. */
internal fun shownState(stored: WidgetState, tunnelRunning: Boolean): WidgetState =
    if (tunnelRunning) stored else WidgetState.DISCONNECTED
