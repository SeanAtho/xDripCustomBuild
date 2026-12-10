package com.eveningoutpost.dexdrip.glucomate.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * GlucoMate colour system (dark theme).
 *
 * SAFETY NOTE: the glucose-STATUS colours (inRange / nearEdge / high / veryHigh / low /
 * urgentLow) are meaningful — a glance at the colour conveys clinical state. They were
 * previously the stock Material palette; they have been TUNED for higher saturation and
 * better separation between adjacent states (esp. high-amber vs veryHigh-orange, which
 * were hard to tell apart). Semantics are unchanged: green = in range, amber = high,
 * orange = very high, red = low/urgent. See the per-colour notes below; any change here
 * should be reviewed clinically.
 */
data class GlucoMateColors(
    val background: Color = Color(0xFF0A0B0D), val card: Color = Color(0xFF15171B),
    val elevated: Color = Color(0xFF20242B), val border: Color = Color(0xFF2B3038),
    val textPrimary: Color = Color(0xFFEDEFF2), val textSecondary: Color = Color(0xFF9AA0A8),
    val textDim: Color = Color(0xFF5B626B),
    // ── Glucose status colours (TUNED — see header) ───────────────────────────────
    val inRange: Color = Color(0xFF3DDC84),    // was 4CAF50 — brighter, "healthy" green, pops on near-black
    val nearEdge: Color = Color(0xFF9CCC65),   // was 8BC34A — slightly warmer lime
    val high: Color = Color(0xFFFFCA28),       // was FFC107 — cleaner amber, clearly distinct from veryHigh
    val veryHigh: Color = Color(0xFFFF8A3D),   // was FF9800 — deeper orange, more separation from amber
    val low: Color = Color(0xFFFF5252),        // was F44336 — brighter alert red, higher contrast on dark
    val urgentLow: Color = Color(0xFFE53935),  // was D32F2F — kept deep/dangerous but a touch more luminous
    // ── Functional accents ────────────────────────────────────────────────────────
    val food: Color = Color(0xFF42A5F5), val insulin: Color = Color(0xFFB060D0),
    val sync: Color = Color(0xFF26C6B0),
    // ── Low-alpha tints (drawn over the dark background) ───────────────────────────
    val inRangeDim: Color = Color(0x1F3DDC84), val highDim: Color = Color(0x1FFFCA28),
    val orangeDim: Color = Color(0x1FFF8A3D), val lowDim: Color = Color(0x1FFF5252),
    val foodDim: Color = Color(0x1F42A5F5), val insulinDim: Color = Color(0x24B060D0),
    val syncDim: Color = Color(0x1F26C6B0),
) {
    fun forGlucose(mmol: Double): Color = when {
        mmol < 3.0 -> urgentLow; mmol < 3.9 -> low; mmol <= 10.0 -> inRange; mmol <= 13.9 -> high; else -> veryHigh
    }
    fun forGlucoseDim(mmol: Double): Color = when {
        mmol < 3.0 -> lowDim; mmol < 3.9 -> orangeDim; mmol <= 10.0 -> inRangeDim; mmol <= 13.9 -> highDim; else -> orangeDim
    }
}

val LocalGlucoMateColors = staticCompositionLocalOf { GlucoMateColors() }

@Composable
fun GlucoMateTheme(content: @Composable () -> Unit) {
    val colors = GlucoMateColors()
    val material = darkColorScheme(
        background = colors.background, surface = colors.card, surfaceVariant = colors.elevated,
        onBackground = colors.textPrimary, onSurface = colors.textPrimary,
        primary = colors.insulin, secondary = colors.food, tertiary = colors.inRange,
        error = colors.low, outline = colors.border)
    CompositionLocalProvider(LocalGlucoMateColors provides colors) {
        MaterialTheme(colorScheme = material, content = content)
    }
}

object GlucoMateTheme {
    val colors: GlucoMateColors @Composable get() = LocalGlucoMateColors.current
}
