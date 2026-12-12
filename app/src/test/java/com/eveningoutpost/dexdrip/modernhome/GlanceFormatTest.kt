package com.eveningoutpost.dexdrip.modernhome

import com.eveningoutpost.dexdrip.modernhome.HomeFormat.Range
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fork: wording and choices for the reading notification, widget and alerts. */
class GlanceFormatTest {

    private val minute = 60_000L

    @Test fun `every range has a distinct colour in both palettes`() {
        assertEquals(Range.entries.size, Range.entries.map { GlanceFormat.shadeColor(it) }.toSet().size)
        assertEquals(Range.entries.size, Range.entries.map { GlanceFormat.cardColor(it) }.toSet().size)
    }

    @Test fun `stale wording`() {
        assertEquals("No reading for 22 min – check sensor", GlanceFormat.staleText(22 * minute))
        assertEquals("No reading for 1 h 5 min – check sensor", GlanceFormat.staleText(65 * minute))
    }

    @Test fun `insulin on board wording`() {
        assertNull(GlanceFormat.iobText(null))
        assertNull(GlanceFormat.iobText(0.0))
        assertNull(GlanceFormat.iobText(0.04))
        assertNull(GlanceFormat.iobText(Double.NaN))
        assertTrue(GlanceFormat.iobText(1.4)!!.endsWith(" u on board"))
    }

    @Test fun `change wording`() {
        assertEquals("+0.1 mmol/L", GlanceFormat.deltaText("+0.1", "mmol/L"))
        assertEquals("", GlanceFormat.deltaText("???", "mmol/L"))
        assertEquals("", GlanceFormat.deltaText(null, "mg/dL"))
        assertEquals("", GlanceFormat.deltaText("  ", "mg/dL"))
    }

    @Test fun `alert title leads with the reading`() {
        assertEquals("3.4 ↘  ·  Low alert", GlanceFormat.alertTitle("3.4", "↘", "Low alert"))
        assertEquals("3.4  ·  Low alert", GlanceFormat.alertTitle("3.4", "", "Low alert"))
        assertEquals("3.4 ↘", GlanceFormat.alertTitle("3.4", "↘", " "))
    }

    @Test fun `alert reason in the user's units`() {
        assertTrue(GlanceFormat.alertReason(false, 70.0, usingMgdl = false).matches(Regex("Below your 3[.,]9 mmol/L alert level")))
        assertEquals("Above your 180 mg/dL alert level", GlanceFormat.alertReason(true, 180.0, usingMgdl = true))
    }

    @Test fun `snooze choices keep the alert's default`() {
        assertEquals(listOf(15, 30, 60), GlanceFormat.snoozeChoices(above = false, urgentLow = false, defaultMins = 30))
        assertEquals(listOf(15, 20, 60), GlanceFormat.snoozeChoices(above = false, urgentLow = false, defaultMins = 20))
        assertEquals(listOf(30, 60, 120), GlanceFormat.snoozeChoices(above = true, urgentLow = false, defaultMins = 0))
        assertEquals(listOf(30, 90, 120), GlanceFormat.snoozeChoices(above = true, urgentLow = false, defaultMins = 90))
    }

    @Test fun `urgent low snoozes stay short`() {
        assertEquals(listOf(10, 15, 30), GlanceFormat.snoozeChoices(above = false, urgentLow = true, defaultMins = 60))
        assertEquals(listOf(5, 10, 30), GlanceFormat.snoozeChoices(above = false, urgentLow = true, defaultMins = 5))
        assertTrue(GlanceFormat.snoozeChoices(above = false, urgentLow = true, defaultMins = 600).all { it <= 30 })
    }

    @Test fun `long default snoozes are capped`() {
        assertEquals(listOf(30, 120, 240), GlanceFormat.snoozeChoices(above = true, urgentLow = false, defaultMins = 600))
    }

    @Test fun `snooze labels`() {
        assertEquals("15 min", GlanceFormat.snoozeLabel(15))
        assertEquals("1 h", GlanceFormat.snoozeLabel(60))
        assertEquals("2 h", GlanceFormat.snoozeLabel(120))
        assertEquals("1 h 30 min", GlanceFormat.snoozeLabel(90))
    }
}
