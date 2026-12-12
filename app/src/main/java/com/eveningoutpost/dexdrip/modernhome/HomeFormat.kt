package com.eveningoutpost.dexdrip.modernhome

import kotlin.math.roundToInt

/**
 * Fork: the rules behind the new home screen's wording and colours, kept free of Android so
 * they can be unit tested. Everything here is presentation: no glucose maths.
 */
object HomeFormat {

    /** International consensus thresholds for urgent low and very high, in mg/dL. */
    const val URGENT_LOW_MGDL = 54.0
    const val VERY_HIGH_MGDL = 250.0

    enum class Range { URGENT_LOW, LOW, IN_RANGE, HIGH, VERY_HIGH }

    /**
     * Where a reading sits, using the user's own low and high marks (xDrip treats a value equal
     * to a mark as outside the range, as BestGlucose.isLow/isHigh do) and the consensus urgent
     * low and very high limits.
     */
    fun range(mgdl: Double, lowMgdl: Double, highMgdl: Double): Range = when {
        mgdl < URGENT_LOW_MGDL -> Range.URGENT_LOW
        mgdl <= lowMgdl -> Range.LOW
        mgdl >= VERY_HIGH_MGDL && VERY_HIGH_MGDL > highMgdl -> Range.VERY_HIGH
        mgdl >= highMgdl -> Range.HIGH
        else -> Range.IN_RANGE
    }

    fun rangeLabel(range: Range): String = when (range) {
        Range.URGENT_LOW -> "Urgent low"
        Range.LOW -> "Low"
        Range.IN_RANGE -> "In range"
        Range.HIGH -> "High"
        Range.VERY_HIGH -> "Very high"
    }

    enum class Freshness { FRESH, LATE, STALE, NONE }

    /**
     * How current the latest reading is: a 5-minute sensor is fresh up to 7 minutes, late after
     * one missed reading, and stale after 15 minutes (when GlucoMate also stops suggesting doses).
     */
    fun freshness(ageMs: Long?): Freshness = when {
        ageMs == null || ageMs < 0 -> Freshness.NONE
        ageMs <= 7 * MINUTE -> Freshness.FRESH
        ageMs <= 15 * MINUTE -> Freshness.LATE
        else -> Freshness.STALE
    }

    /** "just now", "4 min ago", "1 h 5 min ago", "3 d ago". */
    fun ago(ageMs: Long): String {
        val minutes = (ageMs / MINUTE).coerceAtLeast(0)
        return when {
            minutes < 1 -> "just now"
            minutes < 60 -> "$minutes min ago"
            minutes < 24 * 60 -> "${minutes / 60} h" + (if (minutes % 60 > 0) " ${minutes % 60} min" else "") + " ago"
            else -> "${minutes / (24 * 60)} d ago"
        }
    }

    /** A length of time, two units at most: "6d 4h", "3h 20m", "12m". */
    fun duration(ms: Long): String {
        val minutes = (ms / MINUTE).coerceAtLeast(0)
        val days = minutes / (24 * 60)
        val hours = (minutes % (24 * 60)) / 60
        val mins = minutes % 60
        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }

    /** Share of a sensor's life already used, 0 to 1. */
    fun lifeUsed(elapsedMs: Long, remainingMs: Long): Float {
        val total = elapsedMs + remainingMs
        if (total <= 0) return 0f
        return (elapsedMs.toFloat() / total).coerceIn(0f, 1f)
    }

    /** Whole-number percentage of [valuesMgdl] strictly between the low and high marks. */
    fun timeInRangePercent(valuesMgdl: List<Double>, lowMgdl: Double, highMgdl: Double): Int? {
        if (valuesMgdl.isEmpty()) return null
        val inRange = valuesMgdl.count { it > lowMgdl && it < highMgdl }
        return (inRange * 100.0 / valuesMgdl.size).roundToInt()
    }

    /** Which tab an entry from xDrip's navigation menu belongs to, by its target screen. */
    enum class NavGroup { SENSOR, ALERTS, TOOLS, HIDDEN }

    fun navGroup(targetClassSimpleName: String?): NavGroup = when (targetClassSimpleName) {
        "CalibrationGraph", "AddCalibration", "CalibrationOverride", "DoubleCalibrationActivity",
        "StopSensor", "StartNewSensor", "BluetoothScan", "MegaStatus" -> NavGroup.SENSOR
        "AlertList", "SnoozeActivity" -> NavGroup.ALERTS
        "BgReadingTable", "CalibrationDataTable", "NoteSearch", "StatsActivity", "BGHistory" -> NavGroup.TOOLS
        else -> NavGroup.HIDDEN // Home and Settings have their own places
    }

    /** True for menu entries that calibrate, so Today can offer them as a quick action. */
    fun isCalibration(targetClassSimpleName: String?): Boolean =
        targetClassSimpleName in setOf("AddCalibration", "CalibrationOverride", "DoubleCalibrationActivity")

    private const val MINUTE = 60_000L
}
