package com.eveningoutpost.dexdrip.glucomate.data;

import com.eveningoutpost.dexdrip.RobolectricTestWithConfig;
import com.eveningoutpost.dexdrip.glucomate.data.model.CustomFood;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

/**
 * Fork: the "My Foods" file that moves saved foods from the standalone GlucoMate app into
 * GlucoMate inside xDrip. Robolectric supplies the real org.json classes.
 */
public class FoodsTransferTest extends RobolectricTestWithConfig {

    private static final FoodsTransfer T = FoodsTransfer.INSTANCE;

    private static CustomFood food(long id, String name, int carbs, String serve, int useCount, long lastUsed) {
        return new CustomFood(id, name, carbs, serve, "custom", useCount, lastUsed, 1_000L);
    }

    /** What one app exports, the other reads back unchanged, apart from the id. */
    @Test
    public void exportThenImportKeepsEveryField() {
        // :: Setup
        final List<CustomFood> foods = Arrays.asList(
                food(7, "Weet-Bix (2)", 20, "2 biscuits", 4, 5_000L),
                food(9, "Banana", 23, "1 medium", 1, 6_000L));

        // :: Act
        final List<CustomFood> back = T.decode(T.encode(foods, 123L));

        // :: Verify
        assertThat(back).containsExactly(
                food(0, "Weet-Bix (2)", 20, "2 biscuits", 4, 5_000L),
                food(0, "Banana", 23, "1 medium", 1, 6_000L)).inOrder();
    }

    /** A file that isn't a foods export is refused, not read as an empty list. */
    @Test
    public void otherFilesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> T.decode("not json"));
        assertThrows(IllegalArgumentException.class, () -> T.decode("{\"format\":\"something-else\",\"version\":1,\"foods\":[]}"));
        assertThrows(IllegalArgumentException.class, () -> T.decode("{\"format\":\"glucomate-foods\",\"version\":99,\"foods\":[]}"));
    }

    /** Entries without a name, or with impossible carbs, are skipped. */
    @Test
    public void badEntriesAreSkipped() {
        // :: Act
        final List<CustomFood> foods = T.decode("{\"format\":\"glucomate-foods\",\"version\":1,\"foods\":["
                + "{\"name\":\"\",\"carbs\":10},"
                + "{\"name\":\"Zero\",\"carbs\":0},"
                + "{\"name\":\"Huge\",\"carbs\":5000},"
                + "{\"name\":\"  Apple  \",\"carbs\":15}]}");

        // :: Verify
        assertThat(foods).hasSize(1);
        assertThat(foods.get(0).getName()).isEqualTo("Apple");
        assertThat(foods.get(0).getCarbs()).isEqualTo(15);
    }

    /** Importing a food you already have, by name in any case and carbs, doesn't add it again. */
    @Test
    public void mergeMatchesExistingFoods() {
        // :: Setup
        final List<CustomFood> saved = Collections.singletonList(food(3, "Banana", 23, "1 medium", 2, 9_000L));
        final List<CustomFood> imported = Arrays.asList(
                food(0, "BANANA", 23, "other serve", 5, 1_000L),   // same food: keeps id and serve
                food(0, "Banana", 30, "1 large", 1, 1_000L),       // different carbs: a new food
                food(0, "Rice", 45, "1 cup", 1, 1_000L));

        // :: Act
        final FoodsTransfer.MergeResult result = T.merge(saved, imported);

        // :: Verify
        assertThat(result.getAdded()).isEqualTo(2);
        assertThat(result.getUpdated()).isEqualTo(1);
        assertThat(result.getFoods()).containsExactly(
                food(3, "Banana", 23, "1 medium", 5, 9_000L),
                food(4, "Banana", 30, "1 large", 1, 1_000L),
                food(5, "Rice", 45, "1 cup", 1, 1_000L));
    }
}
