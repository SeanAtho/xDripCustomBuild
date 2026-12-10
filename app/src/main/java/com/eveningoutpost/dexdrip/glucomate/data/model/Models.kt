package com.eveningoutpost.dexdrip.glucomate.data.model

// Fork: ported from GlucoMate. Room annotations removed: inside xDrip, readings and treatments
// come from xDrip's own database and saved foods from FoodStore.

data class GlucoseReading(
    val id: Long = 0,
    val valueMgDl: Double, val valueMmol: Double, val slope: Double,
    val slopeName: String, val timestamp: Long, val receivedAt: Long,
    val sensorBattery: Int, val source: String = "xdrip"
) {
    companion object {
        fun fromMgDl(mgDl: Double): Double = (mgDl / 18.018 * 10).toLong() / 10.0
        fun isValid(mmol: Double): Boolean = mmol in 1.0..33.3
    }
}

data class Injection(
    val id: String, val units: Double, val timestamp: Long,
    val note: String = "", val carbsWithBolus: Double = 0.0,
    val syncedToXdrip: Boolean = false, val glucoseAtTime: Double = 0.0
)

data class MealEntry(
    val id: String, val totalCarbs: Double, val timestamp: Long,
    val items: String = "", val note: String = "", val syncedToXdrip: Boolean = false,
    val linkedInjectionId: String? = null
)

data class TimeProfile(
    val name: String,         // e.g. "Morning", "Afternoon", "Evening"
    val startHour: Int,       // 0-23
    val icr: Double,
    val isf: Double,
)

data class UserSettings(
    val icr: Double = 10.0, val isf: Double = 2.8, val targetBG: Double = 6.0,
    val diaHours: Double = 4.0, val maxBolus: Double = 25.0, val maxCorrection: Double = 10.0,
    val syncToXdrip: Boolean = true,
    val profilesEnabled: Boolean = false,
    val profiles: List<TimeProfile> = defaultProfiles(),
) {
    /** Get the active ICR for the current time of day */
    fun activeICR(hour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)): Double {
        if (!profilesEnabled || profiles.isEmpty()) return icr
        return activeProfile(hour).icr
    }

    /** Get the active ISF for the current time of day */
    fun activeISF(hour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)): Double {
        if (!profilesEnabled || profiles.isEmpty()) return isf
        return activeProfile(hour).isf
    }

    /** Find which profile is active at a given hour */
    fun activeProfile(hour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)): TimeProfile {
        if (profiles.isEmpty()) return TimeProfile("Default", 0, icr, isf)
        val sorted = profiles.sortedBy { it.startHour }
        // Find the last profile whose startHour <= current hour
        return sorted.lastOrNull { it.startHour <= hour } ?: sorted.last()
    }

    companion object {
        fun defaultProfiles() = listOf(
            TimeProfile("Morning", 5, 8.0, 2.2),
            TimeProfile("Midday", 11, 10.0, 2.8),
            TimeProfile("Evening", 17, 12.0, 3.2),
            TimeProfile("Night", 22, 10.0, 2.8),
        )
    }
}

enum class SlopeName(val arrow: String, val label: String) {
    DoubleUp("⇈", "Rising rapidly"), SingleUp("↑", "Rising"),
    FortyFiveUp("↗", "Rising slowly"), Flat("→", "Steady"),
    FortyFiveDown("↘", "Falling slowly"), SingleDown("↓", "Falling"),
    DoubleDown("⇊", "Falling rapidly");
    companion object {
        fun fromString(name: String): SlopeName = entries.find { it.name == name } ?: Flat
        fun fromRate(r: Double): SlopeName = when {
            r >= 0.17 -> DoubleUp; r >= 0.11 -> SingleUp; r >= 0.06 -> FortyFiveUp
            r >= -0.06 -> Flat; r >= -0.11 -> FortyFiveDown; r >= -0.17 -> SingleDown
            else -> DoubleDown
        }
    }
}

enum class GlucoseStatus(val label: String) {
    URGENT_LOW("URGENT LOW"), LOW("LOW"), IN_RANGE("IN RANGE"), HIGH("HIGH"), VERY_HIGH("VERY HIGH");
    companion object {
        fun fromMmol(mmol: Double): GlucoseStatus = when {
            mmol < 3.0 -> URGENT_LOW; mmol < 3.9 -> LOW; mmol <= 10.0 -> IN_RANGE
            mmol <= 13.9 -> HIGH; else -> VERY_HIGH
        }
    }
}

data class FoodResult(
    val name: String, val brand: String, val carbsPer100g: Double,
    val fiberPer100g: Double = 0.0, val proteinPer100g: Double = 0.0, val fatPer100g: Double = 0.0,
    val servingSize: String = "", val servingGrams: Double = 100.0,
    val imageUrl: String = "", val barcode: String = "", val source: String = "Open Food Facts"
) {
    // Rounded (not truncated) so e.g. 19.6g shows as 20g, not 19g.
    val carbsPerServing: Int get() = Math.round(carbsPer100g * servingGrams / 100).toInt()
}

data class FoodEstimate(
    val name: String, val carbsEstimate: Int, val carbsRangeLow: Int,
    val carbsRangeHigh: Int, val note: String, val category: String
)

data class CustomFood(
    val id: Long = 0,
    val name: String,
    val carbs: Int,
    val serve: String = "",
    val category: String = "custom",
    val useCount: Int = 1,
    val lastUsed: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
