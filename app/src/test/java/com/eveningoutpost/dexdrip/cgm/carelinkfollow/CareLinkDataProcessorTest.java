package com.eveningoutpost.dexdrip.cgm.carelinkfollow;

import com.eveningoutpost.dexdrip.RobolectricTestWithConfig;

import org.junit.Test;

import static com.google.common.truth.Truth.assertThat;

/**
 * Fork: finger BG markers from CareLink with no real value must not become blood tests.
 */
public class CareLinkDataProcessorTest extends RobolectricTestWithConfig {

    @Test
    public void zeroOrMissingFingerBgIsNotAReading() {
        assertThat(CareLinkDataProcessor.hasFingerBgValue(null)).isFalse();
        assertThat(CareLinkDataProcessor.hasFingerBgValue(0.0)).isFalse();
        assertThat(CareLinkDataProcessor.hasFingerBgValue(-5.0)).isFalse();
    }

    @Test
    public void realFingerBgIsAReading() {
        assertThat(CareLinkDataProcessor.hasFingerBgValue(112.0)).isTrue();
        assertThat(CareLinkDataProcessor.hasFingerBgValue(0.5)).isTrue();
    }
}
