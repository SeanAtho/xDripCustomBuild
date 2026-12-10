package com.eveningoutpost.dexdrip.glucomate.data;

import com.eveningoutpost.dexdrip.RobolectricTestWithConfig;
import com.eveningoutpost.dexdrip.glucomate.data.model.Injection;
import com.eveningoutpost.dexdrip.glucomate.data.model.MealEntry;
import com.eveningoutpost.dexdrip.glucomate.domain.IOBCalculator;
import com.eveningoutpost.dexdrip.models.JoH;
import com.eveningoutpost.dexdrip.models.Treatments;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

/**
 * Fork: GlucoMate reads its doses and carbs from xDrip's treatments, and saves them there.
 * <p>
 * The point of the merge was that insulin on board counts every dose xDrip knows about, not only
 * the ones logged in GlucoMate, so these tests log treatments the way xDrip itself does.
 */
public class XdripSourceTest extends RobolectricTestWithConfig {

    private static final long MINUTE = 60_000L;
    private static final long DAY = 86_400_000L;

    @Before
    @Override
    public void setUp() {
        super.setUp();
        Treatments.delete_all();
    }

    @After
    public void tearDown() {
        Treatments.delete_all();
    }

    /** A dose logged in xDrip itself counts towards GlucoMate's insulin on board. */
    @Test
    public void doseLoggedInXdripCountsTowardsIob() {
        // :: Setup
        final long now = JoH.tsl();
        Treatments.create(0, 3.0, now - 30 * MINUTE);   // 3u, 30 minutes ago, entered in xDrip
        Treatments.create(40, 0, now - 20 * MINUTE);    // carbs only

        // :: Act
        final List<Injection> injections = XdripSource.INSTANCE.injectionsSince(now - DAY);
        final double iob = IOBCalculator.INSTANCE.calculateIOB(injections, 4.0);

        // :: Verify
        assertThat(injections).hasSize(2);
        assertThat(injections.get(0).getTimestamp()).isGreaterThan(injections.get(1).getTimestamp()); // newest first
        // GlucoMate's curve keeps about 96% of a dose 30 minutes into a 4-hour DIA: 3u -> 2.87u
        assertThat(iob).isWithin(0.02).of(2.87);
    }

    /** Only treatments with carbs are meals, and their carbs carry over. */
    @Test
    public void mealsAreTreatmentsWithCarbs() {
        // :: Setup
        final long now = JoH.tsl();
        Treatments.create(0, 2.0, now - 40 * MINUTE);
        Treatments.create(35, 3.5, now - 10 * MINUTE);

        // :: Act
        final List<MealEntry> meals = XdripSource.INSTANCE.mealsSince(now - DAY);

        // :: Verify
        assertThat(meals).hasSize(1);
        assertThat(meals.get(0).getTotalCarbs()).isEqualTo(35.0);
    }

    /** A dose recorded in GlucoMate is saved as an xDrip treatment. */
    @Test
    public void addTreatmentSavesInXdrip() {
        // :: Act
        XdripSource.INSTANCE.addTreatment(2.5, 30.0, JoH.tsl());

        // :: Verify
        final Treatments last = Treatments.last();
        assertThat(last).isNotNull();
        assertThat(last.insulin).isEqualTo(2.5);
        assertThat(last.carbs).isEqualTo(30.0);
    }
}
