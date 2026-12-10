package com.eveningoutpost.dexdrip.glucomate.domain
import com.eveningoutpost.dexdrip.glucomate.data.model.Injection
import org.junit.Assert.*
import org.junit.Test
class IOBCalculatorTest {
    @Test fun `at time zero full dose active`() = assertEquals(1.0, IOBCalculator.iobFraction(0.0, 4.0), 0.001)
    @Test fun `at DIA no dose remains`() = assertEquals(0.0, IOBCalculator.iobFraction(240.0, 4.0), 0.001)
    @Test fun `before injection full dose`() = assertEquals(1.0, IOBCalculator.iobFraction(-10.0, 4.0), 0.001)
    @Test fun `past DIA zero`() = assertEquals(0.0, IOBCalculator.iobFraction(500.0, 4.0), 0.001)
    @Test fun `half DIA approx half`() { val f = IOBCalculator.iobFraction(120.0, 4.0); assertTrue("was $f", f in 0.3..0.7) }
    @Test fun `quarter DIA mostly active`() { val f = IOBCalculator.iobFraction(60.0, 4.0); assertTrue("was $f", f > 0.7) }
    @Test fun `monotonically decreasing`() { var prev = 1.0; for (t in 1..240 step 5) { val f = IOBCalculator.iobFraction(t.toDouble(), 4.0); assertTrue("t=$t", f <= prev); prev = f } }
    @Test fun `bounds 0 to 1`() { for (t in -60..360 step 5) { val f = IOBCalculator.iobFraction(t.toDouble(), 4.0); assertTrue("t=$t f=$f", f in 0.0..1.0) } }
    @Test fun `no injections zero IOB`() = assertEquals(0.0, IOBCalculator.calculateIOB(emptyList(), 4.0), 0.001)
    @Test fun `recent injection full IOB`() { val iob = IOBCalculator.calculateIOB(listOf(Injection("t", 5.0, System.currentTimeMillis() - 1000, "")), 4.0); assertTrue("was $iob", iob > 4.5) }
}
