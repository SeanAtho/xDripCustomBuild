package com.eveningoutpost.dexdrip.glucomate.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Covers review finding #4: carbs must never be double-logged/broadcast when a user
 * taps "Log carbs only" and then records a dose for the same meal.
 */
class MealCarbTrackerTest {

    @Test fun `first log sends all carbs`() {
        assertEquals(40, MealCarbTracker.newCarbs(totalCarbs = 40, alreadyLogged = 0))
    }

    @Test fun `dose after log-carbs-only sends nothing extra`() {
        // logCarbsOnly already sent 40; recording the dose for the same 40g sends 0.
        assertEquals(0, MealCarbTracker.newCarbs(totalCarbs = 40, alreadyLogged = 40))
    }

    @Test fun `only the added delta is sent`() {
        // 40g logged, user adds a 20g item, then doses -> only 20g new.
        assertEquals(20, MealCarbTracker.newCarbs(totalCarbs = 60, alreadyLogged = 40))
    }

    @Test fun `removing items never produces negative carbs`() {
        assertEquals(0, MealCarbTracker.newCarbs(totalCarbs = 30, alreadyLogged = 40))
    }

    @Test fun `watermark is monotonic`() {
        // After sending 40, watermark is 40. A later smaller total can't lower it,
        // so previously-sent carbs are never re-broadcast.
        assertEquals(40, MealCarbTracker.nextWatermark(totalCarbs = 30, alreadyLogged = 40))
        assertEquals(60, MealCarbTracker.nextWatermark(totalCarbs = 60, alreadyLogged = 40))
    }

    @Test fun `full sequence log then add then dose`() {
        var sent = 0
        // 1) log carbs only for 40g
        val first = MealCarbTracker.newCarbs(40, sent); sent = MealCarbTracker.nextWatermark(40, sent)
        // 2) add 20g (tray now 60), record dose
        val second = MealCarbTracker.newCarbs(60, sent); sent = MealCarbTracker.nextWatermark(60, sent)
        assertEquals(40, first)
        assertEquals(20, second)
        assertEquals(60, sent)       // exactly the meal total reached xDrip+, never 100
        assertEquals(60, first + second)
    }
}
