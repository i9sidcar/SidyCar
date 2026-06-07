package com.example

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.widget.RemoteViews
import java.util.*

class ClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val calendar = Calendar.getInstance()
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, calendar)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        // Handle widget refresh actions
        if (intent.action == ACTION_REFRESH_WIDGET || 
            intent.action == Intent.ACTION_TIME_CHANGED || 
            intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, ClockWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            val calendar = Calendar.getInstance()
            
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId, calendar)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.ACTION_REFRESH_WIDGET"

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            calendar: Calendar
        ) {
            val config = WidgetConfig.loadFromPrefs(context, appWidgetId)
            
            // Standard widget sizes vary. We can request layout bounds or draw standard 600x300 high resolution bitmap.
            // Width 600 and Height 300 contains plenty of detail and looks razor sharp on all standard mobile displays!
            val width = 600
            val height = 300
            
            val bitmap = WidgetDrawer.drawClockToBitmap(context, width, height, calendar, config)
            
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setImageViewBitmap(R.id.widget_image, bitmap)

            // Dynamic Click Intents based on configured settings
            val clickIntent = when (config.clickAction) {
                "OPEN_ALARM" -> {
                    try {
                        Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    } catch (e: Exception) {
                        getAppOpenIntent(context)
                    }
                }
                "OPEN_CALENDAR" -> {
                    try {
                        val builder = CalendarContract.CONTENT_URI.buildUpon()
                        builder.appendPath("time")
                        val time = calendar.timeInMillis
                        builder.appendEncodedPath(time.toString())
                        Intent(Intent.ACTION_VIEW, builder.build()).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    } catch (e: Exception) {
                        getAppOpenIntent(context)
                    }
                }
                else -> { // "OPEN_APP"
                    getAppOpenIntent(context)
                }
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId, // Unique request code per widget to avoid intent caching
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            
            // Apply updates
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun getAppOpenIntent(context: Context): Intent {
            return Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        }
    }
}
