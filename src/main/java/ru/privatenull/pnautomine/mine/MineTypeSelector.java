package ru.privatenull.pnautomine.mine;

import java.util.Map;
import java.util.random.RandomGenerator;

/**
 * Weighted random choice of mine types. The result never depends on the order of the types
 * in the config: every type is picked with probability {@code chance / sum(chances)}.
 */
public final class MineTypeSelector {

    private MineTypeSelector() {
    }

    /**
     * @param chances type id to relative chance; entries that are not positive finite numbers never spawn
     * @return the chosen type id, or {@code null} when no entry has a usable chance
     */
    public static String pick(Map<String, Double> chances, RandomGenerator random) {
        double total = 0.0;
        for (double chance : chances.values()) {
            if (isUsable(chance)) total += chance;
        }
        if (total <= 0.0) return null;

        double roll = random.nextDouble() * total;
        double cumulative = 0.0;
        String last = null;
        for (Map.Entry<String, Double> entry : chances.entrySet()) {
            double chance = entry.getValue();
            if (!isUsable(chance)) continue;
            cumulative += chance;
            last = entry.getKey();
            if (roll < cumulative) return last;
        }
        return last;
    }

    /** Probability in percent (0..100) of {@code id} being picked from {@code chances}. */
    public static double percent(Map<String, Double> chances, String id) {
        double total = 0.0;
        for (double chance : chances.values()) {
            if (isUsable(chance)) total += chance;
        }
        Double own = chances.get(id);
        if (total <= 0.0 || own == null || !isUsable(own)) return 0.0;
        return own * 100.0 / total;
    }

    private static boolean isUsable(double chance) {
        return chance > 0.0 && Double.isFinite(chance);
    }
}
