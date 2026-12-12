package com.reliquia.launcher

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.reliquia.launcher.widgets.Widgets

class LauncherApp : Application() {
    val repository: AppRepository by lazy { AppRepository(this) }

    override fun onCreate() {
        super.onCreate()
        // BATTERY_CHANGED só pode ser recebido por registro em código.
        registerReceiver(object : BroadcastReceiver() {
            private var last = -1
            override fun onReceive(context: Context, intent: Intent) {
                val state = BatteryState.from(intent)
                val now = state.level * 2 + if (state.charging) 1 else 0
                if (now != last) {
                    last = now
                    Widgets.updateBattery(context)
                }
            }
        }, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }
}

data class BatteryState(val level: Int, val charging: Boolean) {
    companion object {
        fun from(intent: Intent?): BatteryState {
            if (intent == null) return BatteryState(0, false)
            val level = intent.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, 0)
            val scale = intent.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val plugged = intent.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0)
            return BatteryState(level * 100 / scale, plugged != 0)
        }

        fun current(context: Context): BatteryState =
            from(context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))
    }
}
