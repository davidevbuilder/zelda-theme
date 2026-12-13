package com.reliquia.launcher.widgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.RemoteViews
import com.reliquia.launcher.BatteryState
import com.reliquia.launcher.CanvasPainter
import com.reliquia.launcher.Prefs
import com.reliquia.launcher.R
import com.reliquia.launcher.core.Painter
import com.reliquia.launcher.core.WidgetArt
import java.util.Calendar

object Widgets {
    private const val SIZE = 420

    private fun ids(context: Context, type: Class<*>): IntArray =
        AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, type))

    private fun push(context: Context, ids: IntArray, description: String, art: (Painter) -> Unit) {
        if (ids.isEmpty()) return
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        art(CanvasPainter(Canvas(bitmap), context))
        val views = RemoteViews(context.packageName, R.layout.widget_image)
        views.setImageViewBitmap(R.id.widget_picture, bitmap)
        views.setContentDescription(R.id.widget_picture, description)
        AppWidgetManager.getInstance(context).updateAppWidget(ids, views)
    }

    fun updateBattery(context: Context) {
        val state = BatteryState.current(context)
        val accent = Prefs(context).accent
        push(context, ids(context, BatteryWidget::class.java), "Bateria ${state.level}%") {
            WidgetArt.battery(it, SIZE.toFloat(), accent, state.level, state.charging)
        }
    }

    fun updateCalendar(context: Context) {
        val now = Calendar.getInstance()
        val accent = Prefs(context).accent
        val widgets = ids(context, CalendarWidget::class.java)
        if (widgets.isEmpty()) return
        push(context, widgets, "Calendário") {
            WidgetArt.calendar(it, SIZE.toFloat(), SIZE.toFloat(), accent,
                now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH))
        }
        // Atualiza logo depois da próxima meia-noite (alarme sem precisão exata).
        now.add(Calendar.DAY_OF_YEAR, 1)
        now.set(Calendar.HOUR_OF_DAY, 0)
        now.set(Calendar.MINUTE, 0)
        now.set(Calendar.SECOND, 5)
        val intent = Intent(context, CalendarWidget::class.java)
            .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgets)
        val pending = PendingIntent.getBroadcast(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        context.getSystemService(AlarmManager::class.java).set(AlarmManager.RTC, now.timeInMillis, pending)
    }

    fun updateAll(context: Context) {
        updateBattery(context)
        updateCalendar(context)
    }
}

class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        manager.updateAppWidget(appWidgetIds, RemoteViews(context.packageName, R.layout.widget_clock))
    }
}

class CalendarWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        Widgets.updateCalendar(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            Widgets.updateCalendar(context)
        }
    }
}

class BatteryWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        Widgets.updateBattery(context)
    }
}
