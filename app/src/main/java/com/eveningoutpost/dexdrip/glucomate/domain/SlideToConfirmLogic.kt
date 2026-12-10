package com.eveningoutpost.dexdrip.glucomate.domain

/**
 * Pure interaction logic for the SlideToConfirm control, extracted from the Composable
 * so the safety-relevant thresholds are unit-testable without an emulator.
 *
 * The control fires its action only when the thumb is dragged at least
 * [COMPLETION_FRACTION] of the available track. This is what makes it resistant to
 * accidental taps — a property worth a regression test on a dosing screen.
 */
object SlideToConfirmLogic {

    /** Fraction of the track the thumb must reach before the action commits. */
    const val COMPLETION_FRACTION = 0.9f

    /**
     * Clamp a proposed thumb offset to the valid track range [0, maxOffset].
     * Mirrors the snapTo coercion in the drag handler.
     */
    fun clampOffset(proposed: Float, maxOffset: Float): Float =
        proposed.coerceIn(0f, maxOffset.coerceAtLeast(0f))

    /**
     * Whether releasing at [offset] should commit the action.
     * False for a zero/negative track (degenerate layout) so a 0-width control can
     * never auto-confirm.
     */
    fun shouldConfirm(offset: Float, maxOffset: Float): Boolean =
        maxOffset > 0f && offset >= maxOffset * COMPLETION_FRACTION

    /** Where the thumb settles after release: full track if confirmed, else snap back to 0. */
    fun restingOffset(offset: Float, maxOffset: Float): Float =
        if (shouldConfirm(offset, maxOffset)) maxOffset else 0f
}
