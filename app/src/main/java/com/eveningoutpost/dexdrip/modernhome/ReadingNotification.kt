package com.eveningoutpost.dexdrip.modernhome

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.RemoteViews
import com.eveningoutpost.dexdrip.R
import com.eveningoutpost.dexdrip.utilitymodels.Pref

/**
 * Fork: the ongoing reading notification's content, and the short version shown on a locked
 * screen. Notifications.createOngoingNotification still builds and posts the notification;
 * this only fills in its views.
 */
object ReadingNotification {

    /** Setting: the new layout (default on). Off gives xDrip's classic layout. */
    const val PREF_NEW_STYLE = "fork_reading_notification_new_style"

    /** Setting: show the reading, arrow and time on a locked screen (default on). */
    const val PREF_LOCK_SCREEN = "fork_reading_on_lock_screen"

    @JvmStatic fun newStyle(): Boolean = Pref.getBoolean(PREF_NEW_STYLE, true)

    @JvmStatic fun onLockScreen(): Boolean = Pref.getBoolean(PREF_LOCK_SCREEN, true)

    @JvmStatic
    fun collapsed(context: Context, g: Glance, graph: Bitmap?): RemoteViews =
        RemoteViews(context.packageName, R.layout.notification_reading_collapsed).also { fill(it, g, graph) }

    @JvmStatic
    fun expanded(context: Context, g: Glance, graph: Bitmap?): RemoteViews =
        RemoteViews(context.packageName, R.layout.notification_reading_expanded).also { fill(it, g, graph) }

    private fun fill(v: RemoteViews, g: Glance, graph: Bitmap?) {
        val color = GlanceFormat.shadeColor(g.range)
        v.setTextViewText(R.id.reading_value, if (g.stale) struck(g.value) else g.value)
        if (!g.stale) v.setTextColor(R.id.reading_value, color)
        v.setTextViewText(R.id.reading_arrow, if (g.stale) "" else g.arrow)
        if (!g.stale) v.setTextColor(R.id.reading_arrow, color)
        v.setTextViewText(R.id.reading_delta, if (g.stale) "" else g.delta)
        val detail = g.detail()
        if (detail == null) {
            v.setViewVisibility(R.id.reading_detail, View.GONE)
        } else {
            v.setViewVisibility(R.id.reading_detail, View.VISIBLE)
            // a warning is bold in the system text colour, which is readable on any shade
            v.setTextViewText(R.id.reading_detail, if (g.stale) bold(detail) else detail)
        }
        if (graph != null) {
            v.setImageViewBitmap(R.id.reading_graph, graph)
            v.setViewVisibility(R.id.reading_graph, View.VISIBLE)
        } else {
            v.setViewVisibility(R.id.reading_graph, View.GONE)
        }
        v.setContentDescription(R.id.reading_value, spoken(g))
    }

    /**
     * What a locked screen shows: the reading and arrow in the title, the reading's time in
     * the header, and a warning when readings have stopped. Nothing else.
     */
    @JvmStatic
    fun lockScreenVersion(context: Context, g: Glance?, smallIcon: Icon, channelId: String): Notification {
        val b = Notification.Builder(context, channelId)
            .setSmallIcon(smallIcon)
            .setCategory(Notification.CATEGORY_STATUS)
            .setOnlyAlertOnce(true)
            .setShowWhen(true)
        if (g == null) {
            b.setContentTitle("No reading yet")
        } else {
            b.setWhen(g.timestamp)
            val title = SpannableString(if (g.stale || g.arrow.isEmpty()) g.value else "${g.value} ${g.arrow}")
            if (g.stale) title.setSpan(StrikethroughSpan(), 0, title.length, 0)
            else title.setSpan(ForegroundColorSpan(GlanceFormat.shadeColor(g.range)), 0, title.length, 0)
            b.setContentTitle(title)
            if (g.stale) b.setContentText("No new reading – check sensor")
        }
        return b.build()
    }

    private fun spoken(g: Glance): String =
        if (g.stale) "Glucose ${g.value}, out of date. ${GlanceFormat.staleText(g.ageMs)}"
        else listOfNotNull("Glucose ${g.value}", g.delta.ifEmpty { null }, HomeFormat.rangeLabel(g.range), GlanceFormat.iobText(g.iob))
            .joinToString(", ")

    private fun struck(s: String) = SpannableString(s).apply { setSpan(StrikethroughSpan(), 0, length, 0) }

    private fun bold(s: String) = SpannableString(s).apply { setSpan(StyleSpan(Typeface.BOLD), 0, length, 0) }
}
