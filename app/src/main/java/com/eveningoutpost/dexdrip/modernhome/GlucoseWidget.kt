package com.eveningoutpost.dexdrip.modernhome

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Paint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import com.eveningoutpost.dexdrip.Home
import com.eveningoutpost.dexdrip.R
import com.eveningoutpost.dexdrip.WidgetUpdateService
import com.eveningoutpost.dexdrip.utilitymodels.BgGraphBuilder
import com.eveningoutpost.dexdrip.utilitymodels.BgSparklineBuilder

/**
 * Fork: the medium glucose widget, in the new home screen's style: reading, arrow, change,
 * how old the reading is, and the last 3 hours. Tapping it opens xDrip. xDrip's own widgets
 * are unchanged.
 */
class GlucoseWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle) {
        update(context, manager, id)
    }

    override fun onEnabled(context: Context) {
        // the shared service refreshes every widget each minute while the screen is on
        try {
            context.startService(Intent(context, WidgetUpdateService::class.java))
        } catch (e: Exception) {
            Log.e(TAG, "Could not start widget updates", e)
        }
    }

    companion object {
        private const val TAG = "GlucoseWidget"
        private const val PADDING_DP = 28      // 14dp each side
        private const val TOP_ROW_DP = 56      // reading line plus the gap above the graph

        @JvmStatic
        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            try {
                val views = RemoteViews(context.packageName, R.layout.glucose_widget)
                val open = PendingIntent.getActivity(context, 0,
                    Intent(context, Home::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                views.setOnClickPendingIntent(R.id.glucose_widget, open)
                val (w, h) = sizeDp(context, manager.getAppWidgetOptions(id))
                fill(context, views, w, h)
                manager.updateAppWidget(id, views)
            } catch (e: Exception) {
                Log.e(TAG, "Could not update the glucose widget", e)
            }
        }

        /** The widget's current size: launchers report the narrow width and tall height in portrait. */
        private fun sizeDp(context: Context, o: Bundle?): Pair<Int, Int> {
            val portrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
            val w = o?.getInt(if (portrait) AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH) ?: 0
            val h = o?.getInt(if (portrait) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 0
            return (if (w > 0) w else 250) to (if (h > 0) h else 110)
        }

        private fun fill(context: Context, v: RemoteViews, widthDp: Int, heightDp: Int) {
            val g = GlanceData.current(context)
            if (g == null) {
                v.setTextViewText(R.id.gw_value, "—")
                v.setTextColor(R.id.gw_value, 0xFFEDEFF2.toInt())
                v.setTextViewText(R.id.gw_arrow, "")
                v.setTextViewText(R.id.gw_delta, "")
                v.setTextViewText(R.id.gw_age, "No readings yet")
                v.setTextViewText(R.id.gw_range, "")
                v.setViewVisibility(R.id.gw_graph, View.GONE)
                return
            }
            val color = if (g.stale) 0xFF848B94.toInt() else GlanceFormat.cardColor(g.range)
            v.setTextViewText(R.id.gw_value, g.value)
            v.setTextColor(R.id.gw_value, color)
            v.setInt(R.id.gw_value, "setPaintFlags",
                if (g.stale) Paint.STRIKE_THRU_TEXT_FLAG or Paint.ANTI_ALIAS_FLAG else Paint.ANTI_ALIAS_FLAG)
            v.setTextViewText(R.id.gw_arrow, if (g.stale) "" else g.arrow)
            v.setTextColor(R.id.gw_arrow, color)
            v.setTextViewText(R.id.gw_delta, if (g.stale) "" else g.delta)
            if (g.stale) {
                v.setTextViewText(R.id.gw_age, GlanceFormat.staleText(g.ageMs))
                v.setTextColor(R.id.gw_age, 0xFFFF5252.toInt())
                v.setTextViewText(R.id.gw_range, "")
            } else {
                v.setTextViewText(R.id.gw_age, HomeFormat.ago(g.ageMs))
                v.setTextColor(R.id.gw_age, 0xFF9AA0A8.toInt())
                v.setTextViewText(R.id.gw_range, HomeFormat.rangeLabel(g.range))
                v.setTextColor(R.id.gw_range, color)
            }
            v.setContentDescription(R.id.gw_value,
                if (g.stale) "Glucose ${g.value}, out of date. ${GlanceFormat.staleText(g.ageMs)}"
                else listOf("Glucose ${g.value}", g.delta, HomeFormat.rangeLabel(g.range), HomeFormat.ago(g.ageMs))
                    .filter { it.isNotEmpty() }.joinToString(", "))

            val graphW = widthDp - PADDING_DP
            val graphH = heightDp - PADDING_DP - TOP_ROW_DP
            if (graphW >= 80 && graphH >= 32) {
                val bitmap = BgSparklineBuilder(context)
                    .setBgGraphBuilder(BgGraphBuilder(context))
                    .setWidth(graphW.toFloat())
                    .setHeight(graphH.toFloat())
                    .showHighLine()
                    .showLowLine()
                    .build()
                v.setImageViewBitmap(R.id.gw_graph, bitmap)
                v.setViewVisibility(R.id.gw_graph, View.VISIBLE)
            } else {
                v.setViewVisibility(R.id.gw_graph, View.GONE)
            }
        }
    }
}
