package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.NothingWidgetBridge

class JimkuNothingDashboardWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(
                ComponentName(context, JimkuNothingDashboardWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                updateWidgets(context, mgr, ids)
            }
        }

        private fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val snapshot = NothingWidgetBridge.loadSnapshot(context)
            val bitmap = JimkuNothingWidgetRenderer.renderDashboardWidget(snapshot)

            val openHomeIntent = widgetLaunchPendingIntent(
                context = context,
                requestCode = 8001,
                action = NothingWidgetBridge.ACTION_OPEN_HOME,
                routineId = snapshot.quickRoutineId
            )
            val startWorkoutIntent = widgetLaunchPendingIntent(
                context = context,
                requestCode = 8002,
                action = NothingWidgetBridge.ACTION_START_WORKOUT,
                routineId = snapshot.quickRoutineId
            )
            val openChallengesIntent = widgetLaunchPendingIntent(
                context = context,
                requestCode = 8003,
                action = NothingWidgetBridge.ACTION_OPEN_CHALLENGES,
                routineId = snapshot.quickRoutineId
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_nothing_dashboard)
                views.setImageViewBitmap(R.id.widget_canvas_image, bitmap)
                views.setOnClickPendingIntent(R.id.widget_root_tap, openHomeIntent)
                views.setOnClickPendingIntent(R.id.widget_start_workout_tap, startWorkoutIntent)
                views.setOnClickPendingIntent(R.id.widget_challenge_tap, openChallengesIntent)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}

class JimkuNothingCompactWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(
                ComponentName(context, JimkuNothingCompactWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                updateWidgets(context, mgr, ids)
            }
        }

        private fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val snapshot = NothingWidgetBridge.loadSnapshot(context)
            val bitmap = JimkuNothingWidgetRenderer.renderCompactWidget(snapshot)

            val openHomeIntent = widgetLaunchPendingIntent(
                context = context,
                requestCode = 8011,
                action = NothingWidgetBridge.ACTION_OPEN_HOME,
                routineId = snapshot.quickRoutineId
            )
            val startWorkoutIntent = widgetLaunchPendingIntent(
                context = context,
                requestCode = 8012,
                action = NothingWidgetBridge.ACTION_START_WORKOUT,
                routineId = snapshot.quickRoutineId
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_nothing_compact)
                views.setImageViewBitmap(R.id.widget_compact_image, bitmap)
                views.setOnClickPendingIntent(R.id.widget_compact_root_tap, openHomeIntent)
                views.setOnClickPendingIntent(R.id.widget_compact_start_tap, startWorkoutIntent)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}

private fun widgetLaunchPendingIntent(
    context: Context,
    requestCode: Int,
    action: String,
    routineId: String
): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(NothingWidgetBridge.EXTRA_WIDGET_ACTION, action)
        putExtra(NothingWidgetBridge.EXTRA_WIDGET_ROUTINE_ID, routineId)
    }
    return PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
