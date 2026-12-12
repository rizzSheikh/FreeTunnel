package de.blinkt.openvpn.core;

import android.app.Notification;
import android.content.Context;

/** Lets the app build the engine's foreground notification. Called in the ":openvpn" process. */
public interface NotificationHook {
    NotificationHook[] INSTALLED = new NotificationHook[1];

    Notification build(Context context, ConnectionStatus status, String profileName, Notification original);
}
