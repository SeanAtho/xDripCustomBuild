package com.eveningoutpost.dexdrip.glucomate.domain

/**
 * Pure carb-dedup arithmetic, extracted from GlucoMateViewModel so it is unit-testable
 * without Android dependencies (Application, SharedPreferences, Room).
 *
 * Problem this solves (review finding #4): when a user taps "Log carbs only" and then
 * later records a dose for the SAME meal, the carbs must not be logged/broadcast twice
 * to xDrip+ and the local history. The ViewModel tracks how many grams have already been
 * sent for the current meal; these helpers compute the not-yet-sent delta.
 */
object MealCarbTracker {

    /**
     * Grams of carbs that still need to be logged/broadcast, given how many have already
     * been sent for the current meal. Never negative (a smaller running total than already
     * sent — e.g. an item was removed — yields 0 new carbs, not a negative correction).
     *
     * @param totalCarbs current meal-tray total (grams)
     * @param alreadyLogged grams already logged/broadcast for this meal
     */
    fun newCarbs(totalCarbs: Int, alreadyLogged: Int): Int =
        (totalCarbs - alreadyLogged).coerceAtLeast(0)

    /**
     * The updated "already logged" watermark after sending [totalCarbs]. Monotonic —
     * it never decreases within a meal, so removing then re-adding items can't cause a
     * re-send of carbs that were already broadcast.
     */
    fun nextWatermark(totalCarbs: Int, alreadyLogged: Int): Int =
        maxOf(alreadyLogged, totalCarbs)
}
