package com.example

import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.*
import android.os.IBinder
import java.util.*

class ClockUpdateService : Service() {

    private var timeTickReceiver: BroadcastReceiver? = null

    override fun onCreate() {
        super.onCreate()
        registerClockReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Keep the service alive even if system kills it occasionally
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun registerClockReceiver() {
        if (timeTickReceiver != null) return

        timeTickReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_TIME_TICK || 
                    intent.action == Intent.ACTION_SCREEN_ON || 
                    intent.action == Intent.ACTION_TIME_CHANGED) {
                    
                    updateAllClockWidgets()
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        
        try {
            registerReceiver(timeTickReceiver, filter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateAllClockWidgets() {
        try {
            val appWidgetManager = AppWidgetManager.getInstance(this)
            val thisWidget = ComponentName(this, ClockWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            
            if (appWidgetIds.isEmpty()) {
                // If there are no active widgets on the screen, shut down the service to conserve battery!
                stopSelf()
                return
            }

            val calendar = Calendar.getInstance()
            for (appWidgetId in appWidgetIds) {
                ClockWidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId, calendar)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        timeTickReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        super.onDestroy()
    }
}
