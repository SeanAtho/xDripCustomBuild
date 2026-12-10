package com.eveningoutpost.dexdrip.glucomate.data.food

import android.content.Context
import android.util.Log
import com.eveningoutpost.dexdrip.glucomate.data.model.FoodEntry

/**
 * Offline food source backed by the official FSANZ (Food Standards Australia New Zealand)
 * composition data, bundled as the asset `assets/ausnut_foods.csv`.
 *
 * WHY: Open Food Facts is crowd-sourced and unreliable for a dosing aid; FSANZ is the
 * authoritative Australian carbohydrate source. This loads it once, in memory, and serves
 * instant offline relevance-ranked search — no network, no rate limits, no junk results.
 *
 * SAFETY / GRACEFUL DEGRADATION:
 *  - If the asset is absent (it is NOT committed with fabricated data — it is generated
 *    from the real FSANZ download via tools/build_ausnut_asset.py), [isAvailable] is false
 *    and the app simply falls back to the existing curated list + Open Food Facts. No
 *    invented carb values ever enter the app.
 *  - Carb values are bounded 0..100 g/100g at load time (defence in depth; the generator
 *    already enforces this).
 *
 * Asset format (pipe-delimited; pipes chosen so commas in food names are safe):
 *     name|carbs_per_100g|category
 *
 * NOTE ON SERVING SIZE: AUSNUT composition is per 100 g. FoodEntry.carbs is an Int "per
 * serve" used elsewhere, so here a single entry represents a 100 g portion (serve = "100g")
 * with carbs = rounded carbs_per_100g. Portion scaling is the user's job at add-time, the
 * same as any per-100g nutrition panel — we never guess a serving size we don't have.
 */
object AusnutFoodSource {

    private const val TAG = "AusnutFoodSource"
    private const val ASSET = "glucomate_ausnut_foods.csv" // Fork: renamed inside xDrip's assets
    const val CATEGORY = "ausnut"

    @Volatile private var loaded = false
    @Volatile private var foods: List<FoodEntry> = emptyList()
    // Lowercased name cache, parallel to `foods`, to avoid re-lowercasing on every keystroke.
    @Volatile private var names: List<String> = emptyList()

    val isAvailable: Boolean get() = foods.isNotEmpty()
    val size: Int get() = foods.size

    /** Load the asset once. Safe to call repeatedly; cheap after the first call. */
    @Synchronized
    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        try {
            context.applicationContext.assets.open(ASSET).bufferedReader().use { reader ->
                val parsed = ArrayList<FoodEntry>(4000)
                reader.lineSequence().drop(1).forEach { line ->
                    if (line.isBlank()) return@forEach
                    val parts = line.split('|')
                    if (parts.size < 2) return@forEach
                    val name = parts[0].trim()
                    val carbs = parts[1].trim().toDoubleOrNull() ?: return@forEach
                    if (name.isEmpty() || carbs < 0.0 || carbs > 100.0) return@forEach
                    val rounded = Math.round(carbs).toInt()
                    parsed.add(
                        FoodEntry(
                            name = name,
                            carbs = rounded,             // per 100g
                            serve = "per 100g · FSANZ",
                            category = CATEGORY,
                            carbsLow = rounded,
                            carbsHigh = rounded,
                        )
                    )
                }
                foods = parsed
                names = parsed.map { it.name.lowercase() }
                Log.i(TAG, "Loaded ${foods.size} FSANZ foods from asset")
            }
        } catch (e: Exception) {
            // Asset not bundled yet (expected until the FSANZ converter has been run) — degrade silently.
            foods = emptyList(); names = emptyList()
            Log.i(TAG, "AUSNUT asset not present; offline FSANZ source disabled (${e.message})")
        }
    }

    /**
     * Relevance-ranked offline search. All query terms must appear in the name.
     * Rank: exact > starts-with > contains, then shorter (more specific) names first.
     */
    fun search(query: String, limit: Int = 25): List<FoodEntry> {
        val f = foods
        if (f.isEmpty() || query.length < 2) return emptyList()
        val terms = query.lowercase().split(" ").filter { it.isNotBlank() }
        if (terms.isEmpty()) return emptyList()
        val joined = terms.joinToString(" ")
        val nm = names
        val scored = ArrayList<Pair<Int, Int>>()  // (index, score)
        for (i in f.indices) {
            val n = nm[i]
            if (!terms.all { n.contains(it) }) continue
            val score = when {
                n == joined -> 0
                n.startsWith(joined) -> 1
                else -> 2
            }
            scored.add(i to score)
        }
        return scored
            .sortedWith(compareBy({ it.second }, { f[it.first].name.length }))
            .take(limit)
            .map { f[it.first] }
    }
}
