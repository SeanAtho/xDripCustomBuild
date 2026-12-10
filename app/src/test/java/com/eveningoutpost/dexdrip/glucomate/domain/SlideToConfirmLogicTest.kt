package com.eveningoutpost.dexdrip.glucomate.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Safety property of the slide-to-confirm control used to record injections and confirm
 * large doses: a short/accidental drag must NOT commit; only a near-full drag does.
 */
class SlideToConfirmLogicTest {

    private val track = 300f // arbitrary track width in px

    @Test fun `tiny drag does not confirm`() {
        assertFalse(SlideToConfirmLogic.shouldConfirm(offset = 10f, maxOffset = track))
    }

    @Test fun `drag just below threshold does not confirm`() {
        val justUnder = track * (SlideToConfirmLogic.COMPLETION_FRACTION - 0.01f)
        assertFalse(SlideToConfirmLogic.shouldConfirm(justUnder, track))
    }

    @Test fun `drag at threshold confirms`() {
        val atThreshold = track * SlideToConfirmLogic.COMPLETION_FRACTION
        assertTrue(SlideToConfirmLogic.shouldConfirm(atThreshold, track))
    }

    @Test fun `full drag confirms`() {
        assertTrue(SlideToConfirmLogic.shouldConfirm(track, track))
    }

    @Test fun `zero-width track can never confirm`() {
        // Degenerate layout must not auto-fire a dose action.
        assertFalse(SlideToConfirmLogic.shouldConfirm(0f, 0f))
    }

    @Test fun `offset is clamped to track`() {
        assertEquals(0f, SlideToConfirmLogic.clampOffset(-50f, track))
        assertEquals(track, SlideToConfirmLogic.clampOffset(9999f, track))
        assertEquals(150f, SlideToConfirmLogic.clampOffset(150f, track))
    }

    @Test fun `resting offset snaps back when not confirmed`() {
        assertEquals(0f, SlideToConfirmLogic.restingOffset(50f, track))
    }

    @Test fun `resting offset settles full when confirmed`() {
        assertEquals(track, SlideToConfirmLogic.restingOffset(track, track))
    }
}
