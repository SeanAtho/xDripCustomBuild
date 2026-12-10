package com.eveningoutpost.dexdrip.glucomate.data

import com.eveningoutpost.dexdrip.glucomate.data.model.CustomFood
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * "My Foods" as a JSON file: for moving saved foods from the standalone GlucoMate app into
 * GlucoMate inside xDrip, and for keeping a backup. The standalone app has the same file (only
 * the package differs), so both write and read the same format:
 *
 *     {"format": "glucomate-foods", "version": 1, "exportedAt": <ms>,
 *      "foods": [{"name": "Weet-Bix (2)", "carbs": 20, "serve": "2 biscuits", "category": "custom",
 *                 "useCount": 4, "lastUsed": <ms>, "createdAt": <ms>}, ...]}
 */
object FoodsTransfer {

    const val FORMAT = "glucomate-foods"
    const val VERSION = 1
    const val MIME_TYPE = "application/json"

    /** Foods with carbs outside this range are skipped on import, as a guard against bad files. */
    const val MAX_CARBS = 1000

    /** A file name for an export made at [time], e.g. glucomate_foods_20261211_0805.json. */
    fun suggestedFileName(time: Long = System.currentTimeMillis()): String =
        "glucomate_foods_" + SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date(time)) + ".json"

    fun encode(foods: List<CustomFood>, exportedAt: Long = System.currentTimeMillis()): String {
        val array = JSONArray()
        foods.forEach {
            array.put(JSONObject()
                .put("name", it.name).put("carbs", it.carbs).put("serve", it.serve)
                .put("category", it.category).put("useCount", it.useCount)
                .put("lastUsed", it.lastUsed).put("createdAt", it.createdAt))
        }
        return JSONObject()
            .put("format", FORMAT).put("version", VERSION).put("exportedAt", exportedAt)
            .put("foods", array)
            .toString(2)
    }

    /**
     * The foods in a file written by [encode], with id 0. Entries without a name, or with carbs
     * outside 1 to [MAX_CARBS] g, are skipped.
     *
     * @throws IllegalArgumentException if this isn't a GlucoMate foods file, or a newer version
     */
    fun decode(json: String): List<CustomFood> {
        val root = try { JSONObject(json) } catch (e: Exception) { null }
        require(root != null && root.optString("format") == FORMAT) { "This isn't a GlucoMate foods file" }
        require(root.optInt("version", 0) in 1..VERSION) { "This file is from a newer version of GlucoMate" }
        val array = root.optJSONArray("foods") ?: return emptyList()
        val now = System.currentTimeMillis()
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val name = o.optString("name", "").trim()
            val carbs = o.optInt("carbs", 0)
            if (name.isEmpty() || carbs !in 1..MAX_CARBS) return@mapNotNull null
            CustomFood(
                id = 0,
                name = name,
                carbs = carbs,
                serve = o.optString("serve", ""),
                category = o.optString("category", "custom"),
                useCount = o.optInt("useCount", 1).coerceAtLeast(1),
                lastUsed = o.optLong("lastUsed", now),
                createdAt = o.optLong("createdAt", now),
            )
        }
    }

    data class MergeResult(val foods: List<CustomFood>, val added: Int, val updated: Int)

    /**
     * Add [imported] foods to [saved] ones. A food with the same name (any case) and carbs as a
     * saved one is the same food, as when saving: it keeps the saved id and serving, and takes
     * the higher use count and later last use. Other foods are added with new ids. Duplicates
     * within [imported] are merged the same way.
     */
    fun merge(saved: List<CustomFood>, imported: List<CustomFood>): MergeResult {
        val result = saved.toMutableList()
        var nextId = (saved.maxOfOrNull { it.id } ?: 0L) + 1
        var added = 0
        var updated = 0
        for (food in imported) {
            val index = result.indexOfFirst { it.name.equals(food.name, ignoreCase = true) && it.carbs == food.carbs }
            if (index < 0) {
                result += food.copy(id = nextId++)
                added++
            } else {
                val existing = result[index]
                result[index] = existing.copy(
                    useCount = maxOf(existing.useCount, food.useCount),
                    lastUsed = maxOf(existing.lastUsed, food.lastUsed),
                )
                updated++
            }
        }
        return MergeResult(result, added, updated)
    }
}
