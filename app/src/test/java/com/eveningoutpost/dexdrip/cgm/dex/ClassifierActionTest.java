package com.eveningoutpost.dexdrip.cgm.dex;

import com.eveningoutpost.dexdrip.RobolectricTestWithConfig;
import com.eveningoutpost.dexdrip.models.BgReading;
import com.eveningoutpost.dexdrip.models.JoH;
import com.eveningoutpost.dexdrip.models.Sensor;
import com.eveningoutpost.dexdrip.utilitymodels.Constants;
import com.eveningoutpost.dexdrip.xdrip;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.robolectric.RuntimeEnvironment;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static com.google.common.truth.Truth.assertThat;

/**
 * Fork: Dexcom G7 glucose messages received in companion mode become readings.
 * <p>
 * A G7 sends trend 127 when it has no trend. The reading's arrow should then be hidden; the check
 * used to compare the slope with Double.NaN using ==, which is never true.
 */
public class ClassifierActionTest extends RobolectricTestWithConfig {

    private static final int NO_TREND = 127;

    @Before
    @Override
    public void setUp() {
        super.setUp();
        xdrip.setContextAlways(RuntimeEnvironment.application);
        Sensor.create(JoH.tsl() - Constants.HOUR_IN_MS);
        BgReading.deleteALL();
    }

    @After
    public void tearDown() {
        BgReading.deleteALL();
        Sensor.stopSensor();
        ClassifierAction.lastReadingTimestamp = 0; // shared with UiBasedCollector's de-duplication
        ClassifierAction.action(ClassifierAction.CONNECT, new byte[]{1}); // clears the backfill stream
    }

    /** A G7 reading without a trend is saved with its arrow hidden. */
    @Test
    public void g7ReadingWithoutTrendHidesArrow() {
        // :: Act
        ClassifierAction.action(ClassifierAction.CONTROL, g7Glucose(120, NO_TREND));

        // :: Verify
        final BgReading reading = BgReading.lastNoSenssor();
        assertThat(reading).isNotNull();
        assertThat(reading.calculated_value).isEqualTo(120d);
        assertThat(reading.hide_slope).isTrue();
    }

    /** A G7 reading with a trend keeps its arrow, with the trend as its slope. */
    @Test
    public void g7ReadingWithTrendShowsArrow() {
        // :: Act
        ClassifierAction.action(ClassifierAction.CONTROL, g7Glucose(120, 20)); // +2.0 mg/dL per minute

        // :: Verify
        final BgReading reading = BgReading.lastNoSenssor();
        assertThat(reading).isNotNull();
        assertThat(reading.hide_slope).isFalse();
        assertThat(reading.calculated_value_slope * Constants.MINUTE_IN_MS).isWithin(0.001).of(2.0);
    }

    /**
     * G7 backfill received in companion mode is kept up to 25 hours back, as the native collector
     * allows; it used to be dropped after 12 hours.
     */
    @Test
    public void g7BackfillFrom18HoursAgoIsKept() {
        // :: Setup
        final int clock = 200_000;                                  // transmitter seconds now
        ClassifierAction.action(ClassifierAction.CONNECT, new byte[]{1});
        ClassifierAction.action(ClassifierAction.CONTROL, g7Glucose(120, 0, clock));  // sets transmitter time
        ClassifierAction.action(ClassifierAction.CONTROL, new byte[]{0x59, 0, 0, 0}); // G7 backfill control
        ClassifierAction.action(ClassifierAction.BACKFILL, g7BackfillRecord(clock - 18 * 3600, 150));

        // :: Act
        ClassifierAction.processBackfill();

        // :: Verify
        final long expected = JoH.tsl() - 18 * Constants.HOUR_IN_MS;
        final BgReading backfilled = BgReading.getForPreciseTimestamp(expected, Constants.MINUTE_IN_MS * 2, false);
        assertThat(backfilled).isNotNull();
        assertThat(backfilled.calculated_value).isEqualTo(150d);
    }

    /** G7 backfill older than 25 hours is still refused. */
    @Test
    public void g7BackfillFrom30HoursAgoIsIgnored() {
        // :: Setup
        final int clock = 200_000;
        ClassifierAction.action(ClassifierAction.CONNECT, new byte[]{1});
        ClassifierAction.action(ClassifierAction.CONTROL, g7Glucose(120, 0, clock));
        ClassifierAction.action(ClassifierAction.CONTROL, new byte[]{0x59, 0, 0, 0});
        ClassifierAction.action(ClassifierAction.BACKFILL, g7BackfillRecord(clock - 30 * 3600, 150));

        // :: Act
        ClassifierAction.processBackfill();

        // :: Verify
        final long expected = JoH.tsl() - 30 * Constants.HOUR_IN_MS;
        assertThat(BgReading.getForPreciseTimestamp(expected, Constants.MINUTE_IN_MS * 2, false)).isNull();
    }

    /** One G7 backfill record: transmitter time, glucose, calibration state OK, extra byte, trend. */
    private static byte[] g7BackfillRecord(final int dexTime, final int mgdl) {
        final ByteBuffer record = ByteBuffer.allocate(9).order(ByteOrder.LITTLE_ENDIAN);
        record.putInt(dexTime);
        record.putShort((short) mgdl);
        record.put((byte) 0x06);   // calibration state: OK
        record.put((byte) 0);      // extra
        record.put((byte) 0);      // trend
        return record.array();
    }

    private static byte[] g7Glucose(final int mgdl, final int trend) {
        return g7Glucose(mgdl, trend, 100_000);
    }

    /** A G7 EGlucose message (opcode 0x4e) for a reading taken just now, calibration state OK. */
    private static byte[] g7Glucose(final int mgdl, final int trend, final int clock) {
        final ByteBuffer packet = ByteBuffer.allocate(19).order(ByteOrder.LITTLE_ENDIAN);
        packet.put((byte) 0x4e);         // opcode
        packet.put((byte) 0);            // status
        packet.putInt(clock);            // transmitter clock, seconds
        packet.putShort((short) 1);      // sequence
        packet.putShort((short) 0);      // unknown
        packet.putShort((short) 0);      // age of the reading, seconds
        packet.putShort((short) mgdl);   // glucose
        packet.put((byte) 0x06);         // calibration state: OK
        packet.put((byte) trend);        // tenths of mg/dL per minute
        packet.putShort((short) mgdl);   // predicted glucose
        return packet.array();
    }
}
