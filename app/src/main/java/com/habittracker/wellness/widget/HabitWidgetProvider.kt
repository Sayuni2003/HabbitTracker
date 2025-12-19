package com.habittracker.wellness.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.habittracker.wellness.MainActivity
import com.habittracker.wellness.R
import com.habittracker.wellness.data.DataManager
import java.text.SimpleDateFormat
import java.util.*

/**
 * Widget provider for habit progress display
 * Shows today's habit completion percentage on home screen
 */
class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val dataManager = DataManager(context)
            val completionPercentage = dataManager.getTodayHabitsCompletionPercentage()
            
            // Create intent to open app when widget is tapped
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Create RemoteViews
            val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
            
            // Update progress bar
            views.setProgressBar(R.id.progressBar, 100, completionPercentage, false)
            
            // Update percentage text
            views.setTextViewText(R.id.tvProgressPercentage, "$completionPercentage% Complete")
            
            // Update last updated time
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            views.setTextViewText(R.id.tvLastUpdated, "Last updated: ${timeFormat.format(Date())}")
            
            // Set click intent
            views.setOnClickPendingIntent(R.id.widget_habit_progress, pendingIntent)

            // Update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
