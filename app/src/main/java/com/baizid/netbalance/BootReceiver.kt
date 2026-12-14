package com.baizid.netbalance

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Starts the notification monitor automatically after the phone restarts,
 * so turning mobile data on shows the notification without opening the app.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED &&
            Settings.autoStart(context)
        ) {
            MonitorService.start(context)
        }
    }
}
