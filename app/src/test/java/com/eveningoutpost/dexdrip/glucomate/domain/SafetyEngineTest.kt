package com.eveningoutpost.dexdrip.glucomate.domain
import com.eveningoutpost.dexdrip.glucomate.data.model.UserSettings
import org.junit.Assert.*
import org.junit.Test
class SafetyEngineTest {
    private val s = UserSettings()
    @Test fun `urgent low blocks`() { val r = SafetyEngine.evaluate(2.8, 0.0, 0.0, 5.0, 2.0, 3, s); assertTrue(r.isBlocked); assertEquals(0.0, r.totalDose, 0.001) }
    @Test fun `low halves carb zeroes corr`() { val r = SafetyEngine.evaluate(3.5, 0.0, 0.0, 6.0, 2.0, 3, s); assertEquals(3.0, r.adjustedCarbDose, 0.001); assertEquals(0.0, r.adjustedCorrDose, 0.001) }
    @Test fun `stale blocks`() { val r = SafetyEngine.evaluate(7.0, 0.0, 0.0, 5.0, 0.0, 20, s); assertTrue(r.isBlocked) }
    @Test fun `max bolus caps`() { val r = SafetyEngine.evaluate(7.0, 0.0, 0.0, 20.0, 10.0, 3, s); assertEquals(25.0, r.totalDose, 0.001); assertTrue(r.isCapped) }
    // IOB model: residual IOB offsets correction fully, then reduces the carb dose by AT MOST 50%.
    @Test fun `IOB offsets correction before carbs`() {
        // corr=3, iob=2 -> correction reduced to 1.0, carbs untouched (4.0) -> total 5.0
        val r = SafetyEngine.evaluate(10.0, 0.0, 2.0, 4.0, 3.0, 3, s); assertEquals(5.0, r.totalDose, 0.001)
    }
    @Test fun `IOB exceeding correction reduces carbs up to half`() {
        // corr=0, iob=3, carb=5 -> carb reduced by min(3, 2.5)=2.5 -> total 2.5
        val r = SafetyEngine.evaluate(7.0, 0.0, 3.0, 5.0, 0.0, 3, s); assertEquals(2.5, r.totalDose, 0.001)
    }
    @Test fun `IOB never eliminates carb coverage`() {
        // corr=0, iob=10, carb=3 -> carb reduced by only 50% (1.5) -> total 1.5, never 0
        val r = SafetyEngine.evaluate(7.0, 0.0, 10.0, 3.0, 0.0, 3, s); assertEquals(1.5, r.totalDose, 0.001)
    }
    @Test fun `large dose confirms`() { val r = SafetyEngine.evaluate(7.0, 0.0, 0.0, 10.0, 0.0, 3, s); assertTrue(r.requiresConfirmation) }
    @Test fun `normal scenario`() { val r = SafetyEngine.evaluate(6.0, 0.0, 0.0, 4.0, 0.0, 3, s); assertFalse(r.isBlocked); assertEquals(4.0, r.totalDose, 0.001) }
}
