package com.eveningoutpost.dexdrip.modernhome

import com.eveningoutpost.dexdrip.modernhome.HomeFormat.Freshness
import com.eveningoutpost.dexdrip.modernhome.HomeFormat.NavGroup
import com.eveningoutpost.dexdrip.modernhome.HomeFormat.Range
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fork: the new home screen's wording and colour rules. */
class HomeFormatTest {

    private val minute = 60_000L
    private val hour = 60 * minute
    private val day = 24 * hour

    // 70 to 180 mg/dL (3.9 to 10.0 mmol/L), the usual target
    private fun range(mgdl: Double, low: Double = 70.0, high: Double = 180.0) = HomeFormat.range(mgdl, low, high)

    @Test fun `in range between the marks`() = assertEquals(Range.IN_RANGE, range(120.0))
    @Test fun `a value on the low mark counts as low, like xDrip`() = assertEquals(Range.LOW, range(70.0))
    @Test fun `a value on the high mark counts as high, like xDrip`() = assertEquals(Range.HIGH, range(180.0))
    @Test fun `urgent low below 54`() { assertEquals(Range.URGENT_LOW, range(53.9)); assertEquals(Range.LOW, range(54.0)) }
    @Test fun `very high from 250`() { assertEquals(Range.VERY_HIGH, range(250.0)); assertEquals(Range.HIGH, range(249.0)) }
    @Test fun `urgent low wins even with a low mark under 54`() = assertEquals(Range.URGENT_LOW, range(50.0, low = 45.0))
    @Test fun `no very high band when the high mark is above 250`() {
        assertEquals(Range.IN_RANGE, range(260.0, high = 270.0))
        assertEquals(Range.HIGH, range(280.0, high = 270.0))
    }
    @Test fun `every range has a label`() = Range.entries.forEach { assertTrue(HomeFormat.rangeLabel(it).isNotBlank()) }

    @Test fun `freshness steps`() {
        assertEquals(Freshness.NONE, HomeFormat.freshness(null))
        assertEquals(Freshness.NONE, HomeFormat.freshness(-1))
        assertEquals(Freshness.FRESH, HomeFormat.freshness(0))
        assertEquals(Freshness.FRESH, HomeFormat.freshness(7 * minute))
        assertEquals(Freshness.LATE, HomeFormat.freshness(7 * minute + 1))
        assertEquals(Freshness.LATE, HomeFormat.freshness(15 * minute))
        assertEquals(Freshness.STALE, HomeFormat.freshness(15 * minute + 1))
    }

    @Test fun `ago wording`() {
        assertEquals("just now", HomeFormat.ago(30_000))
        assertEquals("just now", HomeFormat.ago(-5_000))
        assertEquals("4 min ago", HomeFormat.ago(4 * minute + 59_000))
        assertEquals("1 h ago", HomeFormat.ago(hour))
        assertEquals("1 h 5 min ago", HomeFormat.ago(hour + 5 * minute))
        assertEquals("3 d ago", HomeFormat.ago(3 * day + 2 * hour))
    }

    @Test fun `duration wording`() {
        assertEquals("6d 4h", HomeFormat.duration(6 * day + 4 * hour + 10 * minute))
        assertEquals("3h 20m", HomeFormat.duration(3 * hour + 20 * minute))
        assertEquals("12m", HomeFormat.duration(12 * minute))
        assertEquals("0m", HomeFormat.duration(-1))
    }

    @Test fun `life used`() {
        assertEquals(0.5f, HomeFormat.lifeUsed(5 * day, 5 * day), 0.0001f)
        assertEquals(1f, HomeFormat.lifeUsed(11 * day, -1 * day), 0.0001f)
        assertEquals(0f, HomeFormat.lifeUsed(0, 0), 0.0001f)
    }

    @Test fun `time in range counts values strictly inside the marks`() {
        assertNull(HomeFormat.timeInRangePercent(emptyList(), 70.0, 180.0))
        assertEquals(50, HomeFormat.timeInRangePercent(listOf(70.0, 100.0, 150.0, 180.0), 70.0, 180.0))
        assertEquals(67, HomeFormat.timeInRangePercent(listOf(100.0, 120.0, 200.0), 70.0, 180.0))
    }

    @Test fun `menu entries go to the right tab`() {
        assertEquals(NavGroup.SENSOR, HomeFormat.navGroup("StartNewSensor"))
        assertEquals(NavGroup.SENSOR, HomeFormat.navGroup("AddCalibration"))
        assertEquals(NavGroup.ALERTS, HomeFormat.navGroup("SnoozeActivity"))
        assertEquals(NavGroup.TOOLS, HomeFormat.navGroup("StatsActivity"))
        assertEquals(NavGroup.HIDDEN, HomeFormat.navGroup("Home"))
        assertEquals(NavGroup.HIDDEN, HomeFormat.navGroup(null))
    }

    @Test fun `calibration entries`() {
        assertTrue(HomeFormat.isCalibration("AddCalibration"))
        assertTrue(HomeFormat.isCalibration("DoubleCalibrationActivity"))
        assertFalse(HomeFormat.isCalibration("StopSensor"))
        assertFalse(HomeFormat.isCalibration(null))
    }
}
