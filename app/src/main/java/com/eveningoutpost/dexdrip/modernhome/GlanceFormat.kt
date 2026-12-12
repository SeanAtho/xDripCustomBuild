package com.eveningoutpost.dexdrip.modernhome

import java.util.Locale

/**
 * Fork: wording, colours and snooze choices shared by the reading notification, the
 * glucose widget and glucose alerts. Pure (no Android), so it's unit tested.
 */
object GlanceFormat {

    private const val MMOL = 18.0182

    /**
     * Range colours for text on the system notification shade, which may be light or dark.
     * Each passes 3:1 (large text) on white, Samsung's light and dark shades, and black, so no
     * theme detection is needed. Small text stays in the system's own colour.
     */
    fun shadeColor(range: HomeFormat.Range): Int = when (range) {
        HomeFormat.Range.URGENT_LOW -> 0xFFD32F2F.toInt()
        HomeFormat.Range.LOW -> 0xFFE53935.toInt()
        HomeFormat.Range.IN_RANGE -> 0xFF1F9D55.toInt()
        HomeFormat.Range.HIGH -> 0xFFB97F00.toInt()
        HomeFormat.Range.VERY_HIGH -> 0xFFD9601A.toInt()
    }

    /** Range colours on the widget's own dark card: the new home screen's colours. */
    fun cardColor(range: HomeFormat.Range): Int = when (range) {
        HomeFormat.Range.URGENT_LOW -> 0xFFE53935.toInt()
        HomeFormat.Range.LOW -> 0xFFFF5252.toInt()
        HomeFormat.Range.IN_RANGE -> 0xFF3DDC84.toInt()
        HomeFormat.Range.HIGH -> 0xFFFFCA28.toInt()
        HomeFormat.Range.VERY_HIGH -> 0xFFFF8A3D.toInt()
    }

    /** "No reading for 22 min – check sensor" */
    fun staleText(ageMs: Long): String = "No reading for ${HomeFormat.ago(ageMs).removeSuffix(" ago")} – check sensor"

    /** "1.4 u on board", or null when there's effectively none. */
    fun iobText(iob: Double?): String? =
        if (iob == null || iob.isNaN() || iob < 0.05) null else String.format(Locale.getDefault(), "%.1f u on board", iob)

    /** "+0.1 mmol/L", or empty when xDrip has no change to show. */
    fun deltaText(delta: String?, unit: String): String {
        val d = delta?.trim().orEmpty()
        return if (d.isEmpty() || d == "???" || d == "-") "" else "$d $unit"
    }

    /** "3.4 ↘  ·  Low alert": the reading first, then which alert. */
    fun alertTitle(value: String, arrow: String, alertName: String): String =
        listOf("$value ${arrow.trim()}".trim(), alertName.trim()).filter { it.isNotEmpty() }.joinToString("  ·  ")

    /** "Below your 3.9 mmol/L alert level" / "Above your 180 mg/dL alert level" */
    fun alertReason(above: Boolean, thresholdMgdl: Double, usingMgdl: Boolean): String {
        val level = if (usingMgdl) String.format(Locale.getDefault(), "%.0f mg/dL", thresholdMgdl)
        else String.format(Locale.getDefault(), "%.1f mmol/L", thresholdMgdl / MMOL)
        return (if (above) "Above" else "Below") + " your $level alert level"
    }

    /**
     * Snooze buttons for a glucose alert, shortest first: three choices that include the
     * alert's own default snooze. Lows get short choices (re-check after treating), urgent
     * lows shorter still and never more than 30 minutes.
     */
    fun snoozeChoices(above: Boolean, urgentLow: Boolean, defaultMins: Int): List<Int> {
        val base = when {
            urgentLow -> listOf(10, 15, 30)
            !above -> listOf(15, 30, 60)
            else -> listOf(30, 60, 120)
        }
        if (defaultMins <= 0) return base
        val d = defaultMins.coerceIn(5, if (urgentLow) 30 else 240)
        if (d in base) return base
        return listOf(base.first(), d, base.last()).distinct().sorted()
    }

    /** "15 min", "1 h", "1 h 30 min" */
    fun snoozeLabel(mins: Int): String = when {
        mins < 60 -> "$mins min"
        mins % 60 == 0 -> "${mins / 60} h"
        else -> "${mins / 60} h ${mins % 60} min"
    }
}
