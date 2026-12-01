package com.xam.examhelper.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.xam.examhelper.MainActivity
import com.xam.examhelper.R
import com.xam.examhelper.data.ExamType
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class XamWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val prefs = context.getSharedPreferences("xam_progress_prefs", Context.MODE_PRIVATE)
        val examName = prefs.getString("selected_exam", ExamType.NEET.name) ?: ExamType.NEET.name
        val exam = ExamType.entries.find { it.name == examName } ?: ExamType.NEET
        val targetYear = prefs.getInt("target_year", 2027)
        val goal = prefs.getInt("daily_goal_target", 30)
        val today = LocalDate.now()
        val storedDate = prefs.getString("today_date_key", "") ?: ""
        val todaySolved = if (storedDate == today.toString()) prefs.getInt("today_solved_count", 0) else 0
        val daysLeft = ChronoUnit.DAYS.between(today, LocalDate.of(targetYear, 5, 4)).coerceAtLeast(0L)

        val launchIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.xam_widget).apply {
                setTextViewText(R.id.widget_title, "Etsy • ${daysLeft}d to ${exam.displayName}")
                setTextViewText(R.id.widget_goal, "Today: $todaySolved/$goal Qs")
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
