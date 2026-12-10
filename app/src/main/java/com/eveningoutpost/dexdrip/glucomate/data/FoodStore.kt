package com.eveningoutpost.dexdrip.glucomate.data

import android.content.SharedPreferences
import com.eveningoutpost.dexdrip.glucomate.data.model.CustomFood
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Fork: "My Foods", the user's saved foods.
 *
 * GlucoMate kept these in a Room table. Inside xDrip the list is small enough to live as JSON in
 * the same encrypted preferences as GlucoMate's settings ([SettingsStore.prefs]), which avoids
 * adding Room and SQLCipher to xDrip. The behaviour of the old queries is kept: newest-first ties
 * are broken by last use, the most used foods come first, and saving the same name and carbs
 * again counts a use instead of adding a duplicate.
 */
object FoodStore {

    private const val KEY = "custom_foods"

    private val _foods = MutableStateFlow<List<CustomFood>>(emptyList())
    val foods: StateFlow<List<CustomFood>> = _foods.asStateFlow()

    @Volatile private var loaded = false

    @Synchronized
    fun load(prefs: SharedPreferences) {
        if (loaded) return
        _foods.value = sorted(parse(prefs.getString(KEY, null)))
        loaded = true
    }

    /** Save a food, or count another use of an existing one with the same name (any case) and carbs. */
    @Synchronized
    fun save(prefs: SharedPreferences, name: String, carbs: Int, serve: String = ""): CustomFood {
        load(prefs)
        val now = System.currentTimeMillis()
        val list = _foods.value
        val existing = list.firstOrNull { it.name.equals(name, ignoreCase = true) && it.carbs == carbs }
        val result: CustomFood
        val updated = if (existing != null) {
            result = existing.copy(useCount = existing.useCount + 1, lastUsed = now)
            list.map { if (it.id == existing.id) result else it }
        } else {
            result = CustomFood(id = (list.maxOfOrNull { it.id } ?: 0L) + 1, name = name, carbs = carbs, serve = serve,
                lastUsed = now, createdAt = now)
            list + result
        }
        publish(prefs, updated)
        return result
    }

    /** Add foods from an export file (see [FoodsTransfer.merge] for how duplicates are handled). */
    @Synchronized
    fun importFoods(prefs: SharedPreferences, imported: List<CustomFood>): FoodsTransfer.MergeResult {
        load(prefs)
        val result = FoodsTransfer.merge(_foods.value, imported)
        publish(prefs, result.foods)
        return result
    }

    @Synchronized
    fun delete(prefs: SharedPreferences, id: Long) {
        load(prefs)
        publish(prefs, _foods.value.filterNot { it.id == id })
    }

    private fun publish(prefs: SharedPreferences, list: List<CustomFood>) {
        val ordered = sorted(list)
        prefs.edit().putString(KEY, toJson(ordered)).apply()
        _foods.value = ordered
    }

    private fun sorted(list: List<CustomFood>) =
        list.sortedWith(compareByDescending<CustomFood> { it.useCount }.thenByDescending { it.lastUsed })

    private fun toJson(list: List<CustomFood>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject()
                .put("id", it.id).put("name", it.name).put("carbs", it.carbs).put("serve", it.serve)
                .put("category", it.category).put("useCount", it.useCount)
                .put("lastUsed", it.lastUsed).put("createdAt", it.createdAt))
        }
    }.toString()

    private fun parse(json: String?): List<CustomFood> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                CustomFood(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    carbs = o.getInt("carbs"),
                    serve = o.optString("serve", ""),
                    category = o.optString("category", "custom"),
                    useCount = o.optInt("useCount", 1),
                    lastUsed = o.optLong("lastUsed", 0L),
                    createdAt = o.optLong("createdAt", 0L),
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("GlucoMateFoods", "Could not read saved foods", e)
            emptyList()
        }
    }
}
