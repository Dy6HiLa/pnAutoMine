package ru.privatenull.pnautomine.mine;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineTypeSelectorTest {

    private static Map<String, Double> chances(Object... pairs) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], ((Number) pairs[i + 1]).doubleValue());
        }
        return map;
    }

    private static Map<String, Integer> sample(Map<String, Double> chances, int rolls, long seed) {
        Random random = new Random(seed);
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < rolls; i++) {
            counts.merge(MineTypeSelector.pick(chances, random), 1, Integer::sum);
        }
        return counts;
    }

    @Test
    void picksTypesWithConfiguredProbability() {
        Map<String, Double> chances = chances("normal", 50, "rare", 30, "epic", 15, "mythic", 5);
        int rolls = 200_000;
        Map<String, Integer> counts = sample(chances, rolls, 42);

        assertEquals(0.50, counts.get("normal") / (double) rolls, 0.01);
        assertEquals(0.30, counts.get("rare") / (double) rolls, 0.01);
        assertEquals(0.15, counts.get("epic") / (double) rolls, 0.01);
        assertEquals(0.05, counts.get("mythic") / (double) rolls, 0.01);
    }

    @Test
    void resultDoesNotDependOnConfigOrder() {
        Map<String, Double> forward = chances("normal", 50, "rare", 30, "epic", 20);
        Map<String, Double> reversed = chances("epic", 20, "rare", 30, "normal", 50);
        int rolls = 200_000;

        Map<String, Integer> a = sample(forward, rolls, 7);
        Map<String, Integer> b = sample(reversed, rolls, 9);

        for (String id : forward.keySet()) {
            assertEquals(a.get(id) / (double) rolls, b.get(id) / (double) rolls, 0.01, id);
        }
    }

    @Test
    void lastTypeInConfigIsNotAlwaysPickedAndFirstIsNotAlwaysSkipped() {
        Map<String, Integer> counts = sample(chances("a", 1, "b", 1, "c", 1), 30_000, 1);
        assertTrue(counts.get("a") > 9_000 && counts.get("b") > 9_000 && counts.get("c") > 9_000, counts.toString());
    }

    @Test
    void zeroOrInvalidChanceNeverSpawns() {
        Map<String, Double> chances = chances("normal", 10, "off", 0, "bad", -5, "nan", Double.NaN);
        Map<String, Integer> counts = sample(chances, 5_000, 3);
        assertEquals(1, counts.size());
        assertTrue(counts.containsKey("normal"));
    }

    @Test
    void returnsNullWhenNothingCanSpawn() {
        assertNull(MineTypeSelector.pick(chances("a", 0, "b", 0), new Random(1)));
        assertNull(MineTypeSelector.pick(Map.of(), new Random(1)));
    }

    @Test
    void percentIsNormalisedAgainstTotal() {
        Map<String, Double> chances = chances("normal", 50, "rare", 25, "epic", 25, "off", 0);
        assertEquals(50.0, MineTypeSelector.percent(chances, "normal"), 1e-9);
        assertEquals(25.0, MineTypeSelector.percent(chances, "rare"), 1e-9);
        assertEquals(0.0, MineTypeSelector.percent(chances, "off"), 1e-9);
        assertEquals(0.0, MineTypeSelector.percent(chances, "missing"), 1e-9);
    }
}
