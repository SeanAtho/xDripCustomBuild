package com.eveningoutpost.dexdrip.modernhome

import android.content.Context
import android.util.Log
import com.eveningoutpost.dexdrip.BestGlucose
import com.eveningoutpost.dexdrip.glucomate.data.SettingsStore
import com.eveningoutpost.dexdrip.glucomate.data.XdripSource
import com.eveningoutpost.dexdrip.glucomate.domain.IOBCalculator
import com.eveningoutpost.dexdrip.utilitymodels.Unitized

/** Fork: the current reading as the notification, lock screen and widget show it. */
data class Glance(
    val value: String,       // in the user's units, e.g. "6.4"
    val arrow: String,       // trend arrow, may be empty
    val delta: String,       // e.g. "+0.1 mmol/L", may be empty
    val mgdl: Double,
    val timestamp: Long,
    val stale: Boolean,      // over 15 minutes old, or xDrip says so
    val range: HomeFormat.Range,
    val iob: Double?,        // GlucoMate's insulin on board, when asked for
) {
    val ageMs: Long get() = System.currentTimeMillis() - timestamp

    /** The line under the reading: insulin on board, or why the reading can't be trusted. */
    fun detail(): String? = if (stale) GlanceFormat.staleText(ageMs) else GlanceFormat.iobText(iob)
}

object GlanceData {
    private const val TAG = "Glance"

    /** The latest reading, or null when there's none. Never throws. */
    @JvmStatic
    @JvmOverloads
    fun current(context: Context, withIob: Boolean = false): Glance? {
        return try {
            val dg = BestGlucose.getDisplayGlucose() ?: return null
            if (dg.mgdl <= 0 || dg.timestamp <= 0) return null
            val usingMgdl = Unitized.usingMgDl()
            val (low, high) = HomeRepository.targetMgdl(usingMgdl)
            val age = System.currentTimeMillis() - dg.timestamp
            Glance(
                value = dg.unitized ?: "",
                arrow = (dg.delta_arrow ?: "").trim(),
                delta = GlanceFormat.deltaText(dg.unitized_delta_no_units, if (usingMgdl) "mg/dL" else "mmol/L"),
                mgdl = dg.mgdl,
                timestamp = dg.timestamp,
                stale = dg.isStale || HomeFormat.freshness(age) == HomeFormat.Freshness.STALE,
                range = HomeFormat.range(dg.mgdl, low, high),
                iob = if (withIob) iob(context) else null,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Could not read the current glucose", e)
            null
        }
    }

    /** GlucoMate's insulin on board: the same figure as the home screen and dose calculator. */
    private fun iob(context: Context): Double? = try {
        val settings = SettingsStore.load(context)
        val since = System.currentTimeMillis() - (settings.diaHours * 3_600_000).toLong() - 60_000
        IOBCalculator.calculateIOB(XdripSource.injectionsSince(since), settings.diaHours)
    } catch (e: Exception) {
        Log.e(TAG, "Could not work out insulin on board", e)
        null
    }
}
