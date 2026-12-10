package com.eveningoutpost.dexdrip.glucomate.ui.anim

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Shared motion/feel toolkit. Keeps animation timing consistent across screens and
 * ensures every decorative animation respects the system "remove animations" setting.
 *
 * Design rule for a dosing app: motion must never delay a number a user makes an
 * insulin decision on. Durations are short; safety blocks are never gated on animation.
 */
object Motion {
    const val FAST = 150
    const val MEDIUM = 300
    const val SLOW = 400
}

/**
 * True when the user has reduced/removed animations at the OS level
 * (Settings -> Accessibility, or Developer options animation scale = off).
 * Decorative animations should collapse to instant when this is true.
 */
@Composable
fun reduceMotion(): Boolean {
    val ctx = LocalContext.current
    return remember(ctx) {
        try {
            Settings.Global.getFloat(
                ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Smoothly animates a numeric value toward [target] when it changes (e.g. BG updates,
 * suggested dose changes as carbs are added). Returns [target] unchanged under reduce-motion.
 *
 * Note: this animates on *change*, not on first appearance — intentionally, so a BG/dose
 * never visibly sweeps up from 0 the first time it's shown.
 */
@Composable
fun rememberCountUp(target: Float, durationMs: Int = Motion.MEDIUM): Float {
    val rm = reduceMotion()
    val v by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = if (rm) 0 else durationMs, easing = FastOutSlowInEasing),
        label = "countUp"
    )
    return v
}

/**
 * Tactile press-scale for tappable surfaces. Apply alongside a `clickable` that shares
 * the same [interactionSource]. No-op under reduce-motion.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val rm = reduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !rm) pressedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "pressScale"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Drop-in replacement for `Modifier.clickable { }` that adds a tactile press-scale and
 * keeps the standard ripple. One-liner so call sites stay readable. Honours reduce-motion
 * (scale becomes a no-op) via [pressScale].
 */
fun Modifier.pressClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    this
        .pressScale(interaction, pressedScale)
        .clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Thin wrapper over Compose haptics with intent-named methods so call sites read clearly.
 *   tick()    - light confirmation: adding an item, stepper +/-, tab change
 *   confirm() - weighty commitment: recording an injection, confirming a large dose
 *   warn()    - a safety block appeared
 */
class Haptics(private val hf: HapticFeedback) {
    fun tick() = hf.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    fun confirm() = hf.performHapticFeedback(HapticFeedbackType.LongPress)
    fun warn() = hf.performHapticFeedback(HapticFeedbackType.LongPress)
}

@Composable
fun rememberHaptics(): Haptics {
    val hf = LocalHapticFeedback.current
    return remember(hf) { Haptics(hf) }
}
