package com.droid.freetunnel.core.vpn

import android.app.Activity
import android.os.Bundle
import com.droid.freetunnel.core.notification.openAppIntent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** No UI: runs the command in the intent's action for the shortcuts and the widget, then goes away. */
class VpnShortcutActivity : Activity(), KoinComponent {
    private val commands: VpnCommands by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val command = VpnCommand.entries.find { it.name == intent.action }
        if (command != null && !commands.run(command)) startActivity(openAppIntent(this))
        finish() // Theme.NoDisplay requires it before onResume.
    }
}
